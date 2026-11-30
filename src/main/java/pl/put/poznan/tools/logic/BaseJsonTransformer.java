package pl.put.poznan.tools.logic;

import java.util.Objects;

import pl.put.poznan.tools.logic.model.JsonDocument;

public class BaseJsonTransformer implements JsonTransformer {

    @Override
    public JsonOutput transform(JsonDocument document) {
        Objects.requireNonNull(document, "document");
        return new JsonOutput(document, OutputFormat.COMPACT);
    }
}