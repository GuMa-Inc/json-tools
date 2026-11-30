package pl.put.poznan.tools.logic;

import java.util.Objects;

import pl.put.poznan.tools.logic.model.JsonDocument;

public abstract class JsonTransformerDecorator implements JsonTransformer {
    protected final JsonTransformer wrapped;

    protected JsonTransformerDecorator(JsonTransformer wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "wrapped");
    }

    @Override
    public JsonOutput transform(JsonDocument document) {
        return wrapped.transform(document);
    }
}