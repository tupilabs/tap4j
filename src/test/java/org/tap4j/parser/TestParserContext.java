/*
 * The MIT License
 *
 * Copyright (c) 2010 tap4j team (see AUTHORS)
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
package org.tap4j.parser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.tap4j.model.TestSet;
import org.tap4j.parser.tap13.state.ParserContext;
import org.tap4j.parser.tap13.state.ParserState;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for parser context class (was memento).
 */
class TestParserContext {

    private ParserContext context;

    @BeforeEach
    void setUp() {
        context = new ParserContext();
    }

    @Test
    void testInitialState() {
        assertNotNull(context.getRootTestSet());
        assertFalse(context.isFinished());
        assertEquals(ParserState.INITIAL, context.getState());
    }

    @Test
    void testLineNumberTracking() {

        assertEquals(1, context.nextLineNumber());
        assertEquals(2, context.nextLineNumber());
        assertEquals(3, context.nextLineNumber());
    }

    @Test
    void testFinishedState() {
        context.setFinished(true);

        assertTrue(context.isFinished());
    }

    @Test
    void testParserState() {
        context.setState(ParserState.FINISHED);

        assertEquals(ParserState.FINISHED, context.getState());
    }

    @Test
    void testRootTestSet() {
        TestSet testSet = context.getRootTestSet();

        assertNotNull(testSet);
        assertSame(testSet, context.getRootTestSet());
    }
}
