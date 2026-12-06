package pl.put.poznan.tools.logic;

import java.util.Objects;

import pl.put.poznan.tools.logic.model.JsonDocument;

/**
 * Base abstract decorator forwarding calls to a wrapped {@link JsonTransformer}.
 */
public abstract class JsonTransformerDecorator implements JsonTransformer {
    /** Next transformer in the decorator chain. */
    protected final JsonTransformer wrapped;

    /**
     * @param wrapped delegate transformer
     */
    protected JsonTransformerDecorator(JsonTransformer wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "wrapped");
    }

    @Override
    public JsonOutput transform(JsonDocument document) {
        return wrapped.transform(document);
    }
}