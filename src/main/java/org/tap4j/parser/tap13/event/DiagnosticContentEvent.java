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
 * Represents a line of content within a TAP diagnostic block.
 *
 * <p>Stores the diagnostic text and its source location so that it can be
 * forwarded to the diagnostic parser for further processing.</p>
 *
 * @since 5.0
 */
public final class DiagnosticContentEvent extends AbstractTapEvent {

    /**
     * The content of the diagnostic line.
     */
    private final String content;

    /**
     * Creates a diagnostic content event with its text and source location.
     *
     * @param content the diagnostic line content
     * @param lineNumber the line number where the content was identified
     * @param indentation the number of leading whitespace characters
     *         in the original input line
     */
    public DiagnosticContentEvent(
            String content,
            int lineNumber,
            int indentation) {

        super(lineNumber, indentation);
        this.content = content;
    }

    /**
     * Returns the content of the diagnostic line.
     *
     * @return the diagnostic line content
     */
    public String getContent() {
        return content;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TapEventType getType() {
        return TapEventType.DIAGNOSTIC_CONTENT;
    }
}
