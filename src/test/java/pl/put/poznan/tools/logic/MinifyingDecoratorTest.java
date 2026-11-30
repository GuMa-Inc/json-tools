package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MinifyingDecoratorTest {

    private final JsonLoader loader = new JsonLoader();
    private final JsonTransformer minifier = new MinifyingDecorator(new BaseJsonTransformer());

    @Test
    void setsCompactFormatAndRendersMinifiedJson() {
        JsonDocument doc = loader.load("{\n  \"a\" : 1 ,\n  \"b\" : [ true , null , 3.14 ]\n}");
        JsonOutput output = minifier.transform(doc);

        assertSame(doc, output.getDocument());
        assertEquals(OutputFormat.COMPACT, output.getFormat());
        assertEquals("{\"a\":1,\"b\":[true,null,3.14]}", output.render());
    }

    @Test
    void overridesPrettyFormatFromWrappedTransformer() {
        JsonTransformer prettyStub = doc -> new JsonOutput(doc, OutputFormat.PRETTY);
        JsonTransformer decorator = new MinifyingDecorator(prettyStub);
        JsonDocument doc = loader.load("{ \"name\" : \"Jan   Kowalski\" }");

        JsonOutput output = decorator.transform(doc);

        assertEquals(OutputFormat.COMPACT, output.getFormat());
        assertEquals("{\"name\":\"Jan   Kowalski\"}", output.render());
    }

    @Test
    void rejectsNullDocument() {
        assertThrows(NullPointerException.class, () -> minifier.transform(null));
    }

    @Test
    void rejectsNullWrappedTransformer() {
        assertThrows(NullPointerException.class, () -> new MinifyingDecorator(null));
    }
}