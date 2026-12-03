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

import org.junit.jupiter.api.Test;
import org.tap4j.model.TestSet;
import org.tap4j.parser.tap13.Tap13Parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests the parsing of nested TAP 13 test sets (subtests).
 *
 * <p>These tests verify how indentation and structural TAP elements are
 * used to identify subtests and associate them with their corresponding
 * parent test results.</p>
 *
 * <p>The test cases cover consecutive and nested subtests, reconstruction
 * of intermediate parsing contexts when indentation decreases, handling
 * of incidental indented content, and parsing with subtest support
 * disabled.</p>
 *
 * @since 5.0
 */
public class TestTap13Nesting {

    /**
     * Verifies that consecutive and nested subtests are associated with
     * the correct following test results.
     *
     * <p>Also verifies that a subtest nested within another subtest is
     * correctly represented in the resulting test set hierarchy.</p>
     */
    @Test
    public void associatesConsecutiveAndNestedSubtestsWithFollowingResults() {
        TestSet root = new Tap13Parser().parseTapStream("""
                1..3
                ok 1 - first
                    1..1
                        1..1
                        ok 1 - inner
                    ok 1 - middle
                ok 2 - second
                    1..1
                    ok 1 - another child
                ok 3 - third
                """);

        assertNull(root.getTestResult(1).getSubtest());
        TestSet child = root.getTestResult(2).getSubtest();
        assertNotNull(child);
        assertNotNull(child.getTestResult(1).getSubtest());
        assertNotNull(root.getTestResult(3).getSubtest());
        assertEquals(1, root.getTestResult(3).getSubtest().getTestResults().size());
    }

    /**
     * Verifies that intermediate test contexts are reconstructed when
     * indentation decreases across multiple nesting levels.
     *
     * <p>Ensures that a grandchild test set remains associated with its
     * immediate parent, even when the input transitions directly from
     * the grandchild indentation level to the parent level.</p>
     */
    @Test
    public void reconstructsIntermediateContextOnDedent() {
        TestSet root = new Tap13Parser().parseTapStream("""
                1..1
                        ok 1 - grandchild
                        1..1
                    ok 1 - child
                    1..1
                ok 1 - parent
                """);
        TestSet child = root.getTestResult(1).getSubtest();
        assertNotNull(child);
        assertNotNull(child.getTestResult(1).getSubtest());
        assertEquals(1, child.getTestResult(1).getSubtest().getTestResults().size());
    }

    /**
     * Verifies that incidental indented content does not create subtests.
     *
     * <p>Indented comments and unrecognised output alone must not be
     * interpreted as structural evidence of a nested test set.</p>
     */
    @Test
    public void incidentalIndentedLinesDoNotCreateSubtests() {
        TestSet root = new Tap13Parser().parseTapStream("""
                1..2
                ok 1 - first
                  # indented comment
                    irrelevant output
                ok 2 - second
                """);
        assertEquals(2, root.getTestResults().size());
        assertNull(root.getTestResult(1).getSubtest());
        assertNull(root.getTestResult(2).getSubtest());
    }

    /**
     * Verifies that nested TAP content is ignored when subtest support
     * is disabled.
     *
     * <p>Test results and plans inside nested content must not create
     * subtest model elements or alter the root test set.</p>
     */
    @Test
    public void disabledSubtestsIgnoreNestedContent() {
        TestSet root = new Tap13Parser(false).parseTapStream("""
                1..2
                ok 1 - first
                    1..1
                    ok 1 - child
                ok 2 - second
                """);
        assertEquals(2, root.getTestResults().size());
        assertNull(root.getTestResult(1).getSubtest());
        assertNull(root.getTestResult(2).getSubtest());
    }
}
