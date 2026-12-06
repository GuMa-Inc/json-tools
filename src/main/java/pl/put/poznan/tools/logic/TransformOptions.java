package pl.put.poznan.tools.logic;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Configuration options passed to {@link JsonTransformerFactory}.
 */
public class TransformOptions {
    private final OutputFormat format;
    private final FilterMode filterMode;
    private final Set<String> properties;

    /** Creates options with no explicit format override or property filtering. */
    public TransformOptions() {
        this(null, FilterMode.NONE, Collections.emptySet());
    }

    /**
     * @param format desired output format, or {@code null} for default behavior
     */
    public TransformOptions(OutputFormat format) {
        this(format, FilterMode.NONE, Collections.emptySet());
    }

    /**
     * @param format     desired output format, or {@code null} for default behavior
     * @param filterMode property filtering mode
     * @param properties property names to include or exclude
     */
    public TransformOptions(OutputFormat format, FilterMode filterMode, Collection<String> properties) {
        this.format = format;
        this.filterMode = Objects.requireNonNull(filterMode, "filterMode");
        Objects.requireNonNull(properties, "properties");
        this.properties = Collections.unmodifiableSet(new LinkedHashSet<>(properties));
    }

    /** @return default options without format decorators or filtering */
    public static TransformOptions defaults() {
        return new TransformOptions(null);
    }

    /** @return options configured for compact single-line output */
    public static TransformOptions minify() {
        return new TransformOptions(OutputFormat.COMPACT);
    }

    /** @return options configured for indented multi-line output */
    public static TransformOptions pretty() {
        return new TransformOptions(OutputFormat.PRETTY);
    }

    /**
     * @param properties property names to retain
     * @return options configured to include only the specified properties
     */
    public static TransformOptions include(Collection<String> properties) {
        return new TransformOptions(null, FilterMode.INCLUDE, properties);
    }

    /**
     * @param properties property names to remove
     * @return options configured to exclude the specified properties
     */
    public static TransformOptions exclude(Collection<String> properties) {
        return new TransformOptions(null, FilterMode.EXCLUDE, properties);
    }


    /** @return requested {@link OutputFormat}, or {@code null} if unspecified */
    public OutputFormat getFormat() {
        return format;
    }

    /** @return configured {@link FilterMode} */
    public FilterMode getFilterMode() {
        return filterMode;
    }

    /** @return unmodifiable set of property names used for filtering */
    public Set<String> getProperties() {
        return properties;
    }
}