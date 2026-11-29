package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FormattingDecoratorTest {

    private final JsonLoader loader = new JsonLoader();
    private final JsonTransformer formatter = new FormattingDecorator(new BaseJsonTransformer());

    @Test
    void formatsMinifiedJsonWithIndentation() {
        JsonDocument doc = loader.load("{\"a\":1,\"b\":[true,null,3.14]}");
        String expected = String.join("\n",
                "{",
                "  \"a\": 1,",
                "  \"b\": [",
                "    true,",
                "    null,",
                "    3.14",
                "  ]",
                "}"
        );

        assertEquals(expected, formatter.transform(doc));
    }

    @Test
    void preservesSpacesInsideStrings() {
        JsonDocument doc = loader.load("{\"name\":\"Jan   Kowalski\",\"city\":\"Poznań\"}");
        String expected = String.join("\n",
                "{",
                "  \"name\": \"Jan   Kowalski\",",
                "  \"city\": \"Poznań\"",
                "}"
        );

        assertEquals(expected, formatter.transform(doc));
    }

    @Test
    void keepsDecimalPrecision() {
        JsonDocument doc = loader.load("{\"v\":0.1000000000000000055511151231257827}");
        String expected = String.join("\n",
                "{",
                "  \"v\": 0.1000000000000000055511151231257827",
                "}"
        );

        assertEquals(expected, formatter.transform(doc));
    }

    @Test
    void worksWhenChainedAfterMinifyingDecorator() {
        JsonTransformer pipeline = new FormattingDecorator(new MinifyingDecorator(new BaseJsonTransformer()));
        JsonDocument doc = loader.load("{\n   \"x\" : [ 1 , 2 ]\n}");
        String expected = String.join("\n",
                "{",
                "  \"x\": [",
                "    1,",
                "    2",
                "  ]",
                "}"
        );

        assertEquals(expected, pipeline.transform(doc));
    }

    @Test
    void rejectsNullDocument() {
        assertThrows(NullPointerException.class, () -> formatter.transform(null));
    }

    @Test
    void rejectsNullWrappedTransformer() {
        assertThrows(NullPointerException.class, () -> new FormattingDecorator(null));
    }
}