package pl.put.poznan.tools.logic;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Prefix tree representing dot-separated JSON property paths used by field filtering decorators.
 */
final class FieldPathTree {

    private boolean terminal;
    private final Map<String, FieldPathTree> children = new LinkedHashMap<>();

    /**
     * Builds a prefix tree from dot-separated property paths (for example {@code "user.address.city"}).
     *
     * @param paths collection of property paths
     * @return root node of the constructed path tree
     * @throws NullPointerException     if {@code paths} is {@code null}
     * @throws IllegalArgumentException if any path or path segment is {@code null} or blank
     */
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

    /**
     * @return {@code true} if a configured property path ends at this node
     */
    boolean isTerminal() {
        return terminal;
    }

    /**
     * @param fieldName direct child property name
     * @return child tree node, or {@code null} if the field is not present in the tree
     */
    FieldPathTree child(String fieldName) {
        return children.get(fieldName);
    }
}