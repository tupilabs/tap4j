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

import org.yaml.snakeyaml.Yaml;

import java.util.Collections;
import java.util.Map;

/**
 * Parses TAP diagnostic information encoded in YAML format.
 *
 * <p>Diagnostic content is collected incrementally through
 * {@link #accept(String)} and stored until {@link #finish()} is invoked.</p>
 *
 * <p>When parsing is completed, the collected content is processed using
 * SnakeYAML and converted into a {@link Map} containing the diagnostic
 * entries.</p>
 *
 * <p>TAP diagnostics are expected to contain a YAML mapping at the root
 * level. Empty diagnostic content results in a {@code null} return value.
 * YAML documents containing a non-mapping root value are rejected.</p>
 *
 * <p>Instances are single-use. Once {@link #finish()} has been called,
 * additional calls to either {@link #accept(String)} or
 * {@link #finish()} are not permitted.</p>
 *
 * @since 5.0
 */
public final class YamlDiagnosticParser implements DiagnosticParser {

    /**
     * Buffer containing the diagnostic YAML content accumulated from
     * successive calls to {@link #accept(String)}.
     *
     * <p>A newline is appended after each accepted line to preserve the
     * original line structure.</p>
     */
    private final StringBuilder buffer = new StringBuilder();
    /**
     * Indicates whether corrupted YAML diagnostic content should be discarded
     * and replaced with a generic processing error entry.
     *
     * <p>When enabled, YAML parsing failures do not propagate to the caller.
     * Instead, a map containing a generic error message is returned.</p>
     *
     * <p>When disabled, YAML parsing exceptions are propagated normally.</p>
     */
    private final boolean removeYamlIfCorrupted;
    /**
     * Indicates whether diagnostic parsing has been completed.
     *
     * <p>Once set to {@code true}, the parser cannot accept additional
     * content or be finalised again.</p>
     */
    private boolean finished;

    /**
     * Creates a YAML diagnostic parser.
     *
     * <p>Corrupted YAML diagnostic content is not automatically discarded.
     * Parsing errors are propagated to the caller.</p>
     */
    public YamlDiagnosticParser() {
        this(false);
    }

    /**
     * Creates a YAML diagnostic parser with the specified corrupted YAML
     * handling behaviour.
     *
     * @param removeYamlIfCorrupted whether corrupted YAML diagnostic content
     *         should be discarded and replaced with a generic processing
     *         error entry instead of propagating the parsing exception
     */
    public YamlDiagnosticParser(boolean removeYamlIfCorrupted) {
        this.removeYamlIfCorrupted = removeYamlIfCorrupted;
    }

    /**
     * Appends a line of YAML diagnostic content to the internal buffer.
     *
     * <p>The supplied line is preserved and followed by a newline character
     * so that multiline YAML structures can be reconstructed when parsing
     * is completed.</p>
     *
     * @param line the YAML diagnostic content line to append
     * @throws IllegalStateException if parsing has already been completed
     */
    @Override
    public void accept(String line) {
        if (finished) {
            throw new IllegalStateException(
                    "Diagnostic parser has already finished.");
        }

        buffer.append(line).append('\n');
    }

    /**
     * Completes parsing of the accumulated YAML diagnostic content.
     *
     * <p>The buffered content is parsed using SnakeYAML. If the resulting
     * document is empty, {@code null} is returned. Otherwise, the root
     * YAML value must be a mapping, which is returned as a
     * {@code Map<String, Object>}.</p>
     *
     * <p>The parser is marked as finished before the YAML content is
     * processed. Consequently, it cannot be reused even if YAML parsing
     * fails.</p>
     *
     * <p>If corrupted YAML handling is enabled, parsing failures are suppressed
     * and a map containing a generic TAP processing error entry is returned
     * instead.</p>
     *
     * @return the parsed YAML mapping, or {@code null} if the diagnostic
     *         content is empty
     * @throws IllegalStateException if parsing has already been completed
     * @throws IllegalArgumentException if the YAML document's root value
     *         is not a mapping
     */
    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> finish() {

        if (finished) {
            throw new IllegalStateException(
                    "Diagnostic parser has already finished.");
        }

        finished = true;

        try {
            Object result = new Yaml().load(buffer.toString());

            if (result == null) {
                return null;
            }

            if (!(result instanceof Map)) {
                throw new IllegalArgumentException(
                        "TAP diagnostics must contain a YAML mapping.");
            }

            return (Map<String, Object>) result;
        } catch (RuntimeException ex) {
            if (!removeYamlIfCorrupted) {
                throw ex;
            }
            return Collections.<String, Object>singletonMap("TAP processing error",
                    "could not parse original diagnostic YAML data");
        }
    }
}
