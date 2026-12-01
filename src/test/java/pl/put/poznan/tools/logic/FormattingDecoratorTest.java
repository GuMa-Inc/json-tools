package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FormattingDecoratorTest {

    private final JsonLoader loader = new JsonLoader();
    private final JsonTransformer formatter = new FormattingDecorator(new BaseJsonTransformer());

    @Test
    void setsPrettyFormatAndRendersIndentedJson() {
        JsonDocument doc = loader.load("{\"a\":1,\"b\":[true,null,3.14]}");
        JsonOutput output = formatter.transform(doc);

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

        assertSame(doc, output.getDocument());
        assertEquals(OutputFormat.PRETTY, output.getFormat());
        assertEquals(expected, output.render());
    }

    @Test
    void overridesCompactFormatFromMinifyingDecorator() {
        JsonTransformer pipeline = new FormattingDecorator(new MinifyingDecorator(new BaseJsonTransformer()));
        JsonDocument doc = loader.load("{\"name\":\"Jan   Kowalski\"}");

        JsonOutput output = pipeline.transform(doc);

        assertEquals(OutputFormat.PRETTY, output.getFormat());
        assertEquals("{\n  \"name\": \"Jan   Kowalski\"\n}", output.render());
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