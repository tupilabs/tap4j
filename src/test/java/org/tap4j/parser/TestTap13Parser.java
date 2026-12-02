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
import org.tap4j.parser.tap13.Tap13Parser;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for TAP 13 Parser.
 *
 * @since 4.0
 */
public class TestTap13Parser {

    private Tap13Parser parser;

    @BeforeEach
    public void setUp() {
        parser = new Tap13Parser();
    }

    @Test
    public void testTestResultWithEmptyComment() {
        String tap = "1..1\n" +
                "ok 1 #";
        TestSet testSet = parser.parseTapStream(tap);
        assertEquals(0, testSet.getTestResult(1).getComments().size());
    }

    @Test
    public void testTestResultWithComment() {
        String tap = "1..1\n" +
                "ok 1 # a comment";
        TestSet testSet = parser.parseTapStream(tap);
        assertEquals("a comment", testSet.getTestResult(1).getComments().getFirst().getText());
    }

    @Test
    public void testFooterWithAnEmptyComment() {
        String tap = """
                1..1
                ok 1
                TAP end #""";
        TestSet testSet = parser.parseTapStream(tap);
        assertNull(testSet.getFooter().getComment());
    }

    @Test
    public void testFooterWithComment() {
        String tap = """
                1..1
                ok 1
                TAP end # a comment""";
        TestSet testSet = parser.parseTapStream(tap);
        assertEquals("a comment", testSet.getFooter().getComment().getText());
    }

    @Test
    public void testTapEndFooter() {
        TestSet testSet = new Tap13Parser().parseTapStream(
                """
                        TAP version 13
                        1..1
                        ok 1
                        TAP End
                        """
        );

        assertNotNull(testSet.getFooter());
        assertEquals("TAP end", testSet.getFooter().getText());
    }

    @Test
    public void testHeader() {
        String tap = """
                TAP version 13
                1..1
                ok 1
                TAP end # a comment""";
        TestSet testSet = parser.parseTapStream(tap);
        assertEquals(Integer.valueOf(13), testSet.getHeader().getVersion());
    }

    @Test
    public void testHeaderDuplicated() {
        String tap = """
                TAP version 13
                TAP version 13
                1..1
                ok 1
                TAP end # a comment""";
        assertThrows(ParserException.class, () -> parser.parseTapStream(tap));
    }

    @Test
    public void testHeaderWithEmptyComment() {
        String tap = """
                TAP version 13 #
                1..1
                ok 1""";
        TestSet testSet = parser.parseTapStream(tap);
        assertNull(testSet.getHeader().getComment());
    }

    @Test
    public void testHeaderWithComment() {
        String tap = """
                TAP version 13 # a comment
                1..1
                ok 1
                TAP end # a comment""";
        TestSet testSet = parser.parseTapStream(tap);
        assertEquals("a comment", testSet.getHeader().getComment().getText());
    }

    @Test
    public void testPlan() {
        String tap = """
                TAP version 13 # a comment
                1..1
                ok 1""";
        TestSet testSet = parser.parseTapStream(tap);
        assertEquals(Integer.valueOf(1), testSet.getPlan().getInitialTestNumber());
    }

    @Test
    public void testPlanDuplicated() {
        String tap = """
                TAP version 13 # a comment
                1..1
                1..2
                ok 1""";
        assertThrows(ParserException.class, () -> parser.parseTapStream(tap));
    }

    @Test
    public void testPlanSkip() {
        String tap = """
                TAP version 13 # a comment
                1..1 # skip betsu ni
                ok 1""";
        TestSet testSet = parser.parseTapStream(tap);
        assertEquals("betsu ni", testSet.getPlan().getSkip().reason());
    }

    @Test
    public void testPlanWithEmptyComment() {
        String tap = """
                TAP version 13 # a comment
                1..1 #
                ok 1""";
        TestSet testSet = parser.parseTapStream(tap);
        assertNull(testSet.getPlan().getComment());
    }

    @Test
    public void testPlanWithComment() {
        String tap = """
                TAP version 13 # a comment
                1..1 # a comment
                ok 1""";
        TestSet testSet = parser.parseTapStream(tap);
        assertEquals("a comment", testSet.getPlan().getComment().getText());
    }

    @Test
    public void notExistentFile() {
        assertThrows(ParserException.class, () -> parser.parseFile(new File("notExistentFile")));
    }

}
