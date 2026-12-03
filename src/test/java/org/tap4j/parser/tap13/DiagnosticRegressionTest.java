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
package org.tap4j.parser.tap13;

import org.junit.jupiter.api.Test;
import org.tap4j.parser.ParserException;
import org.tap4j.parser.tap13.diagnostic.DiagnosticContext;
import org.tap4j.parser.tap13.diagnostic.YamlDiagnosticParser;
import org.tap4j.parser.tap13.event.DiagnosticContentEvent;
import org.tap4j.parser.tap13.event.DiagnosticEndEvent;
import org.tap4j.parser.tap13.event.DiagnosticStartEvent;
import org.tap4j.parser.tap13.event.PlanEvent;
import org.tap4j.parser.tap13.event.TestResultEvent;
import org.tap4j.parser.tap13.state.ParserContext;
import org.tap4j.parser.tap13.state.TapStateMachine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DiagnosticRegressionTest {
    @Test
    public void diagnosticCannotAttachToResultBeforePlan() {
        ParserContext context = new ParserContext();
        TapStateMachine machine = new TapStateMachine(context);
        machine.accept(new TestResultEvent(true, 1, null, null, null, 1, 0, null));
        machine.accept(new PlanEvent(1, 1, null, null, 2, 0));
        assertThrows(ParserException.class, () -> machine.accept(new DiagnosticStartEvent(3, 2)));
    }

    @Test
    public void malformedYamlIsStrictByDefaultAndCanBeReplaced() {
        YamlDiagnosticParser strict = new YamlDiagnosticParser();
        strict.accept("value: [broken");
        assertThrows(RuntimeException.class, strict::finish);

        ParserContext context = new ParserContext();
        TapStateMachine machine = new TapStateMachine(context, true);
        machine.accept(new TestResultEvent(false, 1, null, null, null, 1, 0, null));
        machine.accept(new DiagnosticStartEvent(2, 2));
        machine.accept(new DiagnosticContentEvent("value: [broken", 3, 2));
        machine.accept(new DiagnosticEndEvent(4, 2));
        assertEquals("could not parse original diagnostic YAML data", context.getRootTestSet()
                .getTestResults().getFirst().getDiagnostic().get("TAP processing error"));
    }

    @Test
    public void terminatorMustNotBeMoreIndentedThanStart() {
        DiagnosticContext context = new DiagnosticContext(null, 4);
        assertTrue(context.isTerminatorIndentation(4));
        assertTrue(context.isTerminatorIndentation(2));
        assertFalse(context.isTerminatorIndentation(5));
    }
}
