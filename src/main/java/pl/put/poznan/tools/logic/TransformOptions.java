package pl.put.poznan.tools.logic;

public class TransformOptions {
    private final OutputFormat format;

    public TransformOptions() {
        this(null);
    }

    public TransformOptions(OutputFormat format) {
        this.format = format;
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

    public OutputFormat getFormat() {
        return format;
    }
}