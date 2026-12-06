package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExcludeFieldsDecoratorTest {

    private final JsonLoader loader = new JsonLoader();
    private final JsonTransformer base = JsonOutput::new;

    @Test
    void excludesTopLevelAndNestedFields() {
        JsonDocument input = loader.load(
                "{\"name\":\"Jan\",\"age\":23,\"address\":{\"city\":\"Poznań\",\"street\":\"Piotrowo\",\"number\":2}}");
        JsonTransformer decorator = new ExcludeFieldsDecorator(base, Arrays.asList("name", "address.city"));

        JsonOutput result = decorator.transform(input);

        assertEquals(
                loader.load("{\"age\":23,\"address\":{\"street\":\"Piotrowo\",\"number\":2}}"),
                result.getDocument());
    }

    @Test
    void keepsParentObjectWhenAllItsFieldsAreExcluded() {
        JsonDocument input = loader.load("{\"name\":\"Jan\",\"address\":{\"city\":\"Poznań\"}}");
        JsonTransformer decorator = new ExcludeFieldsDecorator(base, Collections.singletonList("address.city"));

        JsonOutput result = decorator.transform(input);

        assertEquals(loader.load("{\"name\":\"Jan\",\"address\":{}}"), result.getDocument());
    }

    @Test
    void keepsArrayElementPositionsWhenElementBecomesEmpty() {
        JsonDocument input = loader.load("{\"items\":[{\"secret\":1},{\"id\":2}]}");
        JsonTransformer decorator = new ExcludeFieldsDecorator(base, Collections.singletonList("items.secret"));

        JsonOutput result = decorator.transform(input);

        assertEquals(loader.load("{\"items\":[{},{\"id\":2}]}"), result.getDocument());
    }

    @Test
    void excludesFieldsFromObjectsInRootArrayAndNestedArrays() {
        JsonDocument input = loader.load("[{\"a\":1,\"b\":2},[{\"a\":3}],5,{\"b\":4}]");
        JsonTransformer decorator = new ExcludeFieldsDecorator(base, Collections.singletonList("a"));

        JsonOutput result = decorator.transform(input);

        assertEquals(loader.load("[{\"b\":2},[{}],5,{\"b\":4}]"), result.getDocument());
    }

    @Test
    void keepsArrayThatBecomesEmptyOfFields() {
        JsonDocument input = loader.load("{\"user\":{\"tags\":[{\"secret\":\"x\"}]}}");
        JsonTransformer decorator = new ExcludeFieldsDecorator(base, Collections.singletonList("user.tags.secret"));

        JsonOutput result = decorator.transform(input);

        assertEquals(loader.load("{\"user\":{\"tags\":[{}]}}"), result.getDocument());
    }

    @Test
    void keepsPreExistingEmptyObjectWhenNothingExcludedFromIt() {
        JsonDocument input = loader.load("{\"name\":\"Jan\",\"address\":{}}");
        JsonTransformer decorator = new ExcludeFieldsDecorator(base, Collections.singletonList("address.city"));

        JsonOutput result = decorator.transform(input);

        assertEquals(loader.load("{\"name\":\"Jan\",\"address\":{}}"), result.getDocument());
    }

    @Test
    void doesNotMutateOriginalDocument() {
        JsonDocument input = loader.load("{\"name\":\"Jan\",\"age\":23}");
        JsonDocument snapshot = input.copy();
        JsonTransformer decorator = new ExcludeFieldsDecorator(base, Collections.singletonList("name"));

        decorator.transform(input);

        assertEquals(snapshot, input);
    }

    @Test
    void preservesOutputFormatFromWrappedTransformer() {
        JsonDocument input = loader.load("{\"name\":\"Jan\",\"age\":23}");
        JsonTransformer prettyWrapped = doc -> new JsonOutput(doc, OutputFormat.PRETTY);
        JsonTransformer decorator = new ExcludeFieldsDecorator(prettyWrapped, Collections.singletonList("name"));

        JsonOutput result = decorator.transform(input);

        assertEquals(OutputFormat.PRETTY, result.getFormat());
    }

    @Test
    void ignoresMissingFieldsAndEmptyPropertiesList() {
        JsonDocument input = loader.load("{\"name\":\"Jan\",\"age\":23}");
        JsonTransformer missing = new ExcludeFieldsDecorator(base, Arrays.asList("unknown", "address.city"));
        JsonTransformer empty = new ExcludeFieldsDecorator(base, Collections.emptyList());

        assertEquals(input, missing.transform(input).getDocument());
        assertEquals(input, empty.transform(input).getDocument());
    }

    @Test
    void rejectsNullOrInvalidPropertyPaths() {
        assertThrows(NullPointerException.class, () -> new ExcludeFieldsDecorator(base, null));
        assertThrows(IllegalArgumentException.class, () -> new ExcludeFieldsDecorator(base, Collections.singletonList("   ")));
        assertThrows(IllegalArgumentException.class, () -> new ExcludeFieldsDecorator(base, List.of(".city")));
    }
}