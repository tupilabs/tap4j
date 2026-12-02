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

package org.tap4j.consumer.issue3504508;

import org.junit.jupiter.api.Test;
import org.tap4j.BaseTapTest;
import org.tap4j.consumer.TapConsumer;
import org.tap4j.consumer.TapConsumerFactory;
import org.tap4j.model.TestSet;
import org.tap4j.parser.tap13.Tap13Parser;
import org.tap4j.producer.Producer;
import org.tap4j.producer.TapProducer;

import java.io.File;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests for subtests.
 *
 * @since 0.1
 */
public class TestIssue3504508 extends BaseTapTest {

    @Test
    public void testTapConsumer() {
        final TestSet testSet = getTestSet(new Tap13Parser(/* enable subtests*/ true), "/org/tap4j/consumer/issue3504508/sample.tap");
        assertNull(testSet.getTestResult(1).getSubtest());
        assertNotNull(testSet.getTestResult(2).getSubtest()
                .getTestResult(2).getSubtest());
        assertEquals(3, testSet.getTestResults().size());
    }

    @Test
    public void testProducingSubtests() {
        final String expected = """
                1..3
                ok 1 - First test
                    1..2
                    ok 1 - This is a subtest
                        1..2
                        ok 1 - This is a subtest
                        ok 2 - So is this
                    ok 2 - So is this
                ok 2 - An example subtest
                ok 3 - Third test
                """;
        final TapConsumer consumer = TapConsumerFactory.makeTap13YamlConsumer();
        final TestSet testSet = consumer.load(new File(Objects.requireNonNull(TestIssue3504508.class
                .getResource("/org/tap4j/consumer/issue3504508/sample.tap")).getFile()));
        final Producer producer = new TapProducer();
        assertEquals(expected, producer.dump(testSet));
    }

}
