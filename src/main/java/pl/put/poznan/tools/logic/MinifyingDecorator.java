package pl.put.poznan.tools.logic;

import pl.put.poznan.tools.logic.model.JsonDocument;

public class MinifyingDecorator extends JsonTransformerDecorator {

    public MinifyingDecorator(JsonTransformer wrapped) {
        super(wrapped);
    }

    @Override
    public JsonOutput transform(JsonDocument document) {
        JsonOutput output = super.transform(document);
        return output.withFormat(OutputFormat.COMPACT);
    }
}