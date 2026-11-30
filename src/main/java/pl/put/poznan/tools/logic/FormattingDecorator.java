package pl.put.poznan.tools.logic;

import pl.put.poznan.tools.logic.model.JsonDocument;

public class FormattingDecorator extends JsonTransformerDecorator {

    public FormattingDecorator(JsonTransformer wrapped) {
        super(wrapped);
    }

    @Override
    public JsonOutput transform(JsonDocument document) {
        JsonOutput output = super.transform(document);
        return output.withFormat(OutputFormat.PRETTY);
    }
}