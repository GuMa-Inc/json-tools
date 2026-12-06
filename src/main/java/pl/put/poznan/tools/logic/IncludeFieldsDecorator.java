package pl.put.poznan.tools.logic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Decorator that retains only specified dot-separated property paths in a {@link JsonDocument}.
 * <p>
 * Preserves container structure and array positions (replacing scalar array elements with {@code null}),
 * and returns a {@code null} JSON document when the root is a scalar value.
 */
public class IncludeFieldsDecorator extends JsonTransformerDecorator {

    private static final JsonDocument NULL_DOCUMENT = new JsonLoader().load("null");

    private final Set<String> properties;
    private final FieldPathTree pathTree;

    /**
     * Creates a decorator retaining only the given property paths.
     *
     * @param wrapped    delegate transformer
     * @param properties dot-separated property paths to keep
     * @throws NullPointerException     if {@code wrapped} or {@code properties} is {@code null}
     * @throws IllegalArgumentException if any property path is {@code null} or blank
     */
    public IncludeFieldsDecorator(JsonTransformer wrapped, Collection<String> properties) {
        super(wrapped);
        Objects.requireNonNull(properties, "properties");
        this.pathTree = FieldPathTree.fromPaths(properties);
        this.properties = Collections.unmodifiableSet(new LinkedHashSet<>(properties));
    }

    /**
     * @return unmodifiable set of included property paths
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
        if (!copy.getRoot().isContainerNode()) {
            // A scalar root has no fields, so none of the requested ones can be kept.
            return output.withDocument(NULL_DOCUMENT);
        }
        filterNode(copy.getRoot(), pathTree);
        return output.withDocument(copy);
    }

    // Keeps the shape of the data: containers emptied by filtering stay in place,
    // and array elements keep their positions (scalars, which have no fields, become null).
    private void filterNode(JsonNode node, FieldPathTree tree) {
        if (node.isObject()) {
            filterObject((ObjectNode) node, tree);
        } else if (node.isArray()) {
            filterArray((ArrayNode) node, tree);
        }
    }

    private void filterObject(ObjectNode objectNode, FieldPathTree tree) {
        var iterator = objectNode.fields();
        while (iterator.hasNext()) {
            Map.Entry<String, JsonNode> entry = iterator.next();
            FieldPathTree childTree = tree.child(entry.getKey());
            if (childTree == null) {
                iterator.remove();
            } else if (!childTree.isTerminal()) {
                JsonNode value = entry.getValue();
                if (value.isContainerNode()) {
                    filterNode(value, childTree);
                } else {
                    iterator.remove();
                }
            }
        }
    }

    private void filterArray(ArrayNode arrayNode, FieldPathTree tree) {
        for (int i = 0; i < arrayNode.size(); i++) {
            JsonNode element = arrayNode.get(i);
            if (element.isContainerNode()) {
                filterNode(element, tree);
            } else {
                arrayNode.set(i, NullNode.getInstance());
            }
        }
    }
}
