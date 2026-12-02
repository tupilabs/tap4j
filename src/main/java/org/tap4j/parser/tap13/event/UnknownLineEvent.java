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
 * Represents a TAP input line that could not be recognised.
 *
 * <p>Preserves the unrecognised line content and its original source location
 * so that the parser can report or handle unsupported input appropriately.</p>
 *
 * @since 5.0
 */
public final class UnknownLineEvent extends AbstractTapEvent {

    /**
     * The content of the unrecognised line, excluding its indentation.
     */
    private final String content;

    /**
     * Creates an event representing an unrecognised TAP input line.
     *
     * @param content the line content excluding leading indentation
     * @param lineNumber the line number in the input
     * @param indentation the number of leading whitespace characters
     */
    public UnknownLineEvent(String content, int lineNumber, int indentation) {
        super(lineNumber, indentation);
        this.content = content;
    }

    /**
     * Returns the content of the unrecognised line.
     *
     * @return the unrecognised line content
     */
    public String getContent() {
        return content;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TapEventType getType() {
        return TapEventType.UNKNOWN;
    }
}
