package pl.put.poznan.tools.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable result of a line-by-line text comparison containing all detected {@link LineDifference} entries.
 */
public final class ComparisonResult {

    private final List<LineDifference> differences;

    /**
     * Creates a comparison result backed by an unmodifiable copy of the given differences list.
     *
     * @param differences list of line differences found during comparison
     * @throws NullPointerException if {@code differences} is {@code null}
     */
    public ComparisonResult(List<LineDifference> differences) {
        Objects.requireNonNull(differences, "differences");
        this.differences = Collections.unmodifiableList(new ArrayList<>(differences));
    }

    /**
     * @return unmodifiable list of differing lines ordered by line number
     */
    public List<LineDifference> getDifferences() {
        return differences;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComparisonResult)) return false;
        ComparisonResult that = (ComparisonResult) o;
        return differences.equals(that.differences);
    }

    @Override
    public int hashCode() {
        return differences.hashCode();
    }

    @Override
    public String toString() {
        return "ComparisonResult{differences=" + differences + "}";
    }
}