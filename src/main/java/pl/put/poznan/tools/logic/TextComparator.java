package pl.put.poznan.tools.logic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class TextComparator {

    public ComparisonResult compare(String left, String right) {
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(right, "right");

        List<String> leftLines = splitLines(left);
        List<String> rightLines = splitLines(right);
        int maxLines = Math.max(leftLines.size(), rightLines.size());

        List<LineDifference> differences = new ArrayList<>();
        for (int i = 0; i < maxLines; i++) {
            String leftLine = (i < leftLines.size()) ? leftLines.get(i) : null;
            String rightLine = (i < rightLines.size()) ? rightLines.get(i) : null;
            if (!Objects.equals(leftLine, rightLine)) {
                differences.add(new LineDifference(i + 1, leftLine, rightLine));
            }
        }

        return new ComparisonResult(differences);
    }

    private List<String> splitLines(String text) {
        if (text.isEmpty()) {
            return Collections.emptyList();
        }
        String normalized = text.replace("\r\n", "\n").replace("\r", "\n");
        return Arrays.asList(normalized.split("\n", -1));
    }
}