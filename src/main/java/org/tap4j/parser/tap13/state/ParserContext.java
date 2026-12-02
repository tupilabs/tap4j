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

import org.tap4j.model.TestSet;
import org.tap4j.parser.tap13.diagnostic.DiagnosticContext;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Maintains the shared state and data required during TAP parsing.
 *
 * <p>Tracks the root test set, the stack of active test contexts, the current
 * parser state, the input line number, and any diagnostic context being
 * processed.</p>
 *
 * <p>A root test context is created automatically when the parser context
 * is initialised.</p>
 *
 * @since 5.0
 */
public final class ParserContext {

    /**
     * The stack of active test contexts, with the current context at the top.
     */
    private final Deque<TestContext> contexts = new ArrayDeque<>();

    /**
     * The root test set containing the complete parsed TAP structure.
     */
    private final TestSet rootTestSet;

    /**
     * The current state of the TAP parser.
     */
    private ParserState state = ParserState.INITIAL;

    /**
     * The number of input lines processed so far.
     */
    private int lineNumber;

    /**
     * The diagnostic context currently being processed, if any.
     */
    private DiagnosticContext diagnosticContext;

    /**
     * Indicates whether the parser has finished processing the input.
     */
    private boolean finished;

    /**
     * Creates a parser context with a new root test set and an initial
     * test context.
     */
    public ParserContext() {
        rootTestSet = new TestSet();
        contexts.push(new TestContext(0, rootTestSet));
    }

    /**
     * Returns the current parser state.
     *
     * @return the current parser state
     */
    public ParserState getState() {
        return state;
    }

    /**
     * Updates the current parser state.
     *
     * @param state the new parser state
     */
    public void setState(ParserState state) {
        this.state = state;
    }

    /**
     * Increments the input line counter and returns its updated value.
     *
     * @return the incremented line number
     */
    public int nextLineNumber() {
        return ++lineNumber;
    }

    /**
     * Returns the number of input lines processed so far.
     *
     * @return the current line number
     */
    public int getLineNumber() {
        return lineNumber;
    }

    /**
     * Returns the root test set containing the complete parsed TAP structure.
     *
     * @return the root test set
     */
    public TestSet getRootTestSet() {
        return rootTestSet;
    }

    /**
     * Returns the test context currently at the top of the context stack.
     *
     * @return the current test context, or {@code null} if the stack is empty
     */
    public TestContext getCurrentContext() {
        return contexts.peek();
    }

    /**
     * Returns the stack of active test contexts.
     *
     * <p>The current test context is maintained at the top of the stack.</p>
     *
     * @return the deque containing the active test contexts
     */
    public Deque<TestContext> getContexts() {
        return contexts;
    }

    /**
     * Returns the diagnostic context currently being processed.
     *
     * @return the current diagnostic context, or {@code null} if no diagnostic
     *         block is active
     */
    public DiagnosticContext getDiagnosticContext() {
        return diagnosticContext;
    }

    /**
     * Sets the diagnostic context currently being processed.
     *
     * @param diagnosticContext the diagnostic context, or {@code null} when
     *         no diagnostic block is active
     */
    public void setDiagnosticContext(DiagnosticContext diagnosticContext) {
        this.diagnosticContext = diagnosticContext;
    }

    /**
     * Checks whether the parser has finished processing the input.
     *
     * @return {@code true} if parsing has finished; {@code false} otherwise
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Updates the parser completion status.
     *
     * @param finished {@code true} if parsing has finished;
     *         {@code false} otherwise
     */
    public void setFinished(boolean finished) {
        this.finished = finished;
    }

}
