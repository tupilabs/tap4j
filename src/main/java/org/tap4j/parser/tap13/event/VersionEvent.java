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
 * Represents a TAP version declaration.
 *
 * <p>Stores the declared TAP version, together with an optional comment
 * appearing on the same input line.</p>
 *
 * @since 5.0
 */
public final class VersionEvent extends AbstractTapEvent {

    /**
     * The declared TAP version number.
     */
    private final int version;

    /**
     * The optional comment associated with the version declaration.
     */
    private final String comment;

    /**
     * Creates an event representing a TAP version declaration.
     *
     * @param version the declared TAP version
     * @param lineNumber the line number in the input
     * @param indentation the number of leading whitespace characters
     * @param comment the optional version comment, or {@code null} if absent
     */
    public VersionEvent(int version, int lineNumber, int indentation, String comment) {
        super(lineNumber, indentation);
        this.version = version;
        this.comment = comment;
    }

    /**
     * Returns the declared TAP version.
     *
     * @return the TAP version number
     */
    public int getVersion() {
        return version;
    }

    /**
     * Returns the comment associated with the version declaration.
     *
     * @return the version comment, or {@code null} if absent
     */
    public String getComment() {
        return comment;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TapEventType getType() {
        return TapEventType.VERSION;
    }
}
