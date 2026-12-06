package pl.put.poznan.tools.rest;

import org.junit.jupiter.api.Test;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import static org.junit.jupiter.api.Assertions.*;

class DiffRequestTest {

    private final JsonLoader loader = new JsonLoader();

    @Test
    void extractsBothTextsIncludingEmptyStrings() {
        JsonDocument doc = loader.load("{\"text1\":\"hello\",\"text2\":\"world\"}");
        DiffRequest request = DiffRequest.from(doc);

        assertEquals("hello", request.getText1());
        assertEquals("world", request.getText2());

        JsonDocument emptyDoc = loader.load("{\"text1\":\"\",\"text2\":\"\"}");
        DiffRequest emptyRequest = DiffRequest.from(emptyDoc);

        assertEquals("", emptyRequest.getText1());
        assertEquals("", emptyRequest.getText2());
    }

    @Test
    void rejectsNonObjectRoot() {
        JsonDocument arrayDoc = loader.load("[\"a\", \"b\"]");
        assertThrows(IllegalArgumentException.class, () -> DiffRequest.from(arrayDoc));
    }

    @Test
    void rejectsMissingNullOrNonStringFields() {
        assertThrows(IllegalArgumentException.class,
                () -> DiffRequest.from(loader.load("{\"text1\":\"a\"}")));
        assertThrows(IllegalArgumentException.class,
                () -> DiffRequest.from(loader.load("{\"text2\":\"b\"}")));
        assertThrows(IllegalArgumentException.class,
                () -> DiffRequest.from(loader.load("{\"text1\":null,\"text2\":\"b\"}")));
        assertThrows(IllegalArgumentException.class,
                () -> DiffRequest.from(loader.load("{\"text1\":123,\"text2\":\"b\"}")));
        assertThrows(IllegalArgumentException.class,
                () -> DiffRequest.from(loader.load("{\"text1\":\"a\",\"text2\":{}}")));
    }
}