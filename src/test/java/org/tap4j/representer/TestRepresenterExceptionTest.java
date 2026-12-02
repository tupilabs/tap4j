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

package org.tap4j.representer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;


/**
 * Test class for RepresenterException.
 *
 * @since 1.0
 */
public class TestRepresenterExceptionTest {

    private RepresenterException exception;

    @Test
    public void testTapParserException1() {
        exception = new RepresenterException();
        assertNotNull(exception);
    }

    @Test
    public void testTapParserException2() {
        exception = new RepresenterException("Error parsing document");
        assertNotNull(exception);
        assertEquals("Error parsing document", exception.getMessage());
    }

    @Test
    public void testTapParserException3() {
        exception = new RepresenterException(new NullPointerException("Null TAP Stream")); // NOPMD
        assertNotNull(exception);
        assertInstanceOf(NullPointerException.class, exception.getCause());
    }

    @Test
    public void testTapParserException4() {
        exception = new RepresenterException("Null", new NullPointerException()); // NOPMD
        assertNotNull(exception);
        assertEquals("Null", exception.getMessage());
        assertInstanceOf(NullPointerException.class, exception.getCause());
    }

}
