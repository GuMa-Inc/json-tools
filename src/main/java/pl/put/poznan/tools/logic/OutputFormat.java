package pl.put.poznan.tools.logic;

/**
 * Target serialization format for {@link JsonOutput}.
 */
public enum OutputFormat {
    /** Single-line JSON without unnecessary whitespace. */
    COMPACT,
    /** Multi-line JSON formatted with two-space indentation. */
    PRETTY
}