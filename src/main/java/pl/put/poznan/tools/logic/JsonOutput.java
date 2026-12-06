package pl.put.poznan.tools.logic;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.json.JsonMapper;

import pl.put.poznan.tools.logic.model.JsonDocument;

/**
 * Immutable holder pairing a {@link JsonDocument} with an {@link OutputFormat}.
 * <p>
 * Defers string serialization until {@link #render()} is called, avoiding
 * repeated parsing and serialization across decorator stages.
 */

public class JsonOutput {
    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .build();
    private static final ObjectWriter COMPACT_WRITER = MAPPER.writer();
    private static final ObjectWriter PRETTY_WRITER = MAPPER.writer(new StandardPrettyPrinter());

    private final JsonDocument document;
    private final OutputFormat format;

    /**
     * Creates an output wrapper defaulting to {@link OutputFormat#COMPACT}.
     *
     * @param document JSON document to serialize
     */
    public JsonOutput(JsonDocument document) {
        this(document, OutputFormat.COMPACT);
    }

    /**
     * Creates an output wrapper with the specified serialization format.
     *
     * @param document JSON document to serialize
     * @param format   target output format
     */
    public JsonOutput(JsonDocument document, OutputFormat format) {
        this.document = Objects.requireNonNull(document, "document");
        this.format = Objects.requireNonNull(format, "format");
    }

    /** @return wrapped {@link JsonDocument} */
    public JsonDocument getDocument() {
        return document;
    }

    /** @return target {@link OutputFormat} */
    public OutputFormat getFormat() {
        return format;
    }

    /**
     * @param newDocument replacement JSON document
     * @return new {@code JsonOutput} with the updated document and existing format
     */
    public JsonOutput withDocument(JsonDocument newDocument) {
        return new JsonOutput(newDocument, format);
    }

    /**
     * @param newFormat replacement output format
     * @return new {@code JsonOutput} with the existing document and updated format
     */
    public JsonOutput withFormat(OutputFormat newFormat) {
        return new JsonOutput(document, newFormat);
    }

    /**
     * Serializes the stored document according to {@link #getFormat()}.
     *
     * @return serialized JSON string
     * @throws UncheckedIOException if serialization fails
     */
    public String render() {
        ObjectWriter writer = (format == OutputFormat.PRETTY) ? PRETTY_WRITER : COMPACT_WRITER;
        try {
            return writer.writeValueAsString(document.getRoot());
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException("Failed to serialize JSON document", e);
        }
    }

    private static class StandardPrettyPrinter extends DefaultPrettyPrinter {
        StandardPrettyPrinter() {
            DefaultIndenter indenter = new DefaultIndenter("  ", "\n");
            indentObjectsWith(indenter);
            indentArraysWith(indenter);
        }

        StandardPrettyPrinter(StandardPrettyPrinter base) {
            super(base);
        }

        @Override
        public DefaultPrettyPrinter createInstance() {
            return new StandardPrettyPrinter(this);
        }

        @Override
        public void writeObjectFieldValueSeparator(JsonGenerator g) throws IOException {
            g.writeRaw(": ");
        }
    }
}