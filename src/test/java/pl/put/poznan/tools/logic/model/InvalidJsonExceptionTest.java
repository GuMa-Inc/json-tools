package pl.put.poznan.tools.logic.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class InvalidJsonExceptionTest {

    @Test
    void storesMessageLocationAndCause() {
        RuntimeException cause = new RuntimeException("root cause");
        InvalidJsonException ex = new InvalidJsonException("parse error", 3, 12, cause);

        assertEquals("parse error", ex.getMessage());
        assertEquals(3, ex.getLine());
        assertEquals(12, ex.getColumn());
        assertSame(cause, ex.getCause());
    }

    @Test
    void defaultsUnknownLocationToMinusOne() {
        RuntimeException cause = new RuntimeException("root cause");
        InvalidJsonException ex = new InvalidJsonException("no location", cause);

        assertEquals("no location", ex.getMessage());
        assertEquals(-1, ex.getLine());
        assertEquals(-1, ex.getColumn());
        assertSame(cause, ex.getCause());
    }
}