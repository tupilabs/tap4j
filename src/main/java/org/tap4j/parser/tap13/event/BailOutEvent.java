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
 * Represents a TAP bailout event.
 *
 * <p>A bailout indicates that the test execution cannot continue normally.
 * The event retains the associated reason, optional comment, and source
 * location so that the state machine can update the parsing context
 * accordingly.</p>
 *
 * <p>In TAP, a bailout directive may contain a comment introduced by
 * {@code #}. The reason and comment are stored separately to preserve
 * their distinct meanings.</p>
 *
 * @since 5.0
 */
public final class BailOutEvent extends AbstractTapEvent {

    /**
     * The reason provided for the bailout.
     */
    private final String reason;

    /**
     * The optional comment associated with the bailout.
     */
    private final String comment;

    /**
     * Creates a bailout event with its reason and source location.
     *
     * <p>This constructor is retained for compatibility with callers that
     * do not provide a separate comment.</p>
     *
     * @param reason the reason provided for the bailout
     * @param lineNumber the line number where the bailout was identified
     * @param indentation the number of leading whitespace characters
     *         in the original input line
     */
    public BailOutEvent(String reason, int lineNumber, int indentation) {
        this(reason, null, lineNumber, indentation);
    }

    /**
     * Creates a bailout event with its reason, optional comment, and
     * source location.
     *
     * @param reason the reason provided for the bailout
     * @param comment the optional comment associated with the bailout
     * @param lineNumber the line number where the bailout was identified
     * @param indentation the number of leading whitespace characters
     *         in the original input line
     */
    public BailOutEvent(
            String reason,
            String comment,
            int lineNumber,
            int indentation) {

        super(lineNumber, indentation);
        this.reason = reason;
        this.comment = comment;
    }

    /**
     * Returns the reason provided for the bailout.
     *
     * @return the bailout reason, or {@code null} if none was provided
     */
    public String getReason() {
        return reason;
    }

    /**
     * Returns the optional comment associated with the bailout.
     *
     * <p>The comment corresponds to the text following the {@code #}
     * separator in the original bailout directive.</p>
     *
     * @return the bailout comment, or {@code null} if no comment was provided
     */
    public String getComment() {
        return comment;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TapEventType getType() {
        return TapEventType.BAIL_OUT;
    }
}
