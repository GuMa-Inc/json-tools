package pl.put.poznan.tools.logic;

import java.util.Objects;

import pl.put.poznan.tools.logic.model.JsonDocument;

/**
 * Base {@link JsonTransformer} wrapping a {@link JsonDocument} in a compact {@link JsonOutput}.
 */
public class BaseJsonTransformer implements JsonTransformer {

    @Override
    public JsonOutput transform(JsonDocument document) {
        Objects.requireNonNull(document, "document");
        return new JsonOutput(document, OutputFormat.COMPACT);
    }
}