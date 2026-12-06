package pl.put.poznan.tools.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class JsonToolsControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new JsonToolsController()).build();
    }

    @Test
    void minimizesValidJson() throws Exception {
        String input = "{\n  \"imie\": \"Jan Kowalski\",\n  \"liczby\": [ 1, 2, 3 ]\n}";

        mockMvc.perform(post("/api/minimize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(input))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string("{\"imie\":\"Jan Kowalski\",\"liczby\":[1,2,3]}"));
    }

    @Test
    void acceptsTextPlainContentType() throws Exception {
        mockMvc.perform(post("/api/minimize")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("{ \"ok\" : true }"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"ok\":true}"));
    }

    @Test
    void returns400OnInvalidJson() throws Exception {
        mockMvc.perform(post("/api/minimize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"broken\": "))
                .andExpect(status().isBadRequest())
                .andExpect(status().reason(containsString("Invalid JSON")));
    }

    @Test
    void returns400OnBlankBody() throws Exception {
        mockMvc.perform(post("/api/minimize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("   "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returns400OnEmptyBody() throws Exception {
        mockMvc.perform(post("/api/minimize")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void includeKeepsArrayElementPositions() throws Exception {
        mockMvc.perform(post("/api/filter/include")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":{\"items\":[{\"secret\":1},{\"id\":2,\"secret\":3}],\"name\":\"Jan\"},"
                                + "\"properties\":[\"items.id\"]}"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string("{\"items\":[{},{\"id\":2}]}"));
    }

    @Test
    void excludeKeepsArrayElementPositionsAndEmptyContainers() throws Exception {
        mockMvc.perform(post("/api/filter/exclude")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":{\"items\":[{\"secret\":1},{\"id\":2}],\"address\":{\"zip\":\"60-965\"}},"
                                + "\"properties\":[\"items.secret\",\"address.zip\"]}"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string("{\"items\":[{},{\"id\":2}],\"address\":{}}"));
    }

    @Test
    void filterReturns400WhenPropertiesAreMissing() throws Exception {
        mockMvc.perform(post("/api/filter/include")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":{\"a\":1}}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void filterReturns400WhenDataIsMissing() throws Exception {
        mockMvc.perform(post("/api/filter/exclude")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"properties\":[\"a\"]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void filterReturns400OnInvalidJson() throws Exception {
        mockMvc.perform(post("/api/filter/exclude")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\": "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsDifferencesForTwoTexts() throws Exception {
        String request = "{"
                + "\"text1\": \"{\\n  \\\"name\\\": \\\"Jan\\\",\\n  \\\"age\\\": 23\\n}\","
                + "\"text2\": \"{\\n  \\\"name\\\": \\\"Jan\\\",\\n  \\\"age\\\": 25\\n}\""
                + "}";

        String expected = "{"
                + "\"differences\": ["
                + "  {\"line\": 3, \"text1\": \"  \\\"age\\\": 23\", \"text2\": \"  \\\"age\\\": 25\"}"
                + "]"
                + "}";

        mockMvc.perform(post("/api/diff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expected, true));
    }

    @Test
    void returnsEmptyDifferencesForTwoEmptyTexts() throws Exception {
        mockMvc.perform(post("/api/diff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text1\": \"\", \"text2\": \"\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"differences\": []}", true));
    }

    @Test
    void returnsAllLinesAsDifferencesWhenOneTextIsEmpty() throws Exception {
        String expected = "{"
                + "\"differences\": ["
                + "  {\"line\": 1, \"text1\": null, \"text2\": \"pierwsza\"},"
                + "  {\"line\": 2, \"text1\": null, \"text2\": \"druga\"}"
                + "]"
                + "}";

        mockMvc.perform(post("/api/diff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text1\": \"\", \"text2\": \"pierwsza\\ndruga\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json(expected, true));
    }

    @Test
    void returns400WhenDiffRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/diff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text1\": \"tylko jeden\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/diff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text1\": 123, \"text2\": \"abc\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/diff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ zepsuty json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void comparesArbitraryPlainText() throws Exception {
        String expected = "{"
                + "\"differences\": ["
                + "  {\"line\": 1, \"text1\": \"Ala ma kota\", \"text2\": \"Ala ma psa\"}"
                + "]"
                + "}";

        mockMvc.perform(post("/api/diff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text1\": \"Ala ma kota\\nKoniec\", \"text2\": \"Ala ma psa\\nKoniec\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json(expected, true));
    }

    @Test
    void returnsEmptyDifferencesForIdenticalNonEmptyTexts() throws Exception {
        mockMvc.perform(post("/api/diff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text1\": \"linia 1\\nlinia 2\", \"text2\": \"linia 1\\nlinia 2\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"differences\": []}", true));
    }

    @Test
    void returnsAllLinesAsDifferencesWhenSecondTextIsEmpty() throws Exception {
        String expected = "{"
                + "\"differences\": ["
                + "  {\"line\": 1, \"text1\": \"pierwsza\", \"text2\": null},"
                + "  {\"line\": 2, \"text1\": \"druga\", \"text2\": null}"
                + "]"
                + "}";

        mockMvc.perform(post("/api/diff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text1\": \"pierwsza\\ndruga\", \"text2\": \"\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json(expected, true));
    }
}
