package org.tap4j.parser;

import org.junit.jupiter.api.Test;
import org.tap4j.model.TestSet;
import org.tap4j.parser.tap13.Tap13Parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class TestTap13Nesting {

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