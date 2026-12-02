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
package org.tap4j.parser.tap13.event;

/**
 * Represents the result of an individual TAP test.
 *
 * <p>Stores the test outcome, optional test number, description, directive
 * and any additional comment associated with the result.</p>
 *
 * @since 5.0
 */
public final class TestResultEvent extends AbstractTapEvent {

    /**
     * Whether the test passed.
     */
    private final boolean successful;

    /**
     * The test number, if explicitly specified.
     */
    private final Integer testNumber;

    /**
     * The description associated with the test result.
     */
    private final String description;

    /**
     * The test directive, such as {@code SKIP} or {@code TODO}, if specified.
     */
    private final String directive;

    /**
     * The optional description associated with the test directive.
     */
    private final String directiveDescription;

    /**
     * An optional comment associated with the test result.
     */
    private final String comment;

    /**
     * Creates an event representing an individual test result.
     *
     * @param successful whether the test passed
     * @param testNumber the test number, or {@code null} if not specified
     * @param description the description associated with the test result
     * @param directive the test directive, or {@code null} if absent
     * @param directiveDescription the directive description, or {@code null}
     *         if absent
     * @param lineNumber the line number in the input
     * @param indentation the number of leading whitespace characters
     * @param comment the optional comment associated with the result,
     *         or {@code null} if absent
     */
    public TestResultEvent(boolean successful, Integer testNumber, String description, String directive, String directiveDescription, int lineNumber, int indentation, String comment) {

        super(lineNumber, indentation);

        this.successful = successful;
        this.testNumber = testNumber;
        this.description = description;
        this.directive = directive;
        this.directiveDescription = directiveDescription;
        this.comment = comment;
    }

    /**
     * Returns whether the test passed.
     *
     * @return {@code true} if the test passed; {@code false} otherwise
     */
    public boolean isSuccessful() {
        return successful;
    }

    /**
     * Returns the test number.
     *
     * @return the test number, or {@code null} if it was not specified
     */
    public Integer getTestNumber() {
        return testNumber;
    }

    /**
     * Returns the description associated with the test result.
     *
     * @return the test description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the directive associated with the test result.
     *
     * @return the directive, such as {@code SKIP} or {@code TODO},
     *         or {@code null} if no directive was specified
     */
    public String getDirective() {
        return directive;
    }

    /**
     * Returns the description associated with the directive.
     *
     * @return the directive description, or {@code null} if absent
     */
    public String getDirectiveDescription() {
        return directiveDescription;
    }

    /**
     * Returns the optional comment associated with the test result.
     *
     * @return the comment, or {@code null} if absent
     */
    public String getComment() {
        return comment;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TapEventType getType() {
        return TapEventType.TEST_RESULT;
    }
}
