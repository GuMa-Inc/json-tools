package pl.put.poznan.tools.logic;

import java.util.Objects;

/**
 * Represents a single line-by-line discrepancy between two compared texts.
 */
public final class LineDifference {

    private final int line;
    private final String text1;
    private final String text2;

    /**
     * Creates a line difference entry.
     *
     * @param line  1-based line number where the texts differ
     * @param text1 line content from the first text, or {@code null} if the first text has fewer lines
     * @param text2 line content from the second text, or {@code null} if the second text has fewer lines
     * @throws IllegalArgumentException if {@code line} is less than 1
     */
    public LineDifference(int line, String text1, String text2) {
        if (line < 1) {
            throw new IllegalArgumentException("line must be >= 1");
        }
        this.line = line;
        this.text1 = text1;
        this.text2 = text2;
    }

    /**
     * @return 1-based line number of the difference
     */
    public int getLine() {
        return line;
    }

    /**
     * @return line content from the first text, or {@code null} if absent
     */
    public String getText1() {
        return text1;
    }

    /**
     * @return line content from the second text, or {@code null} if absent
     */
    public String getText2() {
        return text2;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LineDifference)) return false;
        LineDifference that = (LineDifference) o;
        return line == that.line
                && Objects.equals(text1, that.text1)
                && Objects.equals(text2, that.text2);
    }

    @Override
    public int hashCode() {
        return Objects.hash(line, text1, text2);
    }

    @Override
    public String toString() {
        return "LineDifference{line=" + line + ", text1=" + text1 + ", text2=" + text2 + "}";
    }
}