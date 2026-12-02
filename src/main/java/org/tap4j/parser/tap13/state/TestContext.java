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

import org.tap4j.model.TapElement;
import org.tap4j.model.TestResult;
import org.tap4j.model.TestSet;

/**
 * Maintains the parsing context associated with an individual test set.
 *
 * <p>Tracks the test set being processed, its indentation level, the last
 * processed TAP element, and any nested subtest awaiting attachment to its
 * parent test result.</p>
 *
 * @since 5.0
 */
public final class TestContext {

    /**
     * The test set associated with this parsing context.
     */
    private final TestSet testSet;

    /**
     * The indentation level associated with the test set.
     */
    private final int indentation;

    /**
     * The last TAP element processed within this test set.
     */
    private TapElement lastElement;

    /**
     * A nested test set awaiting attachment to its parent test result.
     */
    private TestSet pendingSubtest;

    /**
     * The parent test result.
     */
    private TestResult parentResult;

    /**
     * Creates a test context with a new, empty test set.
     *
     * @param indentation the indentation level associated with the test set
     */
    public TestContext(int indentation) {
        this(indentation, new TestSet(), null);
    }

    public TestContext(int indentation, TestSet testSet) {
        this(indentation, testSet, null);
    }

    public TestContext(int indentation, TestResult parentResult) {
        this(indentation, new TestSet(), parentResult);
    }

    /**
     * Creates a test context for an existing test set.
     *
     * @param indentation the indentation level associated with the test set
     * @param testSet the test set managed by this context
     */
    public TestContext(int indentation, TestSet testSet, TestResult parentResult) {
        this.indentation = indentation;
        this.testSet = testSet;
        this.parentResult = parentResult;
    }

    /**
     * Returns the test set managed by this context.
     *
     * @return the associated test set
     */
    public TestSet getTestSet() {
        return testSet;
    }

    /**
     * Returns the indentation level associated with this test set.
     *
     * @return the indentation level
     */
    public int getIndentation() {
        return indentation;
    }

    /**
     * Returns the last TAP element processed within this test set.
     *
     * @return the last processed element, or {@code null} if no element
     *         has been processed
     */
    public TapElement getLastElement() {
        return lastElement;
    }

    /**
     * Updates the last processed TAP element.
     *
     * @param lastElement the most recently processed element
     */
    public void setLastElement(TapElement lastElement) {
        this.lastElement = lastElement;
    }

    /**
     * Returns the nested test set awaiting attachment to its parent
     * test result.
     *
     * @return the pending subtest, or {@code null} if no subtest is pending
     */
    public TestSet getPendingSubtest() {
        return pendingSubtest;
    }

    /**
     * Sets the nested test set awaiting attachment to its parent
     * test result.
     *
     * @param pendingSubtest the test set to attach, or {@code null} if
     *         there is no pending subtest
     */
    public void setPendingSubtest(TestSet pendingSubtest) {
        this.pendingSubtest = pendingSubtest;
    }

    /**
     * Returns the parent test result.
     *
     * @return the parent test result, or {@code null} if no parent test result
     */
    public TestResult getParentResult() {
        return parentResult;
    }

    /**
     * Sets the parent test result.
     *
     * @param parentResult the parent test result, or {@code null} if no parent test result
     */
    public void setParentResult(TestResult parentResult) {
        this.parentResult = parentResult;
    }

}
