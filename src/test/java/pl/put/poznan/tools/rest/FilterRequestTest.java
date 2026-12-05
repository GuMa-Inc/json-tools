package pl.put.poznan.tools.rest;

import org.junit.jupiter.api.Test;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FilterRequestTest {

    private final JsonLoader loader = new JsonLoader();

    @Test
    void extractsDataAndPropertiesFromValidRequest() {
        JsonDocument doc = loader.load(
                "{\"data\":{\"name\":\"Jan\",\"age\":23},\"properties\":[\"name\",\"address.city\"]}");

        FilterRequest request = FilterRequest.from(doc);

        assertEquals(loader.load("{\"name\":\"Jan\",\"age\":23}"), request.getData());
        assertEquals(Set.of("name", "address.city"), request.getProperties());
    }

    @Test
    void allowsEmptyPropertiesArray() {
        JsonDocument doc = loader.load("{\"data\":{\"name\":\"Jan\"},\"properties\":[]}");

        FilterRequest request = FilterRequest.from(doc);

        assertTrue(request.getProperties().isEmpty());
    }

    @Test
    void rejectsNonObjectRoot() {
        JsonDocument arrayDoc = loader.load("[1, 2, 3]");
        assertThrows(IllegalArgumentException.class, () -> FilterRequest.from(arrayDoc));
    }

    @Test
    void rejectsMissingOrNullData() {
        JsonDocument missing = loader.load("{\"properties\":[\"name\"]}");
        JsonDocument nullData = loader.load("{\"data\":null,\"properties\":[\"name\"]}");

        assertThrows(IllegalArgumentException.class, () -> FilterRequest.from(missing));
        assertThrows(IllegalArgumentException.class, () -> FilterRequest.from(nullData));
    }

    @Test
    void rejectsMissingNonArrayOrNonStringProperties() {
        JsonDocument missing = loader.load("{\"data\":{\"name\":\"Jan\"}}");
        JsonDocument notArray = loader.load("{\"data\":{\"name\":\"Jan\"},\"properties\":\"name\"}");
        JsonDocument nonString = loader.load("{\"data\":{\"name\":\"Jan\"},\"properties\":[\"name\", 42]}");

        assertThrows(IllegalArgumentException.class, () -> FilterRequest.from(missing));
        assertThrows(IllegalArgumentException.class, () -> FilterRequest.from(notArray));
        assertThrows(IllegalArgumentException.class, () -> FilterRequest.from(nonString));
    }
}