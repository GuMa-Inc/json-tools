package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonOutputTest {

    private final JsonLoader loader = new JsonLoader();

    @Test
    void rendersCompactJsonByDefault() {
        JsonDocument doc = loader.load("{\n  \"a\" : 1 ,\n  \"b\" : [ true , null , 3.14 ]\n}");
        JsonOutput output = new JsonOutput(doc);

        assertEquals(OutputFormat.COMPACT, output.getFormat());
        assertEquals("{\"a\":1,\"b\":[true,null,3.14]}", output.render());
    }

    @Test
    void rendersPrettyJsonWithTwoSpaceIndentation() {
        JsonDocument doc = loader.load("{\"a\":1,\"b\":[true,null,3.14]}");
        JsonOutput output = new JsonOutput(doc, OutputFormat.PRETTY);
        String expected = String.join("\n",
                "{",
                "  \"a\": 1,",
                "  \"b\": [",
                "    true,",
                "    null,",
                "    3.14",
                "  ]",
                "}"
        );

        assertEquals(expected, output.render());
    }

    @Test
    void preservesSpacesAndDecimalPrecision() {
        JsonDocument doc = loader.load("{ \"name\" : \"Jan   Kowalski\" , \"v\" : 0.1000000000000000055511151231257827 }");
        JsonOutput output = new JsonOutput(doc, OutputFormat.COMPACT);

        assertEquals("{\"name\":\"Jan   Kowalski\",\"v\":0.1000000000000000055511151231257827}", output.render());
    }

    @Test
    void rejectsNullArguments() {
        JsonDocument doc = loader.load("{}");
        assertThrows(NullPointerException.class, () -> new JsonOutput(null));
        assertThrows(NullPointerException.class, () -> new JsonOutput(doc, null));
    }
}