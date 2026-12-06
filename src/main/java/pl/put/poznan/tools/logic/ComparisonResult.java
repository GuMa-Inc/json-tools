package pl.put.poznan.tools.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ComparisonResult {

    private final List<LineDifference> differences;

    public ComparisonResult(List<LineDifference> differences) {
        Objects.requireNonNull(differences, "differences");
        this.differences = Collections.unmodifiableList(new ArrayList<>(differences));
    }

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