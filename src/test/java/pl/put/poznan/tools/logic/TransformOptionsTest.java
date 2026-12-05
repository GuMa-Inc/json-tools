package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TransformOptionsTest {

    @Test
    void defaultConstructorAndDefaultsFactoryLeaveFormatNullAndNoFilter() {
        TransformOptions fromCtor = new TransformOptions();
        TransformOptions fromFactory = TransformOptions.defaults();

        assertNull(fromCtor.getFormat());
        assertEquals(FilterMode.NONE, fromCtor.getFilterMode());
        assertTrue(fromCtor.getProperties().isEmpty());

        assertNull(fromFactory.getFormat());
        assertEquals(FilterMode.NONE, fromFactory.getFilterMode());
        assertTrue(fromFactory.getProperties().isEmpty());
    }

    @Test
    void constructorStoresGivenFormat() {
        assertEquals(OutputFormat.COMPACT, new TransformOptions(OutputFormat.COMPACT).getFormat());
        assertEquals(OutputFormat.PRETTY, new TransformOptions(OutputFormat.PRETTY).getFormat());
    }

    @Test
    void staticFactoriesReturnExpectedFormatsAndFilters() {
        assertEquals(OutputFormat.COMPACT, TransformOptions.minify().getFormat());
        assertEquals(OutputFormat.PRETTY, TransformOptions.pretty().getFormat());

        TransformOptions include = TransformOptions.include(Arrays.asList("name", "address.city"));
        assertNull(include.getFormat());
        assertEquals(FilterMode.INCLUDE, include.getFilterMode());
        assertEquals(Set.of("name", "address.city"), include.getProperties());

        TransformOptions exclude = TransformOptions.exclude(Collections.singletonList("age"));
        assertNull(exclude.getFormat());
        assertEquals(FilterMode.EXCLUDE, exclude.getFilterMode());
        assertEquals(Set.of("age"), exclude.getProperties());
    }

    @Test
    void rejectsNullFilterModeOrPropertiesAndReturnsUnmodifiableSet() {
        assertThrows(NullPointerException.class,
                () -> new TransformOptions(OutputFormat.COMPACT, null, Collections.emptySet()));
        assertThrows(NullPointerException.class,
                () -> new TransformOptions(OutputFormat.COMPACT, FilterMode.INCLUDE, null));

        TransformOptions options = TransformOptions.include(Collections.singletonList("name"));
        assertThrows(UnsupportedOperationException.class, () -> options.getProperties().add("age"));
    }
}