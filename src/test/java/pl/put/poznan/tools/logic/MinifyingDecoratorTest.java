package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MinifyingDecoratorTest {

    private final JsonLoader loader = new JsonLoader();
    private final JsonTransformer minifier = new MinifyingDecorator(new BaseJsonTransformer());

    @Test
    void removesWhitespaceAndNewlines() {
        JsonDocument doc = loader.load("{\n  \"a\" : 1 ,\n  \"b\" : [ true , null , 3.14 ]\n}");
        assertEquals("{\"a\":1,\"b\":[true,null,3.14]}", minifier.transform(doc));
    }

    @Test
    void preservesSpacesInsideStrings() {
        JsonDocument doc = loader.load("{ \"name\" : \"Jan   Kowalski\" , \"city\" : \"Poznań\" }");
        assertEquals("{\"name\":\"Jan   Kowalski\",\"city\":\"Poznań\"}", minifier.transform(doc));
    }

    @Test
    void keepsDecimalPrecision() {
        JsonDocument doc = loader.load("{\"v\": 0.1000000000000000055511151231257827}");
        assertEquals("{\"v\":0.1000000000000000055511151231257827}", minifier.transform(doc));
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