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
 * Base class for TAP events.
 *
 * <p>Stores the line number and indentation shared by all events.</p>
 *
 * @since 5.0
 */
public abstract class AbstractTapEvent implements TapEvent {

    /**
     * The line number where the event was found.
     */
    private final int lineNumber;

    /**
     * The number of leading whitespace characters in the line.
     */
    private final int indentation;

    /**
     * Creates an event with its source location.
     *
     * @param lineNumber the line number in the input
     * @param indentation the number of leading whitespace characters
     */
    protected AbstractTapEvent(int lineNumber, int indentation) {
        this.lineNumber = lineNumber;
        this.indentation = indentation;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getLineNumber() {
        return lineNumber;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getIndentation() {
        return indentation;
    }
}
