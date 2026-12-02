/*
 * The MIT License
 *
 * Copyright (c) 2010-2026 tap4j team (see AUTHORS)
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package org.tap4j.parser.tap13.state;

import org.tap4j.model.BailOut;
import org.tap4j.model.Comment;
import org.tap4j.model.Directive;
import org.tap4j.model.Footer;
import org.tap4j.model.Plan;
import org.tap4j.model.SkipPlan;
import org.tap4j.model.TestResult;
import org.tap4j.model.TestSet;
import org.tap4j.parser.ParserException;
import org.tap4j.parser.tap13.diagnostic.DiagnosticContext;
import org.tap4j.parser.tap13.event.BailOutEvent;
import org.tap4j.parser.tap13.event.CommentEvent;
import org.tap4j.parser.tap13.event.DiagnosticContentEvent;
import org.tap4j.parser.tap13.event.DiagnosticEndEvent;
import org.tap4j.parser.tap13.event.DiagnosticStartEvent;
import org.tap4j.parser.tap13.event.FooterEvent;
import org.tap4j.parser.tap13.event.PlanEvent;
import org.tap4j.parser.tap13.event.TapEvent;
import org.tap4j.parser.tap13.event.TestResultEvent;
import org.tap4j.parser.tap13.event.VersionEvent;
import org.tap4j.util.DirectiveValues;
import org.tap4j.util.StatusValues;

/**
 * Processes classified TAP 13 events and updates the parser context.
 *
 * <p>The state machine translates parser events into the corresponding TAP
 * model elements, maintains the parsing state, and enforces structural rules
 * during parsing.</p>
 *
 * <p>Events are processed sequentially. Each event is dispatched to a
 * dedicated handler according to its type. The handlers update the current
 * test context and, when appropriate, the root test set.</p>
 *
 * <p>The state machine also coordinates diagnostic parsing by associating
 * diagnostic blocks with their preceding test results.</p>
 *
 * @since 5.0
 */
public final class TapStateMachine {

    /**
     * The parser context containing the root test set, current test context,
     * parsing state, and active diagnostic context.
     */
    private final ParserContext context;

    /**
     * Indicates whether corrupted YAML diagnostic data should be discarded
     * and replaced with a fallback diagnostic message instead of causing
     * parsing to fail.
     */
    private final boolean removeYamlIfCorrupted;

    /**
     * Creates a state machine using the supplied parser context.
     *
     * @param context the parser context to update while processing events
     */
    public TapStateMachine(ParserContext context) {
        this(context, false);
    }

    /**
     * Creates a state machine using the supplied parser context and YAML
     * diagnostic handling configuration.
     *
     * @param context the parser context to update while processing events
     * @param removeYamlIfCorrupted whether corrupted YAML diagnostic data
     *         should be replaced with a fallback diagnostic message
     *         instead of causing parsing to fail
     */
    public TapStateMachine(ParserContext context, boolean removeYamlIfCorrupted) {
        this.context = context;
        this.removeYamlIfCorrupted = removeYamlIfCorrupted;
    }

    /**
     * Processes a TAP event and updates the parser context accordingly.
     *
     * <p>The event type determines which handler is invoked. Events that
     * cannot be processed in the current parsing state result in an
     * exception.</p>
     *
     * <p>Once parsing has finished, additional events are rejected.</p>
     *
     * @param event the TAP event to process
     * @throws IllegalArgumentException if the event is {@code null}
     * @throws IllegalStateException if parsing has already finished
     * @throws ParserException if the event violates TAP parsing rules
     * @throws UnsupportedOperationException if the event type is not
     *         implemented
     */
    public void accept(TapEvent event) {

        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null.");
        }

        if (context.getState() == ParserState.FINISHED) {
            throw new IllegalStateException("Parser has already finished.");
        }

        switch (event.getType()) {

            case VERSION:
                handleVersion((VersionEvent) event);
                break;

            case PLAN:
                handlePlan((PlanEvent) event);
                break;

            case TEST_RESULT:
                handleTestResult((TestResultEvent) event);
                break;

            case COMMENT:
                handleComment((CommentEvent) event);
                break;

            case BAIL_OUT:
                handleBailOut((BailOutEvent) event);
                break;

            case UNKNOWN:

                // TAP permits unrecognised input.
                // Ignore it and continue processing the stream.
                break;

            case DIAGNOSTIC_START:
                handleDiagnosticStart((DiagnosticStartEvent) event);
                break;

            case DIAGNOSTIC_CONTENT:
                handleDiagnosticContent((DiagnosticContentEvent) event);
                break;

            case DIAGNOSTIC_END:
                handleDiagnosticEnd((DiagnosticEndEvent) event);
                break;

            case FOOTER:
                handleFooter((FooterEvent) event);
                break;

            default:
                throw new UnsupportedOperationException(
                        "Event not implemented: " + event.getType());
        }
    }

    /**
     * Processes a TAP version declaration and initialises the root test set's
     * header.
     *
     * <p>The version declaration must be the first structural element in the
     * input and may appear only once. This implementation supports TAP
     * version 13.</p>
     *
     * @param event the version declaration event
     * @throws ParserException if the declaration is duplicated, appears
     *         after another parsing operation, or specifies an unsupported
     *         version
     */
    private void handleVersion(VersionEvent event) {

        if (context.getRootTestSet().getHeader() != null) {
            throw new ParserException("Duplicate TAP version declaration.");
        }

        if (context.getState() != ParserState.INITIAL) {
            throw new ParserException("TAP version must be declared first.");
        }

        if (event.getVersion() != 13) {
            throw new ParserException("Unsupported TAP version.");
        }

        org.tap4j.model.Header header =
                new org.tap4j.model.Header(event.getVersion());

        if (event.getComment() != null) {
            header.setComment(new Comment(event.getComment(), false));
        }

        context.getRootTestSet().setHeader(header);
    }

    /**
     * Processes a test plan and adds it to the current test set.
     *
     * <p>The plan defines the expected range of test numbers. If the event
     * contains a skip reason, a {@link SkipPlan} is created and associated
     * with the plan.</p>
     *
     * <p>After successfully processing the plan, the parser transitions to
     * {@link ParserState#READING_TESTS}.</p>
     *
     * @param event the test plan event
     * @throws ParserException if the current test set already has a plan
     */
    private void handlePlan(PlanEvent event) {

        if (context.getCurrentContext().getTestSet().getPlan() != null) {
            // Some harnesses append an empty summary after a completed subtest plan.
            if (context.getContexts().size() > 1
                    && event.getFirstTestNumber() == 1 && event.getLastTestNumber() == 0
                    && !context.getCurrentContext().getTestSet().getTestResults().isEmpty()) {
                return;
            }
            throw new ParserException("Duplicate TAP plan at line " + event.getLineNumber() + ".");
        }

        SkipPlan skip = event.getSkipReason() == null
                ? null
                : new SkipPlan(event.getSkipReason());

        Plan plan = new Plan(
                event.getFirstTestNumber(),
                event.getLastTestNumber(),
                skip
        );

        if (event.getComment() != null) {
            plan.setComment(new Comment(event.getComment(), false));
        }

        context.getCurrentContext().getTestSet().setPlan(plan);
        context.getCurrentContext().setLastElement(plan);

        context.setState(ParserState.READING_TESTS);
    }

    /**
     * Processes a test result and adds it to the current test set.
     *
     * <p>The result status is determined by the event's success flag.
     * Descriptions, comments, and directives are transferred to the
     * corresponding model element.</p>
     *
     * <p>If a subtest is pending in the current test context, it is attached
     * to the new test result before the result is added to the test set.</p>
     *
     * <p>The newly created result becomes the last processed element, and
     * the parser transitions to {@link ParserState#READING_TESTS}.</p>
     *
     * @param event the test result event
     * @throws ParserException if the event contains an invalid or unsupported
     *         directive
     */
    private void handleTestResult(TestResultEvent event) {

        StatusValues status = event.isSuccessful()
                ? StatusValues.OK
                : StatusValues.NOT_OK;

        TestResult result = new TestResult(
                status,
                event.getTestNumber()
        );

        result.setDescription(event.getDescription());

        if (event.getComment() != null) {
            result.addComment(
                    new Comment(event.getComment(), false)
            );
        }

        if (event.getDirective() != null) {
            DirectiveValues directive =
                    DirectiveValues.get(event.getDirective());

            if (directive == null) {
                throw new ParserException(
                        "Invalid directive: " + event.getDirective());
            }

            result.setDirective(new Directive(
                    directive,
                    event.getDirectiveDescription()
            ));
        }

        TestContext currentContext = context.getCurrentContext();

        TestSet pendingSubtest = currentContext.getPendingSubtest();

        if (pendingSubtest != null) {
            result.setSubtest(pendingSubtest);
            currentContext.setPendingSubtest(null);
        }

        currentContext.getTestSet().addTestResult(result);
        currentContext.setLastElement(result);

        context.setState(ParserState.READING_TESTS);
    }

    /**
     * Processes a TAP comment and adds it to the current test set.
     *
     * <p>If the last processed element is a test result, the comment is also
     * associated with that result.</p>
     *
     * @param event the comment event containing the comment text
     */
    private void handleComment(CommentEvent event) {

        Comment comment = new Comment(event.getText(), false);

        context.getCurrentContext().getTestSet().addComment(comment);

        if (context.getCurrentContext().getLastElement() instanceof TestResult) {
            ((TestResult) context.getCurrentContext()
                    .getLastElement()).addComment(comment);
        }
    }

    /**
     * Processes a bailout event.
     *
     * <p>The bailout reason and optional comment are transferred to the
     * corresponding model element. Subsequent input is retained for
     * compatibility with existing TAP streams.</p>
     *
     * @param event the bailout event containing the reason and optional comment
     */
    private void handleBailOut(BailOutEvent event) {

        BailOut bailOut = new BailOut(event.getReason());

        if (event.getComment() != null) {
            bailOut.setComment(new Comment(event.getComment(), false));
        }

        context.getCurrentContext().getTestSet().addBailOut(bailOut);

        context.setState(ParserState.BAILED_OUT);
    }

    /**
     * Starts a diagnostic block associated with the most recently processed
     * test result.
     *
     * <p>A new {@link DiagnosticContext} is created using the target test
     * result and the indentation recorded in the diagnostic start event.</p>
     *
     * @param event the diagnostic start event
     * @throws ParserException if another diagnostic block is already active
     *         or the last processed element is not a test result
     */
    private void handleDiagnosticStart(DiagnosticStartEvent event) {

        if (context.getDiagnosticContext() != null) {
            throw new ParserException("Nested YAML diagnostics are not supported.");
        }

        if (!(context.getCurrentContext().getLastElement() instanceof TestResult)) {
            throw new ParserException(
                    "Diagnostic information must follow a test result.");
        }

        context.setDiagnosticContext(
                new DiagnosticContext(
                        context.getCurrentContext().getLastElement(),
                        event.getIndentation(),
                        removeYamlIfCorrupted
                )
        );
    }

    /**
     * Processes a line of diagnostic content using the active diagnostic
     * parser.
     *
     * @param event the diagnostic content event
     * @throws ParserException if no diagnostic block is currently active
     */
    private void handleDiagnosticContent(DiagnosticContentEvent event) {

        if (context.getDiagnosticContext() == null) {
            throw new ParserException("Unexpected diagnostic content.");
        }

        context.getDiagnosticContext()
                .getParser()
                .accept(event.getContent());
    }

    /**
     * Completes the active diagnostic block and attaches the parsed
     * diagnostic data to its associated TAP element.
     *
     * <p>The diagnostic context is cleared after processing, including when
     * the diagnostic parser throws an exception.</p>
     *
     * @param event the diagnostic end event
     * @throws ParserException if no diagnostic block is currently active
     */
    private void handleDiagnosticEnd(DiagnosticEndEvent event) {

        if (context.getDiagnosticContext() == null) {
            throw new ParserException("Unexpected diagnostic end.");
        }

        DiagnosticContext diagnostic = context.getDiagnosticContext();

        try {
            diagnostic.getTarget().setDiagnostic(
                    diagnostic.getParser().finish()
            );
        } finally {
            context.setDiagnosticContext(null);
        }
    }

    /**
     * Processes the TAP footer and assigns it to the root test set.
     *
     * <p>The footer marks the end of the TAP stream. Any comment associated
     * with the footer event is preserved in the resulting {@link Footer}
     * model element.</p>
     *
     * @param event the footer event
     */
    private void handleFooter(FooterEvent event) {

        Footer footer = new Footer(
                "TAP end",
                event.getComment()
        );

        context.getRootTestSet().setFooter(footer);
    }

}
