package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class JsonTransformerDecoratorTest {

    private final JsonLoader loader = new JsonLoader();

    @Test
    void rejectsNullWrappedTransformer() {
        assertThrows(NullPointerException.class, () -> new JsonTransformerDecorator(null) {});
    }

    @Test
    void delegatesTransformToWrappedTransformer() {
        JsonDocument doc = loader.load("{\"key\": \"value\"}");
        JsonOutput expected = new JsonOutput(doc, OutputFormat.PRETTY);
        AtomicReference<JsonDocument> received = new AtomicReference<>();
        JsonTransformer wrapped = document -> {
            received.set(document);
            return expected;
        };

        JsonTransformerDecorator decorator = new JsonTransformerDecorator(wrapped) {};

        JsonOutput result = decorator.transform(doc);

        assertSame(doc, received.get());
        assertSame(expected, result);
    }
}