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

import java.util.Map;

/**
 * Defines the contract for parsing diagnostic information associated with
 * TAP 13 test results.
 *
 * <p>Diagnostic data is supplied incrementally, one line at a time, through
 * {@link #accept(String)}. Once all diagnostic content has been received,
 * {@link #finish()} completes the parsing process and returns the resulting
 * structured diagnostic data.</p>
 *
 * <p>Implementations are responsible for maintaining the intermediate
 * parsing state and converting the collected diagnostic content into a
 * {@link Map} representation.</p>
 *
 * <p>The returned mapping uses string keys and object values to accommodate
 * the different data types supported by the diagnostic format.</p>
 *
 * @since 5.0
 */
public interface DiagnosticParser {

    /**
     * Supplies a line of diagnostic content to the parser.
     *
     * <p>Lines are provided in their original input order. Implementations
     * may buffer the content until {@link #finish()} is invoked.</p>
     *
     * @param line the diagnostic content line to process
     */
    void accept(String line);

    /**
     * Completes diagnostic parsing and returns the resulting structured data.
     *
     * <p>This method finalises the parsing process and returns the diagnostic
     * content as a mapping of string keys to their corresponding values.</p>
     *
     * @return the parsed diagnostic mapping, or {@code null} if no diagnostic
     *         data was provided
     */
    Map<String, Object> finish();
}
