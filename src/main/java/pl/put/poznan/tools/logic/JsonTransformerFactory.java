package pl.put.poznan.tools.logic;

/**
 * Factory assembling a {@link JsonTransformer} decorator chain from {@link TransformOptions}.
 */
public class JsonTransformerFactory {

    /**
     * Builds a transformer chain matching the given options.
     *
     * @param options transformation configuration; {@code null} defaults to {@link TransformOptions#defaults()}
     * @return configured {@link JsonTransformer}
     */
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