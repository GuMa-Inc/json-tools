package pl.put.poznan.tools.logic;

/**
 * Property filtering mode applied during JSON transformation.
 */
public enum FilterMode {
    /** No property filtering is applied. */
    NONE,
    /** Retains only the specified property paths. */
    INCLUDE,
    /** Removes the specified property paths. */
    EXCLUDE
}