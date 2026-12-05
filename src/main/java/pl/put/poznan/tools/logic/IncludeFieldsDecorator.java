package pl.put.poznan.tools.logic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import pl.put.poznan.tools.logic.model.JsonDocument;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class IncludeFieldsDecorator extends JsonTransformerDecorator {

    private final Set<String> properties;
    private final FieldPathTree pathTree;

    public IncludeFieldsDecorator(JsonTransformer wrapped, Collection<String> properties) {
        super(wrapped);
        Objects.requireNonNull(properties, "properties");
        this.pathTree = FieldPathTree.fromPaths(properties);
        this.properties = Collections.unmodifiableSet(new LinkedHashSet<>(properties));
    }

    public Set<String> getProperties() {
        return properties;
    }

    @Override
    public JsonOutput transform(JsonDocument document) {
        JsonOutput output = super.transform(document);
        JsonDocument copy = output.getDocument().copy();
        filterNode(copy.getRoot(), pathTree);
        return output.withDocument(copy);
    }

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
                if (value.isObject()) {
                    filterObject((ObjectNode) value, childTree);
                    if (value.isEmpty()) {
                        iterator.remove();
                    }
                } else if (value.isArray()) {
                    filterArray((ArrayNode) value, childTree);
                    if (value.isEmpty()) {
                        iterator.remove();
                    }
                } else {
                    iterator.remove();
                }
            }
        }
    }

    private void filterArray(ArrayNode arrayNode, FieldPathTree tree) {
        for (int i = arrayNode.size() - 1; i >= 0; i--) {
            JsonNode element = arrayNode.get(i);
            if (element.isObject()) {
                filterObject((ObjectNode) element, tree);
                if (element.isEmpty()) {
                    arrayNode.remove(i);
                }
            } else if (element.isArray()) {
                filterArray((ArrayNode) element, tree);
                if (element.isEmpty()) {
                    arrayNode.remove(i);
                }
            } else {
                arrayNode.remove(i);
            }
        }
    }
}