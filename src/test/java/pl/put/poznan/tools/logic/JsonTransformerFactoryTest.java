package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonTransformerFactoryTest {

    private final JsonTransformerFactory factory = new JsonTransformerFactory();

    @Test
    void createsBaseTransformerForDefaultOptions() {
        JsonTransformer transformer = factory.create(TransformOptions.defaults());
        assertTrue(transformer instanceof BaseJsonTransformer);
    }

    @Test
    void wrapsWithMinifyingDecoratorForCompactOption() {
        JsonTransformer transformer = factory.create(TransformOptions.minify());
        assertTrue(transformer instanceof MinifyingDecorator);
    }

    @Test
    void wrapsWithFormattingDecoratorForPrettyOption() {
        JsonTransformer transformer = factory.create(TransformOptions.pretty());
        assertTrue(transformer instanceof FormattingDecorator);
    }
}