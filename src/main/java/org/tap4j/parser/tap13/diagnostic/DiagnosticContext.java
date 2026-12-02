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
package org.tap4j.parser.tap13.diagnostic;

import org.tap4j.model.TapElement;

/**
 * Maintains the context required to parse a TAP diagnostic block.
 *
 * <p>A diagnostic block contains additional information associated with a
 * preceding TAP element, typically a {@link org.tap4j.model.TestResult}.
 * In TAP version 13, diagnostic data is commonly represented as YAML.</p>
 *
 * <p>This class associates the diagnostic content with its target model
 * element and maintains the parser responsible for processing the content.</p>
 *
 * <p>The indentation level at which the diagnostic block starts is also
 * retained. This information allows the parser to distinguish the actual
 * YAML document boundaries from content that merely resembles TAP or YAML
 * document markers within multiline diagnostic values.</p>
 *
 * <p>The diagnostic block's starting indentation is used to identify
 * its closing marker. A terminator is recognised when its indentation
 * is equal to or less than the indentation at which the block started.</p>
 *
 * <p>A {@code DiagnosticContext} is created when a diagnostic block begins
 * and discarded when the block has been completely processed.</p>
 *
 * @see DiagnosticParser
 * @see YamlDiagnosticParser
 * @since 5.0
 */
public final class DiagnosticContext {

    /**
     * The TAP model element to which the parsed diagnostic data belongs.
     */
    private final TapElement target;

    /**
     * The parser responsible for processing the diagnostic content.
     */
    private final DiagnosticParser parser;

    /**
     * The indentation level at which the diagnostic block begins.
     *
     * <p>This value is retained to help identify diagnostic block boundaries
     * and distinguish structural markers from similar content embedded
     * within multiline diagnostic values.</p>
     */
    private final int indentation;

    /**
     * Creates a diagnostic context for the specified TAP element.
     *
     * <p>A new {@link YamlDiagnosticParser} is created to process the
     * diagnostic content associated with the target element.</p>
     *
     * @param target the TAP element associated with the diagnostics
     * @param indentation the indentation level at which the diagnostic
     *         block begins
     */
    public DiagnosticContext(TapElement target, int indentation) {
        this(target, indentation, false);
    }

    /**
     * Creates a diagnostic context for the specified TAP element.
     *
     * <p>A new {@link YamlDiagnosticParser} is created to process the
     * diagnostic content associated with the target element.</p>
     *
     * <p>The corrupted YAML handling option determines whether diagnostic
     * content that cannot be parsed as YAML should be discarded rather
     * than causing parsing to fail.</p>
     *
     * @param target the TAP element associated with the diagnostics
     * @param indentation the indentation level at which the diagnostic
     *         block begins
     * @param removeYamlIfCorrupted whether corrupted YAML diagnostics
     *         should be discarded instead of causing a parsing error
     */
    public DiagnosticContext(TapElement target, int indentation, boolean removeYamlIfCorrupted) {
        this.target = target;
        this.indentation = indentation;
        this.parser = new YamlDiagnosticParser(removeYamlIfCorrupted);
    }

    /**
     * Returns the TAP element associated with this diagnostic context.
     *
     * @return the target TAP element
     */
    public TapElement getTarget() {
        return target;
    }

    /**
     * Returns the parser responsible for processing diagnostic content.
     *
     * @return the diagnostic parser
     */
    public DiagnosticParser getParser() {
        return parser;
    }

    /**
     * Returns the indentation level at which the diagnostic block begins.
     *
     * @return the diagnostic block's starting indentation
     */
    public int getIndentation() {
        return indentation;
    }

    /**
     * Determines whether the specified indentation is valid for a
     * diagnostic block terminator.
     *
     * <p>A terminator is considered valid when its indentation is equal
     * to or less than the indentation at which the diagnostic block began.
     * This allows the parser to recognise the end of a diagnostic block
     * when the closing marker returns to the block's original indentation
     * level or an enclosing level.</p>
     *
     * @param indentation the indentation level of the candidate terminator
     * @return true if the indentation is equal to or less than the
     *         diagnostic block's starting indentation
     */

    public boolean isTerminatorIndentation(int indentation) {
        return indentation <= this.indentation;
    }
}
