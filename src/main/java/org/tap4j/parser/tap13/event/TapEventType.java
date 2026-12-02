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
 * Defines the types of events recognised by the TAP parser.
 *
 * <p>Each constant identifies a specific kind of TAP input that can be
 * represented by a {@link TapEvent}.</p>
 *
 * @since 5.0
 */
public enum TapEventType {

    /**
     * A TAP version declaration.
     */
    VERSION,

    /**
     * A test plan specifying the range of expected test numbers.
     */
    PLAN,

    /**
     * The result of an individual test, indicating success or failure.
     */
    TEST_RESULT,

    /**
     * A comment encountered in the TAP input.
     */
    COMMENT,

    /**
     * A bailout indicating that TAP processing should terminate.
     */
    BAIL_OUT,

    /**
     * The beginning of a diagnostic block.
     */
    DIAGNOSTIC_START,

    /**
     * A line containing diagnostic data.
     */
    DIAGNOSTIC_CONTENT,

    /**
     * The end of a diagnostic block.
     */
    DIAGNOSTIC_END,

    /**
     * The end of the TAP stream.
     */
    FOOTER,

    /**
     * An input line that could not be classified as a recognised TAP event.
     */
    UNKNOWN
}
