package pl.put.poznan.tools.logic;

public class JsonTransformerFactory {

    public JsonTransformer create(TransformOptions options) {
        TransformOptions effectiveOptions = (options != null) ? options : TransformOptions.defaults();

        JsonTransformer transformer = new BaseJsonTransformer();

        if (effectiveOptions.getFormat() == OutputFormat.COMPACT) {
            transformer = new MinifyingDecorator(transformer);
        }

        return transformer;
    }
}