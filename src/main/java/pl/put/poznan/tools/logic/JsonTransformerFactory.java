package pl.put.poznan.tools.logic;

public class JsonTransformerFactory {

    public JsonTransformer create(TransformOptions options) {
        TransformOptions effectiveOptions = (options != null) ? options : TransformOptions.defaults();

        JsonTransformer transformer = new BaseJsonTransformer();

        if (effectiveOptions.getFilterMode() == FilterMode.INCLUDE) {
            transformer = new IncludeFieldsDecorator(transformer, effectiveOptions.getProperties());
        } else if (effectiveOptions.getFilterMode() == FilterMode.EXCLUDE) {
            transformer = new ExcludeFieldsDecorator(transformer, effectiveOptions.getProperties());
        }

        if (effectiveOptions.getFormat() == OutputFormat.COMPACT) {
            transformer = new MinifyingDecorator(transformer);
        }

        return transformer;
    }
}