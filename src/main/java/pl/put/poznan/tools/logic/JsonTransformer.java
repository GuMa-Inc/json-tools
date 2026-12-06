package pl.put.poznan.tools.logic;

import pl.put.poznan.tools.logic.model.JsonDocument;

/**
 * Component interface in the Decorator pattern for transforming a {@link JsonDocument}.
 */
public interface JsonTransformer {
    /**
     * Transforms the document into a configured {@link JsonOutput}.
     *
     * @param document input JSON document
     * @return transformation result ready for rendering
     */
    JsonOutput transform(JsonDocument document);
}