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
        AtomicReference<JsonDocument> received = new AtomicReference<>();
        JsonTransformer wrapped = document -> {
            received.set(document);
            return null;
        };

        JsonTransformerDecorator decorator = new JsonTransformerDecorator(wrapped) {};
        JsonDocument doc = loader.load("{\"key\": \"value\"}");

        JsonOutput result = decorator.transform(doc);

        assertSame(doc, received.get());
        assertNull(result);
    }
}