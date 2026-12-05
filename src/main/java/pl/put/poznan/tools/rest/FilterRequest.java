package pl.put.poznan.tools.rest;

import com.fasterxml.jackson.databind.JsonNode;
import pl.put.poznan.tools.logic.model.JsonDocument;

import java.util.LinkedHashSet;
import java.util.Set;

final class FilterRequest {

    private final JsonDocument data;
    private final Set<String> properties;

    private FilterRequest(JsonDocument data, Set<String> properties) {
        this.data = data;
        this.properties = properties;
    }

    static FilterRequest from(JsonDocument requestDoc) {
        JsonNode root = requestDoc.getRoot();
        if (!root.isObject()) {
            throw new IllegalArgumentException("Request body must be a JSON object with 'data' and 'properties'");
        }

        JsonDocument dataDoc = requestDoc.getField("data")
                .filter(doc -> !doc.getRoot().isNull())
                .orElseThrow(() -> new IllegalArgumentException("Missing required field: 'data'"));

        JsonNode propertiesNode = root.get("properties");
        if (propertiesNode == null || !propertiesNode.isArray()) {
            throw new IllegalArgumentException("Field 'properties' must be a JSON array of strings");
        }

        Set<String> properties = new LinkedHashSet<>();
        for (JsonNode element : propertiesNode) {
            if (!element.isTextual()) {
                throw new IllegalArgumentException("All elements in 'properties' must be strings");
            }
            properties.add(element.asText());
        }

        return new FilterRequest(dataDoc, properties);
    }

    JsonDocument getData() {
        return data;
    }

    Set<String> getProperties() {
        return properties;
    }
}