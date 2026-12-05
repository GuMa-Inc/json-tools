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

public class ExcludeFieldsDecorator extends JsonTransformerDecorator {

    private final Set<String> properties;
    private final FieldPathTree pathTree;

    public ExcludeFieldsDecorator(JsonTransformer wrapped, Collection<String> properties) {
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
        excludeFromNode(copy.getRoot(), pathTree);
        return output.withDocument(copy);
    }

    private void excludeFromNode(JsonNode node, FieldPathTree tree) {
        if (node.isObject()) {
            excludeFromObject((ObjectNode) node, tree);
        } else if (node.isArray()) {
            excludeFromArray((ArrayNode) node, tree);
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
                JsonNode value = entry.getValue();
                int sizeBefore = value.size();
                excludeFromNode(value, childTree);
                if (sizeBefore > 0 && value.isEmpty() && (value.isObject() || value.isArray())) {
                    iterator.remove();
                }
            }
        }
    }

    private void excludeFromArray(ArrayNode arrayNode, FieldPathTree tree) {
        for (int i = arrayNode.size() - 1; i >= 0; i--) {
            JsonNode element = arrayNode.get(i);
            int sizeBefore = element.size();
            excludeFromNode(element, tree);
            if (sizeBefore > 0 && element.isEmpty() && (element.isObject() || element.isArray())) {
                arrayNode.remove(i);
            }
        }
    }
}