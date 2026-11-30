package pl.put.poznan.tools.logic;

public class JsonTransformerFactory {

    public JsonTransformer create(TransformOptions options) {
        TransformOptions effectiveOptions = (options != null) ? options : TransformOptions.defaults();

        JsonTransformer transformer = new BaseJsonTransformer();

        if (effectiveOptions.getFormat() == OutputFormat.COMPACT) {
            transformer = new MinifyingDecorator(transformer);
        } else if (effectiveOptions.getFormat() == OutputFormat.PRETTY) {
            transformer = new FormattingDecorator(transformer);
        }

        return transformer;
    }
}