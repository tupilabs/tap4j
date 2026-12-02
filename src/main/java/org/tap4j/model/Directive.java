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
package org.tap4j.model;

import org.tap4j.util.DirectiveValues;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents a Test Directive. Usually it would be a TO DO or SKIP directive.
 *
 * @param directiveValue Directive Value (TO DO, SKIP).
 * @param reason Reason for the directive.
 * @since 1.0
 */
public record Directive(DirectiveValues directiveValue, String reason) implements Serializable {

    /**
     * Serial Version UID.
     */
    @Serial
    private static final long serialVersionUID = 8183935213177175225L;

    /**
     * Constructor with parameters.
     *
     * @param directiveValue Directive Value.
     * @param reason Reason for the directive.
     */
    public Directive {
    }

    /**
     * @return Directive Value.
     */
    @Override
    public DirectiveValues directiveValue() {
        return this.directiveValue;
    }

    /**
     * @return Reason for the directive.
     */
    @Override
    public String reason() {
        return this.reason;
    }

}
