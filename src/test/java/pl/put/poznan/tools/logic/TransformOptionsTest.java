package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TransformOptionsTest {

    @Test
    void defaultConstructorAndDefaultsFactoryLeaveFormatNull() {
        assertNull(new TransformOptions().getFormat());
        assertNull(TransformOptions.defaults().getFormat());
    }

    @Test
    void constructorStoresGivenFormat() {
        assertEquals(OutputFormat.COMPACT, new TransformOptions(OutputFormat.COMPACT).getFormat());
        assertEquals(OutputFormat.PRETTY, new TransformOptions(OutputFormat.PRETTY).getFormat());
    }

    @Test
    void staticFactoriesReturnExpectedFormats() {
        assertEquals(OutputFormat.COMPACT, TransformOptions.minify().getFormat());
        assertEquals(OutputFormat.PRETTY, TransformOptions.pretty().getFormat());
    }
}