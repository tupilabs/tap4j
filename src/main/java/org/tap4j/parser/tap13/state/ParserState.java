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

/**
 * Defines the possible states of the TAP 13 parser during input processing.
 *
 * <p>These states represent the parser's progress through the TAP input,
 * including normal test processing, diagnostic processing, bailout handling,
 * and completion.</p>
 *
 * @since 5.0
 */
public enum ParserState {

    /**
     * The parser has not yet started processing test results.
     *
     * <p>This is the initial state when a parser context is created.</p>
     */
    INITIAL,

    /**
     * The parser is processing test results.
     *
     * <p>This state is entered when a test plan or test result is processed.</p>
     */
    READING_TESTS,

    /**
     * The parser is processing diagnostic data associated with a test result.
     */
    READING_DIAGNOSTICS,

    /**
     * The parser has encountered a TAP bailout.
     *
     * <p>Normal input processing must not continue after this state is reached.</p>
     */
    BAILED_OUT,

    /**
     * The parser has finished processing the TAP input.
     *
     * <p>No additional events can be accepted after this state is reached.</p>
     */
    FINISHED
}
