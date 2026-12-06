package pl.put.poznan.tools.logic;

import java.util.Objects;

public final class LineDifference {

    private final int line;
    private final String text1;
    private final String text2;

    public LineDifference(int line, String text1, String text2) {
        if (line < 1) {
            throw new IllegalArgumentException("line must be >= 1");
        }
        this.line = line;
        this.text1 = text1;
        this.text2 = text2;
    }

    public int getLine() {
        return line;
    }

    public String getText1() {
        return text1;
    }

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