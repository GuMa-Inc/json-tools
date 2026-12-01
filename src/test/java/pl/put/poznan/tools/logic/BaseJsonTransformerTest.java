package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BaseJsonTransformerTest {

    private final JsonLoader loader = new JsonLoader();
    private final JsonTransformer transformer = new BaseJsonTransformer();

    @Test
    void wrapsDocumentInCompactJsonOutput() {
        JsonDocument doc = loader.load("{\n  \"a\" : 1\n}");
        JsonOutput output = transformer.transform(doc);

        assertSame(doc, output.getDocument());
        assertEquals(OutputFormat.COMPACT, output.getFormat());
        assertEquals("{\"a\":1}", output.render());
    }

    @Test
    void rejectsNullDocument() {
        assertThrows(NullPointerException.class, () -> transformer.transform(null));
    }
}