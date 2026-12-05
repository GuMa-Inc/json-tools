package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonTransformerFactoryTest {

    private final JsonTransformerFactory factory = new JsonTransformerFactory();
    private final JsonLoader loader = new JsonLoader();

    @Test
    void createsBaseTransformerForDefaultAndNullOptions() {
        assertTrue(factory.create(TransformOptions.defaults()) instanceof BaseJsonTransformer);
        assertTrue(factory.create(null) instanceof BaseJsonTransformer);
    }

    @Test
    void wrapsWithMinifyingDecoratorForCompactOption() {
        JsonTransformer transformer = factory.create(TransformOptions.minify());
        assertTrue(transformer instanceof MinifyingDecorator);
    }

    @Test
    void wrapsWithIncludeFieldsDecoratorForIncludeOption() {
        JsonTransformer transformer = factory.create(TransformOptions.include(Arrays.asList("name", "address.city")));
        assertTrue(transformer instanceof IncludeFieldsDecorator);

        JsonDocument input = loader.load("{\"name\":\"Jan\",\"age\":23,\"address\":{\"city\":\"Poznań\",\"number\":2}}");
        assertEquals(
                loader.load("{\"name\":\"Jan\",\"address\":{\"city\":\"Poznań\"}}"),
                transformer.transform(input).getDocument());
    }

    @Test
    void wrapsWithExcludeFieldsDecoratorForExcludeOption() {
        JsonTransformer transformer = factory.create(TransformOptions.exclude(Collections.singletonList("age")));
        assertTrue(transformer instanceof ExcludeFieldsDecorator);

        JsonDocument input = loader.load("{\"name\":\"Jan\",\"age\":23}");
        assertEquals(loader.load("{\"name\":\"Jan\"}"), transformer.transform(input).getDocument());
    }

    @Test
    void combinesFilterAndCompactFormatDecorators() {
        TransformOptions options = new TransformOptions(
                OutputFormat.COMPACT,
                FilterMode.INCLUDE,
                Collections.singletonList("name"));
        JsonTransformer transformer = factory.create(options);

        assertTrue(transformer instanceof MinifyingDecorator);

        JsonOutput output = transformer.transform(loader.load("{ \"name\" : \"Jan\" , \"age\" : 23 }"));
        assertEquals(OutputFormat.COMPACT, output.getFormat());
        assertEquals("{\"name\":\"Jan\"}", output.render());
    }
}