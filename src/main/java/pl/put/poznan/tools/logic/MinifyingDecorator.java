package pl.put.poznan.tools.logic;

import pl.put.poznan.tools.logic.model.JsonDocument;

/**
 * Decorator configuring the output to render as compact single-line JSON.
 */
public class MinifyingDecorator extends JsonTransformerDecorator {

    /**
     * @param wrapped delegate transformer
     */
    public MinifyingDecorator(JsonTransformer wrapped) {
        super(wrapped);
    }

    @Override
    public JsonOutput transform(JsonDocument document) {
        JsonOutput output = super.transform(document);
        return output.withFormat(OutputFormat.COMPACT);
    }
}