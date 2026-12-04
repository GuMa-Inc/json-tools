package pl.put.poznan.tools.logic.model;

import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonDocumentTest {

    private final JsonLoader loader = new JsonLoader();

    @Test
    void rejectsNullRoot() {
        assertThrows(NullPointerException.class, () -> new JsonDocument(null));
    }

    @Test
    void identifiesRootType() {
        JsonDocument objectDoc = loader.load("{\"a\": 1}");
        assertTrue(objectDoc.isObject());
        assertFalse(objectDoc.isArray());
        assertNotNull(objectDoc.getRoot());

        JsonDocument arrayDoc = loader.load("[1, 2, 3]");
        assertFalse(arrayDoc.isObject());
        assertTrue(arrayDoc.isArray());

        JsonDocument scalarDoc = loader.load("42");
        assertFalse(scalarDoc.isObject());
        assertFalse(scalarDoc.isArray());
    }

    @Test
    void copyCreatesIndependentDeepCopy() {
        JsonDocument original = loader.load("{\"a\": 1, \"nested\": {\"x\": \"old\"}}");
        JsonDocument copy = original.copy();

        assertEquals(original, copy);
        assertNotSame(original.getRoot(), copy.getRoot());

        ((ObjectNode) copy.getRoot()).put("a", 999);
        ((ObjectNode) copy.getRoot().get("nested")).put("x", "new");

        assertEquals(1, original.getRoot().get("a").asInt());
        assertEquals("old", original.getRoot().get("nested").get("x").asText());
        assertNotEquals(original, copy);
    }

    @Test
    void equalsIgnoresObjectKeyOrderAndHasConsistentHashCode() {
        JsonDocument first = loader.load("{\"a\": 1, \"b\": 2}");
        JsonDocument second = loader.load("{\"b\": 2, \"a\": 1}");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void equalsHandlesSelfDifferentValuesNullAndOtherTypes() {
        JsonDocument doc = loader.load("{\"a\": 1}");
        JsonDocument other = loader.load("{\"a\": 2}");

        assertEquals(doc, doc);
        assertNotEquals(doc, other);
        assertNotEquals(doc, null);
        assertNotEquals(doc, "{\"a\":1}");
    }

    @Test
    void toStringReturnsCompactJson() {
        JsonDocument doc = loader.load("{\n  \"a\" : 1,\n  \"b\" : [ 2, 3 ]\n}");
        assertEquals("{\"a\":1,\"b\":[2,3]}", doc.toString());
    }
}