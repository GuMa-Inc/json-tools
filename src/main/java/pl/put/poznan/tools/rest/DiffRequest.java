package pl.put.poznan.tools.rest;

import com.fasterxml.jackson.databind.JsonNode;
import pl.put.poznan.tools.logic.model.JsonDocument;

/**
 * Request payload model for {@code POST /api/diff} holding two text values to compare.
 */
final class DiffRequest {

    private final String text1;
    private final String text2;

    private DiffRequest(String text1, String text2) {
        this.text1 = text1;
        this.text2 = text2;
    }

    /**
     * Extracts and validates required string fields {@code text1} and {@code text2} from a JSON object.
     *
     * @param requestDoc parsed request JSON document
     * @return validated {@code DiffRequest} instance
     * @throws IllegalArgumentException if the root is not an object or either field is missing or not a string
     */
    static DiffRequest from(JsonDocument requestDoc) {
        JsonNode root = requestDoc.getRoot();
        if (!root.isObject()) {
            throw new IllegalArgumentException("Request body must be a JSON object with 'text1' and 'text2'");
        }

        String text1 = readRequiredString(root, "text1");
        String text2 = readRequiredString(root, "text2");
        return new DiffRequest(text1, text2);
    }

    private static String readRequiredString(JsonNode root, String fieldName) {
        JsonNode node = root.get(fieldName);
        if (node == null || !node.isTextual()) {
            throw new IllegalArgumentException("Field '" + fieldName + "' must be a string");
        }
        return node.asText();
    }

    String getText1() {
        return text1;
    }

    String getText2() {
        return text2;
    }
}