package pl.put.poznan.tools.logic;

import pl.put.poznan.tools.logic.model.JsonDocument;

public interface JsonTransformer {
    String transform(JsonDocument document);
}