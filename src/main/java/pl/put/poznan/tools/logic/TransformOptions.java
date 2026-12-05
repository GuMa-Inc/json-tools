package pl.put.poznan.tools.logic;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class TransformOptions {
    private final OutputFormat format;
    private final FilterMode filterMode;
    private final Set<String> properties;

    public TransformOptions() {
        this(null, FilterMode.NONE, Collections.emptySet());
    }

    public TransformOptions(OutputFormat format) {
        this(format, FilterMode.NONE, Collections.emptySet());
    }

    public TransformOptions(OutputFormat format, FilterMode filterMode, Collection<String> properties) {
        this.format = format;
        this.filterMode = Objects.requireNonNull(filterMode, "filterMode");
        Objects.requireNonNull(properties, "properties");
        this.properties = Collections.unmodifiableSet(new LinkedHashSet<>(properties));
    }

    public static TransformOptions defaults() {
        return new TransformOptions(null);
    }

    public static TransformOptions minify() {
        return new TransformOptions(OutputFormat.COMPACT);
    }

    public static TransformOptions pretty() {
        return new TransformOptions(OutputFormat.PRETTY);
    }

    public static TransformOptions include(Collection<String> properties) {
        return new TransformOptions(null, FilterMode.INCLUDE, properties);
    }

    public static TransformOptions exclude(Collection<String> properties) {
        return new TransformOptions(null, FilterMode.EXCLUDE, properties);
    }

    public OutputFormat getFormat() {
        return format;
    }

    public FilterMode getFilterMode() {
        return filterMode;
    }

    public Set<String> getProperties() {
        return properties;
    }
}