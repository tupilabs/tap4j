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
package org.tap4j.parser.tap13.classifier;

import org.tap4j.parser.tap13.event.BailOutEvent;
import org.tap4j.parser.tap13.event.CommentEvent;
import org.tap4j.parser.tap13.event.FooterEvent;
import org.tap4j.parser.tap13.event.PlanEvent;
import org.tap4j.parser.tap13.event.TapEvent;
import org.tap4j.parser.tap13.event.TestResultEvent;
import org.tap4j.parser.tap13.event.UnknownLineEvent;
import org.tap4j.parser.tap13.event.VersionEvent;

/**
 * Classifies individual TAP version 13 input lines into typed parser events.
 *
 * <p>This class is responsible for recognising TAP constructs and converting
 * them into their corresponding {@link org.tap4j.parser.tap13.event.TapEvent}
 * implementations. It does not modify the parser context, maintain parsing
 * state, or construct the resulting TAP object model.</p>
 *
 * <h2>Classification</h2>
 *
 * <p>Each input line is examined independently and classified according to
 * its content. Supported constructs include:</p>
 *
 * <ul>
 *   <li>TAP version declarations ({@link VersionEvent})</li>
 *   <li>Test plans ({@link PlanEvent})</li>
 *   <li>Successful and unsuccessful test results ({@link TestResultEvent})</li>
 *   <li>Comments ({@link CommentEvent})</li>
 *   <li>Bailout instructions and their optional comments
 *       ({@link BailOutEvent})</li>
 *   <li>TAP stream footers ({@link FooterEvent})</li>
 * </ul>
 *
 * <p>Blank lines are ignored and do not produce events.</p>
 *
 * <p>Lines that cannot be recognised are represented by
 * {@link UnknownLineEvent}. Their subsequent handling and validation are
 * delegated to the parser state machine.</p>
 *
 * <h2>Indentation</h2>
 *
 * <p>Leading spaces and tabs are counted separately from the line content.
 * The indentation level is included in generated events so that downstream
 * parser components can determine the nesting level of TAP constructs.</p>
 *
 * <p>Diagnostic block recognition and processing are handled separately
 * by {@link org.tap4j.parser.tap13.Tap13Parser}.</p>
 *
 * <h2>Architecture</h2>
 *
 * <p>The classifier is stateless. It does not retain information between
 * invocations, making it suitable for use as an independent component
 * within the line-oriented, event-driven TAP 13 parser introduced in
 * tap4j 5.x.</p>
 *
 * @see org.tap4j.parser.tap13.event.TapEvent
 * @see org.tap4j.parser.tap13.state.TapStateMachine
 * @since 5.0
 */
public final class TapLineClassifier {

    /**
     * Classifies a TAP input line into its corresponding parser event.
     *
     * <p>The line is examined independently, without modifying parser state
     * or retaining information between invocations.</p>
     *
     * <p>Blank lines return null. Lines that do not match a recognised
     * TAP construct are represented by {@code UnknownLineEvent}.</p>
     *
     * @param line the input line to classify
     * @param lineNumber the line number in the input stream
     * @return the corresponding TAP event, or null if the line is blank
     * @throws IllegalArgumentException if the line is null
     */

    public TapEvent classify(String line, int lineNumber) {

        if (line == null) {
            throw new IllegalArgumentException("Line cannot be null.");
        }

        int indentation = countIndentation(line);
        String content = line.substring(indentation);

        if (content.isEmpty()) {
            return null;
        }

        if (content.startsWith("TAP version ")) {
            return classifyVersion(content, lineNumber, indentation);
        }

        if ((content.regionMatches(true, 0, "TAP end", 0, 7)
                && isBoundary(content, 7))
                || (content.regionMatches(true, 0, "TAP done", 0, 8)
                && isBoundary(content, 8))) {

            int hash = content.indexOf('#');

            String comment = null;

            if (hash >= 0) {
                String text = content.substring(hash + 1).trim();

                if (!text.isEmpty()) {
                    comment = text;
                }
            }

            return new FooterEvent(
                    comment,
                    lineNumber,
                    indentation
            );
        }

        if (content.startsWith("Bail out!")
                && isBoundary(content, 9)) {

            String bailoutText = content.substring(9);

            // Remove the separator between "Bail out!" and its reason.
            if (!bailoutText.isEmpty()
                    && Character.isWhitespace(bailoutText.charAt(0))) {
                bailoutText = bailoutText.substring(1);
            }

            int hash = bailoutText.indexOf('#');

            String reason;
            String comment = null;

            if (hash >= 0) {
                reason = bailoutText.substring(0, hash);

                String commentText = bailoutText.substring(hash + 1).trim();

                if (!commentText.isEmpty()) {
                    comment = commentText;
                }
            } else {
                reason = bailoutText;
            }

            return new BailOutEvent(
                    reason,
                    comment,
                    lineNumber,
                    indentation
            );
        }

        if (content.startsWith("#")) {
            return new CommentEvent(
                    content.substring(1).trim(),
                    lineNumber,
                    indentation
            );
        }

        if (startsWithResult(content, "not ok")) {
            return classifyTestResult(
                    content, false, lineNumber, indentation);
        }

        if (startsWithResult(content, "ok")) {
            return classifyTestResult(
                    content, true, lineNumber, indentation);
        }

        if (startsWithDigit(content)) {
            TapEvent plan = classifyPlan(content, lineNumber, indentation);

            if (plan != null) {
                return plan;
            }
        }

        return new UnknownLineEvent(
                content,
                lineNumber,
                indentation
        );
    }

    /**
     * Classifies a TAP version declaration.
     *
     * <p>Extracts the version number and optional comment from the declaration.
     * Lines that do not match the expected version declaration format are
     * represented by {@code UnknownLineEvent}.</p>
     *
     * @param content the line content without leading indentation
     * @param lineNumber the line number in the input
     * @param indentation the number of leading whitespace characters
     * @return a VersionEvent, or an UnknownLineEvent if the declaration is malformed
     */
    private TapEvent classifyVersion(
            String content,
            int lineNumber,
            int indentation) {

        int hash = content.indexOf('#');

        String versionText = hash >= 0
                ? content.substring(0, hash).trim()
                : content.trim();

        if (!versionText.matches("TAP version \\d+")) {
            return new UnknownLineEvent(
                    content, lineNumber, indentation);
        }

        int version = Integer.parseInt(
                versionText.substring("TAP version ".length()));

        String comment = null;

        if (hash >= 0) {
            String text = content.substring(hash + 1).trim();

            if (!text.isEmpty()) {
                comment = text;
            }
        }

        return new VersionEvent(
                version,
                lineNumber,
                indentation,
                comment
        );
    }

    /**
     * Classifies a TAP test plan.
     *
     * <p>Extracts the initial and final test numbers, along with any optional
     * SKIP directive or trailing comment.</p>
     *
     * <p>Lines that do not match the expected plan format return null,
     * allowing the caller to continue classifying the line.</p>
     *
     * @param content the line content without leading indentation
     * @param lineNumber the line number in the input
     * @param indentation the number of leading whitespace characters
     * @return a PlanEvent, or null if the line is not a valid plan
     */

    private TapEvent classifyPlan(
            String content, int lineNumber, int indentation) {

        int position = 0;

        while (position < content.length()
                && Character.isDigit(content.charAt(position))) {
            position++;
        }

        if (position == 0 || position + 1 >= content.length()) {
            return null;
        }

        if (content.charAt(position) != '.'
                || content.charAt(position + 1) != '.') {
            return null;
        }

        try {
            final int first = Integer.parseInt(content.substring(0, position));

            position += 2;

            int end = position;

            while (end < content.length()
                    && Character.isDigit(content.charAt(end))) {
                end++;
            }

            if (end == position) {
                return null;
            }

            final int last = Integer.parseInt(
                    content.substring(position, end));

            if (end < content.length()
                    && !Character.isWhitespace(content.charAt(end))
                    && content.charAt(end) != '#') {
                return null;
            }

            String skipReason = null;
            String comment = null;

            int hash = content.indexOf('#', end);

            if (hash >= 0) {
                String text = content.substring(hash + 1).trim();

                if (text.matches("(?i)^SKIP(?:\\s+.*)?$")) {
                    skipReason = text.length() > 4
                            ? text.substring(4).trim()
                            : "";
                } else if (!text.isEmpty()) {
                    comment = text;
                }
            }

            return new PlanEvent(
                    first,
                    last,
                    skipReason,
                    comment,
                    lineNumber,
                    indentation
            );

        } catch (NumberFormatException ex) {
            return new UnknownLineEvent(
                    content, lineNumber, indentation);
        }
    }

    /**
     * Classifies a TAP test result.
     *
     * <p>Extracts the test number, description, optional directive
     * (SKIP or TODO), directive description, and trailing comment.</p>
     *
     * <p>The success status is determined by the caller based on whether
     * the input begins with "ok" or "not ok".</p>
     *
     * @param content the line content without leading indentation
     * @param successful whether the test result represents a successful test
     * @param lineNumber the line number in the input
     * @param indentation the number of leading whitespace characters
     * @return the corresponding TestResultEvent
     */
    private TapEvent classifyTestResult(
            String content,
            boolean successful,
            int lineNumber,
            int indentation) {

        int position = successful ? 2 : 6;

        while (position < content.length()
                && Character.isWhitespace(content.charAt(position))) {
            position++;
        }

        Integer testNumber = null;

        final int numberStart = position;

        while (position < content.length()
                && Character.isDigit(content.charAt(position))) {
            position++;
        }

        if (position > numberStart) {
            if (position == content.length()
                    || Character.isWhitespace(content.charAt(position))
                    || content.charAt(position) == '#') {

                try {
                    testNumber = Integer.parseInt(
                            content.substring(numberStart, position));
                } catch (NumberFormatException ex) {
                    return new UnknownLineEvent(
                            content, lineNumber, indentation);
                }
            } else {
                position = numberStart;
            }
        }

        int hash = content.indexOf('#', position);

        String description;
        String directive = null;
        String directiveDescription = null;
        String comment = null;

        if (hash >= 0) {
            description = content.substring(position, hash).trim();

            String directiveText = content.substring(hash + 1).trim();

            if (!directiveText.isEmpty()) {
                int separator = firstWhitespace(directiveText);

                String firstToken = separator < 0
                        ? directiveText
                        : directiveText.substring(0, separator);

                if ("SKIP".equalsIgnoreCase(firstToken)
                        || "TODO".equalsIgnoreCase(firstToken)) {

                    directive = firstToken;

                    if (separator >= 0) {
                        directiveDescription =
                                directiveText.substring(separator).trim();
                    }
                } else {
                    comment = directiveText;
                }
            }
        } else {
            description = content.substring(position).trim();
        }

        return new TestResultEvent(
                successful,
                testNumber,
                description,
                directive,
                directiveDescription,
                lineNumber,
                indentation,
                comment
        );
    }

    /**
     * Checks whether the content starts with a result keyword.
     *
     * @param content the line content
     * @param result the result keyword
     * @return {@code true} if the keyword is followed by whitespace or the end
     *         of the content
     */
    private boolean startsWithResult(String content, String result) {
        return content.startsWith(result)
                && isBoundary(content, result.length());
    }

    /**
     * Checks whether a position marks a word boundary.
     *
     * @param content the text to check
     * @param position the position after the word
     * @return {@code true} if the position is at the end or followed by
     *         whitespace
     */
    private boolean isBoundary(String content, int position) {
        return position == content.length()
                || Character.isWhitespace(content.charAt(position));
    }

    /**
     * Checks whether the content starts with a digit.
     *
     * @param content the line content
     * @return {@code true} if the first character is a digit
     */
    private boolean startsWithDigit(String content) {
        return !content.isEmpty()
                && Character.isDigit(content.charAt(0));
    }

    /**
     * Counts the leading spaces and tabs in a line.
     *
     * <p>Each space or tab character contributes one unit of indentation.
     * Other whitespace characters are not included.</p>
     *
     * @param line the line to inspect
     * @return the number of leading spaces and tabs
     */
    private int countIndentation(String line) {
        int position = 0;

        while (position < line.length()
                && (line.charAt(position) == ' '
                || line.charAt(position) == '\t')) {
            position++;
        }

        return position;
    }

    /**
     * Finds the first whitespace character in the text.
     *
     * @param text the text to inspect
     * @return the index of the first whitespace character, or {@code -1}
     *         if none is found
     */
    private int firstWhitespace(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isWhitespace(text.charAt(i))) {
                return i;
            }
        }

        return -1;
    }
}
