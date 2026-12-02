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
package org.tap4j.parser.tap13;

import org.tap4j.model.TestResult;
import org.tap4j.model.TestSet;
import org.tap4j.parser.Parser;
import org.tap4j.parser.ParserException;
import org.tap4j.parser.tap13.classifier.TapLineClassifier;
import org.tap4j.parser.tap13.diagnostic.DiagnosticContext;
import org.tap4j.parser.tap13.event.DiagnosticContentEvent;
import org.tap4j.parser.tap13.event.DiagnosticEndEvent;
import org.tap4j.parser.tap13.event.DiagnosticStartEvent;
import org.tap4j.parser.tap13.event.PlanEvent;
import org.tap4j.parser.tap13.event.TapEvent;
import org.tap4j.parser.tap13.event.TestResultEvent;
import org.tap4j.parser.tap13.event.UnknownLineEvent;
import org.tap4j.parser.tap13.event.VersionEvent;
import org.tap4j.parser.tap13.state.ParserContext;
import org.tap4j.parser.tap13.state.ParserState;
import org.tap4j.parser.tap13.state.TapStateMachine;
import org.tap4j.parser.tap13.state.TestContext;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Scanner;

/**
 * TAP version 13 parser.
 *
 * <p>Parses TAP (Test Anything Protocol) version 13 streams.</p>
 *
 * <p>The parser uses a line-oriented, event-driven architecture based on a
 * finite-state machine. Each input line is processed independently and
 * converted into a {@link org.tap4j.parser.tap13.event.TapEvent}, which is
 * then consumed by the state machine to build the resulting {@link TestSet}.</p>
 *
 * <h2>Parsing architecture</h2>
 *
 * <p>The TAP 13 parser was redesigned in tap4j 4.x, replacing the
 * regex-oriented implementation used in previous versions.</p>
 *
 * <p>The new implementation follows a line-oriented, event-driven architecture.
 * Each input line is classified into a typed event, which is then processed by
 * a state machine responsible for validating the input and updating the parsing
 * context.</p>
 *
 * <p>Parsing is divided into three main stages:</p>
 *
 * <ol>
 *   <li>
 *     <strong>Line classification:</strong>
 *     {@link org.tap4j.parser.tap13.classifier.TapLineClassifier} examines
 *     each line and identifies its TAP construct, producing a corresponding
 *     event. It does not maintain parser state or modify the resulting model.
 *   </li>
 *   <li>
 *     <strong>State management:</strong>
 *     {@link TapStateMachine} consumes the events and applies the TAP parsing
 *     rules. It validates their order, handles parser state transitions, and
 *     updates the parsing context.
 *   </li>
 *   <li>
 *     <strong>Model construction:</strong>
 *     The state machine builds the TAP object model, represented by
 *     {@link TestSet} and its associated elements.
 *   </li>
 * </ol>
 *
 * <p>Unlike the previous implementation, parsing rules are no longer
 * tightly coupled to regular expressions. The new design makes parsing
 * transitions explicit and allows individual components to be tested
 * independently.</p>
 *
 * <p>The parser also supports incremental processing, allowing input
 * to be consumed one line at a time without requiring the entire TAP
 * stream to be loaded into memory.</p>
 *
 * <h2>Nested test sets</h2>
 *
 * <p>Nested tests are handled through a stack of {@link TestContext}
 * instances. Indentation determines when the parser enters a nested test set
 * or returns to its parent. Completed subtests are attached to their
 * corresponding parent test results.</p>
 *
 * <h2>Diagnostic data</h2>
 *
 * <p>TAP diagnostic blocks are collected separately from regular TAP events.
 * YAML content is accumulated until the closing marker is encountered and
 * then parsed into a mapping associated with the preceding test result.</p>
 *
 * <h2>Incremental parsing</h2>
 *
 * <p>The parser supports incremental processing through {@link #accept(String)}.
 * Each invocation processes exactly one input line. Calling {@link #finish()}
 * completes parsing, validates the final state, and returns the resulting
 * test set.</p>
 *
 * <p>Convenience methods are also provided for parsing complete streams,
 * readers, and files.</p>
 *
 * <h2>Configuration</h2>
 *
 * <p>The parser supports configuration of the input encoding, subtest
 * processing, whether a test plan is required, and how corrupted YAML
 * diagnostics are handled.</p>
 *
 * <p>Instances maintain their own parsing state and are not intended to be
 * shared between independent parsing operations.</p>
 *
 * <p>Subtest processing can be enabled or disabled through the parser
 * configuration. When disabled, the parser skips nested test set contents
 * using an internal runtime state flag. The configuration flag determines
 * whether subtests are supported, while the runtime flag indicates whether
 * the parser is currently ignoring a nested test set.</p>
 *
 * @since 5.0 (replacing the 0.x-4.x regex-based parser)
 */
public final class Tap13Parser implements Parser {

    /**
     * Maintains the current parsing state, line number, and nested test contexts.
     */
    private final ParserContext context;

    /**
     * Classifies individual TAP input lines into events.
     */
    private final TapLineClassifier classifier;

    /**
     * Processes classified events and updates the parsing context.
     */
    private final TapStateMachine stateMachine;

    /**
     * Indicates whether a TAP plan is required.
     */
    private final boolean planRequired;

    /**
     * Indicates whether nested test sets (subtests) should be processed.
     *
     * <p>This is a parser configuration option established at construction
     * time and remains unchanged throughout the parsing process.</p>
     *
     * <p>When disabled, nested test sets are ignored rather than parsed
     * and attached to their corresponding parent test results.</p>
     *
     * <p>Unlike {@link #ignoringSubtest}, this flag represents a permanent
     * configuration choice rather than the parser's current processing state.</p>
     */
    private final boolean enableSubtests;
    /**
     * Charset used when reading each line.
     */
    private final Charset charset;
    /**
     * Indicates whether the parser is currently ignoring the contents of
     * a nested test set because subtest processing is disabled.
     *
     * <p>This is a runtime state flag that becomes {@code true} when the
     * parser encounters a nested test set while {@link #enableSubtests}
     * is disabled. It remains active until the parser reaches the next
     * non-indented, non-empty line.</p>
     *
     * <p>Unlike {@link #enableSubtests}, this flag changes during parsing
     * and represents the parser's current processing state rather than
     * its configuration.</p>
     */
    private boolean ignoringSubtest;

    /**
     * Creates a TAP 13 parser with subtest processing and plan validation enabled.
     */
    public Tap13Parser() {
        this(true, true);
    }

    /**
     * Creates a TAP 13 parser with the specified subtest processing configuration.
     *
     * <p>Test plans are required by default.</p>
     *
     * @param enableSubtests whether nested test sets should be processed
     */
    public Tap13Parser(boolean enableSubtests) {
        this(enableSubtests, true);
    }

    /**
     * Creates a TAP 13 parser with the specified subtest and plan configurations.
     *
     * <p>UTF-8 is used as the default input encoding.</p>
     *
     * @param enableSubtests whether nested test sets should be processed
     * @param planRequired whether a test plan is required for successful parsing
     */
    public Tap13Parser(
            boolean enableSubtests,
            boolean planRequired) {
        this(enableSubtests, planRequired, StandardCharsets.UTF_8);
    }

    /**
     * Creates a TAP 13 parser with the specified configuration and input encoding.
     *
     * <p>Corrupted YAML diagnostics are preserved by default.</p>
     *
     * @param enableSubtests whether nested test sets should be processed
     * @param planRequired whether a test plan is required for successful parsing
     * @param charset the character encoding used when reading input files
     */
    public Tap13Parser(
            boolean enableSubtests,
            boolean planRequired,
            Charset charset) {
        this(enableSubtests, planRequired, charset, false);
    }

    /**
     * Creates a TAP 13 parser with the specified configuration.
     *
     * @param enableSubtests whether nested test sets should be processed
     * @param planRequired whether a test plan is required for successful parsing
     * @param charset the character encoding used when reading input files
     * @param removeYamlIfCorrupted whether corrupted YAML diagnostic data should
     *         be removed instead of causing parsing to fail
     */
    public Tap13Parser(
            boolean enableSubtests,
            boolean planRequired,
            Charset charset,
            boolean removeYamlIfCorrupted) {

        this.enableSubtests = enableSubtests;
        this.planRequired = planRequired;
        this.charset = charset;

        this.context = new ParserContext();
        this.classifier = new TapLineClassifier();
        this.stateMachine = new TapStateMachine(context, removeYamlIfCorrupted);
    }

    /**
     * @inheritDoc
     */
    @Override
    public TestSet parseTapStream(String tapStream) {
        Objects.requireNonNull(tapStream, "TAP stream cannot be null.");
        return parse(new java.io.StringReader(tapStream));
    }

    /**
     * @inheritDoc
     */
    @Override
    public TestSet parseTapStream(Readable tapStream) {

        Objects.requireNonNull(tapStream, "TAP stream cannot be null.");

        Scanner scanner = new Scanner(tapStream);

        while (scanner.hasNextLine()) {
            accept(scanner.nextLine());
        }

        return finish();
    }

    /**
     * @inheritDoc
     */
    @Override
    public TestSet parseFile(final File tapFile) {

        Objects.requireNonNull(tapFile, "TAP file cannot be null.");

        try (InputStreamReader reader = new InputStreamReader(
                new FileInputStream(tapFile),
                this.charset)) {

            return parse(reader);

        } catch (IOException ex) {
            throw new ParserException(
                    "Error reading TAP file: " + tapFile,
                    ex
            );
        }
    }

    /**
     * Processes one TAP input line.
     *
     * @param line input line
     */
    public void accept(String line) {

        Objects.requireNonNull(line, "TAP line cannot be null.");

        if (context.isFinished()) {
            throw new IllegalStateException(
                    "Cannot accept input after finish().");
        }

        final int lineNumber = context.nextLineNumber();

        if (ignoringSubtest) {
            if (line.trim().isEmpty() || countIndentation(line) > 0) {
                return;
            }
            ignoringSubtest = false;
        }

        try {
            processLine(line, lineNumber);
        } catch (ParserException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ParserException(
                    "Error processing TAP line " + lineNumber
                            + ": " + ex.getMessage(),
                    ex
            );
        }
    }

    /**
     * Processes a TAP input line by classifying it and forwarding the resulting
     * event to the state machine.
     *
     * <p>Lines belonging to an active YAML diagnostic block are handled
     * separately until its terminating marker is encountered. Nested test
     * contexts are updated before the corresponding event is processed.</p>
     *
     * @param line the TAP input line
     * @param lineNumber the current input line number
     */
    private void processLine(String line, int lineNumber) {

        final int indentation = countIndentation(line);
        final String content = line.substring(indentation).trim();

        /*
         * If we are already collecting YAML diagnostics,
         * all incoming lines belong to that document until
         * its closing marker is encountered.
         */
        final DiagnosticContext diagnostic = context.getDiagnosticContext();
        if (diagnostic != null) {

            if ("...".equals(content)
                    && diagnostic.isTerminatorIndentation(indentation)) {
                stateMachine.accept(
                        new DiagnosticEndEvent(lineNumber, indentation)
                );
            } else {
                stateMachine.accept(
                        new DiagnosticContentEvent(
                                line,
                                lineNumber,
                                indentation
                        )
                );
            }

            return;
        }

        /*
         * YAML diagnostics must follow a test result.
         */
        if ("---".equals(content)
                && context.getCurrentContext()
                .getLastElement() instanceof TestResult) {

            stateMachine.accept(
                    new DiagnosticStartEvent(lineNumber, indentation)
            );

            return;
        }

        final TapEvent event = classifier.classify(line, lineNumber);

        if (event == null) {
            return;
        }

        if (event instanceof VersionEvent && context.getState() == ParserState.INITIAL
                && context.getContexts().size() == 1 && indentation > 0) {
            context.getContexts().pop();
            context.getContexts().push(new TestContext(indentation, context.getRootTestSet()));
        }

        if (!updateTestContext(indentation, event)) {
            return;
        }

        TestContext current = context.getCurrentContext();
        org.tap4j.model.Plan plan = current.getTestSet().getPlan();
        if ("ok".equals(content) && plan != null && current.getPendingSubtest() == null
                && current.getTestSet().getTestResults().size()
                >= plan.getLastTestNumber() - plan.getInitialTestNumber() + 1) {
            return;
        }

        stateMachine.accept(event);
    }

    /**
     * Completes parsing and returns the resulting TestSet.
     *
     * @return parsed TestSet
     */
    public TestSet finish() {

        if (context.isFinished()) {
            throw new IllegalStateException(
                    "Parser has already finished.");
        }

        if (context.getDiagnosticContext() != null) {
            throw new ParserException(
                    "Unterminated YAML diagnostic block.");
        }

        while (context.getContexts().size() > 1) {
            attachCompletedSubtest();
        }

        final TestSet testSet = context.getRootTestSet();

        if (planRequired && testSet.getPlan() == null) {
            throw new ParserException("Missing TAP plan.");
        }

        context.setFinished(true);
        context.setState(ParserState.FINISHED);

        return testSet;
    }

    /**
     * Returns the current partially constructed TestSet.
     *
     * @return current TestSet
     */
    public TestSet getCurrentTestSet() {
        return context.getRootTestSet();
    }

    /**
     * Parses a complete TAP stream.
     *
     * <p>This is a convenience method built on top of accept().</p>
     *
     * @param reader input reader
     * @return parsed TestSet
     */
    public TestSet parse(Reader reader) {

        Objects.requireNonNull(reader, "Reader cannot be null.");

        try {
            BufferedReader bufferedReader =
                    reader instanceof BufferedReader
                            ? (BufferedReader) reader
                            : new BufferedReader(reader);

            String line;

            while ((line = bufferedReader.readLine()) != null) {
                accept(line);
            }

            return finish();
        } catch (IOException ex) {
            throw new ParserException(
                    "Error reading TAP input: " + ex.getMessage(),
                    ex
            );
        }
    }

    /**
     * Counts the leading spaces and tab characters in an input line.
     *
     * <p>The resulting value is used to determine the indentation level of
     * TAP constructs and identify nested test sets.</p>
     *
     * @param line the input line to inspect
     * @return the number of leading whitespace characters
     */
    private int countIndentation(String line) {

        int position = 0;

        while (position < line.length()
                && (line.charAt(position) == ' '
                || line.charAt(position) == '\t')) {
            position++;
        }

        return position;
    }

    /**
     * Updates the nested test context according to the indentation and type
     * of the classified TAP event.
     *
     * <p>When indentation decreases, completed nested test sets are attached
     * to their corresponding parent test results. When indentation increases,
     * a new nested context is created for structural events, provided that
     * subtest processing is enabled.</p>
     *
     * <p>Non-structural events with indentation that does not match an existing
     * context are ignored.</p>
     *
     * @param indentation the indentation level of the current input line
     * @param event the classified TAP event
     * @return {@code true} if the event should be processed;
     *         {@code false} if it should be ignored
     * @throws ParserException if multiple pending subtests are associated with
     *         the same parent test result
     */
    private boolean updateTestContext(int indentation, TapEvent event) {

        if (event instanceof UnknownLineEvent) {
            return true;
        }

        /*
         * Structural events define or contribute to the organization
         * of a test set. Their indentation determines whether the
         * parser remains in the current context or enters a nested one.
         */
        boolean structural = event instanceof PlanEvent
                || event instanceof TestResultEvent;

        if (!structural && indentation > 0) {
            boolean matchingContext = context.getContexts().stream()
                    .anyMatch(testContext -> testContext.getIndentation() == indentation);
            if (!matchingContext) {
                return true;
            }
        }

        // Return to the appropriate parent context.
        while (context.getContexts().size() > 1
                && indentation < context.getCurrentContext()
                .getIndentation()) {

            TestContext child = context.getContexts().pop();
            if (structural && indentation > context.getCurrentContext().getIndentation()) {
                context.getContexts().push(new TestContext(indentation));
            }
            context.getContexts().push(child);
            attachCompletedSubtest();
        }

        // Enter a new nested context.
        if (indentation > context.getCurrentContext().getIndentation()
                && structural) {

            if (!enableSubtests) {
                ignoringSubtest = true;
                return false;
            }

            context.getContexts().push(
                    new TestContext(indentation)
            );
        }
        return true;
    }

    /**
     * Completes the current nested test context and attaches its test set
     * to the corresponding parent test result.
     *
     * <p>If the parent test result has already been processed, the completed
     * test set is attached directly to it. Otherwise, the completed test set
     * is stored as a pending subtest and attached when the parent test result
     * becomes available.</p>
     *
     * @throws ParserException if another pending subtest already exists in
     *         the parent context
     */
    private void attachCompletedSubtest() {

        TestContext completed = context.getContexts().pop();

        TestContext parent = context.getCurrentContext();

        TestResult parentResult = completed.getParentResult();

        // The parent test result already exists.
        if (parentResult != null) {
            parentResult.setSubtest(completed.getTestSet());
            return;
        }

        // The parent test result hasn't appeared yet.
        if (parent.getPendingSubtest() != null) {
            throw new ParserException(
                    "Multiple pending subtests for the same test result.");
        }

        parent.setPendingSubtest(completed.getTestSet());
    }

}
