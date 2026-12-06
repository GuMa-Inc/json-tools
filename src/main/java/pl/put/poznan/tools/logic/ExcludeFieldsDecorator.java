package pl.put.poznan.tools.logic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import pl.put.poznan.tools.logic.model.JsonDocument;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Decorator that removes specified dot-separated property paths from a {@link JsonDocument}
 * while preserving container structures and array element positions.
 */
public class ExcludeFieldsDecorator extends JsonTransformerDecorator {

    private final Set<String> properties;
    private final FieldPathTree pathTree;

    /**
     * Creates a decorator excluding the given property paths.
     *
     * @param wrapped    delegate transformer
     * @param properties dot-separated property paths to remove
     * @throws NullPointerException     if {@code wrapped} or {@code properties} is {@code null}
     * @throws IllegalArgumentException if any property path is {@code null} or blank
     */
    public ExcludeFieldsDecorator(JsonTransformer wrapped, Collection<String> properties) {
        super(wrapped);
        Objects.requireNonNull(properties, "properties");
        this.pathTree = FieldPathTree.fromPaths(properties);
        this.properties = Collections.unmodifiableSet(new LinkedHashSet<>(properties));
    }

    /**
     * @return unmodifiable set of excluded property paths
     */
    public Set<String> getProperties() {
        return properties;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public JsonOutput transform(JsonDocument document) {
        JsonOutput output = super.transform(document);
        JsonDocument copy = output.getDocument().copy();
        excludeFromNode(copy.getRoot(), pathTree);
        return output.withDocument(copy);
    }

    // Removes only the listed fields. Containers emptied by this stay in place
    // and array elements keep their positions, so the shape of the data is unchanged.
    private void excludeFromNode(JsonNode node, FieldPathTree tree) {
        if (node.isObject()) {
            excludeFromObject((ObjectNode) node, tree);
        } else if (node.isArray()) {
            for (JsonNode element : node) {
                excludeFromNode(element, tree);
            }
        }
    }

    private void excludeFromObject(ObjectNode objectNode, FieldPathTree tree) {
        var iterator = objectNode.fields();
        while (iterator.hasNext()) {
            Map.Entry<String, JsonNode> entry = iterator.next();
            FieldPathTree childTree = tree.child(entry.getKey());
            if (childTree == null) {
                continue;
            }
            if (childTree.isTerminal()) {
                iterator.remove();
            } else {
                excludeFromNode(entry.getValue(), childTree);
            }
        }
    }
}
