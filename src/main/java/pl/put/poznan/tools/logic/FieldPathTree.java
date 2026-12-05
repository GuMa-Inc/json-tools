package pl.put.poznan.tools.logic;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

final class FieldPathTree {

    private boolean terminal;
    private final Map<String, FieldPathTree> children = new LinkedHashMap<>();

    static FieldPathTree fromPaths(Collection<String> paths) {
        Objects.requireNonNull(paths, "properties");
        FieldPathTree root = new FieldPathTree();
        for (String path : paths) {
            if (path == null || path.isBlank()) {
                throw new IllegalArgumentException("Property path must not be null or blank");
            }
            String[] segments = path.split("\\.", -1);
            FieldPathTree current = root;
            for (String segment : segments) {
                if (segment.isBlank()) {
                    throw new IllegalArgumentException("Invalid property path: '" + path + "'");
                }
                current = current.children.computeIfAbsent(segment, k -> new FieldPathTree());
            }
            current.terminal = true;
        }
        return root;
    }

    boolean isTerminal() {
        return terminal;
    }

    FieldPathTree child(String fieldName) {
        return children.get(fieldName);
    }
}