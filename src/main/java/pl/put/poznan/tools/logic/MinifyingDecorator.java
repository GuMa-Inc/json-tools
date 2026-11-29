package pl.put.poznan.tools.logic;

import java.io.UncheckedIOException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

import pl.put.poznan.tools.logic.model.JsonDocument;

public class MinifyingDecorator extends JsonTransformerDecorator {
    private final ObjectMapper mapper = JsonMapper.builder()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .build();

    public MinifyingDecorator(JsonTransformer wrapped) {
        super(wrapped);
    }

    @Override
    public String transform(JsonDocument document) {
        String rawJson = super.transform(document);
        try {
            JsonNode tree = mapper.readTree(rawJson);
            return mapper.writeValueAsString(tree);
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException("Failed to minify JSON document", e);
        }
    }
}