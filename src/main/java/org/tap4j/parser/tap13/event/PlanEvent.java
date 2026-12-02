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
 * Represents a TAP test plan.
 *
 * <p>Stores the inclusive range of test numbers declared by the plan,
 * together with any associated skip reason or comment.</p>
 *
 * @since 5.0
 */
public final class PlanEvent extends AbstractTapEvent {

    /**
     * The first test number included in the plan.
     */
    private final int firstTestNumber;

    /**
     * The last test number included in the plan.
     */
    private final int lastTestNumber;

    /**
     * The reason for skipping the entire test plan, if specified.
     */
    private final String skipReason;

    /**
     * The optional comment associated with the plan.
     */
    private final String comment;

    /**
     * Creates an event representing a TAP test plan.
     *
     * @param firstTestNumber the first test number included in the plan
     * @param lastTestNumber the last test number included in the plan
     * @param skipReason the reason for skipping the plan, or {@code null}
     *         if the plan is not marked as skipped
     * @param comment the optional plan comment, or {@code null} if absent
     * @param lineNumber the line number in the input
     * @param indentation the number of leading whitespace characters
     */
    public PlanEvent(
            int firstTestNumber,
            int lastTestNumber,
            String skipReason,
            String comment,
            int lineNumber,
            int indentation) {

        super(lineNumber, indentation);

        this.firstTestNumber = firstTestNumber;
        this.lastTestNumber = lastTestNumber;
        this.skipReason = skipReason;
        this.comment = comment;
    }

    /**
     * Returns the first test number included in the plan.
     *
     * @return the first test number
     */
    public int getFirstTestNumber() {
        return firstTestNumber;
    }

    /**
     * Returns the last test number included in the plan.
     *
     * @return the last test number
     */
    public int getLastTestNumber() {
        return lastTestNumber;
    }

    /**
     * Returns the reason for skipping the test plan.
     *
     * @return the skip reason, or {@code null} if the plan is not skipped
     */
    public String getSkipReason() {
        return skipReason;
    }

    /**
     * Returns the comment associated with the plan.
     *
     * @return the plan comment, or {@code null} if absent
     */
    public String getComment() {
        return comment;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TapEventType getType() {
        return TapEventType.PLAN;
    }
}
