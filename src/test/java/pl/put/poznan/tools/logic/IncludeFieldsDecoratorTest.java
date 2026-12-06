package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IncludeFieldsDecoratorTest {

    private final JsonLoader loader = new JsonLoader();
    private final JsonTransformer base = JsonOutput::new;

    @Test
    void includesTopLevelAndNestedFields() {
        JsonDocument input = loader.load(
                "{\"name\":\"Jan\",\"age\":23,\"address\":{\"city\":\"Poznań\",\"street\":\"Piotrowo\"}}");
        JsonTransformer decorator = new IncludeFieldsDecorator(base, Arrays.asList("name", "address.city"));

        JsonOutput result = decorator.transform(input);

        assertEquals(loader.load("{\"name\":\"Jan\",\"address\":{\"city\":\"Poznań\"}}"), result.getDocument());
    }

    @Test
    void keepsWholeValueOfTerminalPath() {
        JsonDocument input = loader.load("{\"address\":{\"city\":\"Poznań\",\"zip\":\"60-965\"},\"age\":23}");
        JsonTransformer decorator = new IncludeFieldsDecorator(base, Collections.singletonList("address"));

        JsonOutput result = decorator.transform(input);

        assertEquals(loader.load("{\"address\":{\"city\":\"Poznań\",\"zip\":\"60-965\"}}"), result.getDocument());
    }

    @Test
    void keepsArrayElementPositionsWhenElementHasNoIncludedFields() {
        JsonDocument input = loader.load("{\"items\":[{\"secret\":1},{\"id\":2,\"secret\":3}]}");
        JsonTransformer decorator = new IncludeFieldsDecorator(base, Collections.singletonList("items.id"));

        JsonOutput result = decorator.transform(input);

        assertEquals(loader.load("{\"items\":[{},{\"id\":2}]}"), result.getDocument());
    }

    @Test
    void keepsParentObjectWhenNoneOfItsFieldsAreIncluded() {
        JsonDocument input = loader.load("{\"name\":\"Jan\",\"address\":{\"street\":\"Piotrowo\"}}");
        JsonTransformer decorator = new IncludeFieldsDecorator(base, Arrays.asList("name", "address.city"));

        JsonOutput result = decorator.transform(input);

        assertEquals(loader.load("{\"name\":\"Jan\",\"address\":{}}"), result.getDocument());
    }

    @Test
    void replacesScalarArrayElementsWithNullToKeepPositions() {
        JsonDocument input = loader.load("{\"items\":[{\"id\":1,\"x\":2},5,\"text\",[{\"id\":3,\"x\":4}]]}");
        JsonTransformer decorator = new IncludeFieldsDecorator(base, Collections.singletonList("items.id"));

        JsonOutput result = decorator.transform(input);

        assertEquals(loader.load("{\"items\":[{\"id\":1},null,null,[{\"id\":3}]]}"), result.getDocument());
    }

    @Test
    void filtersObjectsInRootArray() {
        JsonDocument input = loader.load("[{\"a\":1,\"b\":2},{\"b\":3},7]");
        JsonTransformer decorator = new IncludeFieldsDecorator(base, Collections.singletonList("a"));

        JsonOutput result = decorator.transform(input);

        assertEquals(loader.load("[{\"a\":1},{},null]"), result.getDocument());
    }

    @Test
    void removesFieldWhenPathGoesDeeperThanItsScalarValue() {
        JsonDocument input = loader.load("{\"address\":\"Piotrowo 3\",\"name\":\"Jan\"}");
        JsonTransformer decorator = new IncludeFieldsDecorator(base, Arrays.asList("name", "address.city"));

        JsonOutput result = decorator.transform(input);

        assertEquals(loader.load("{\"name\":\"Jan\"}"), result.getDocument());
    }

    @Test
    void returnsNullForScalarRoot() {
        JsonTransformer decorator = new IncludeFieldsDecorator(base, Collections.singletonList("name"));

        assertEquals(loader.load("null"), decorator.transform(loader.load("\"Jan\"")).getDocument());
        assertEquals(loader.load("null"), decorator.transform(loader.load("42")).getDocument());
    }

    @Test
    void emptyPropertiesListKeepsOnlyEmptyContainers() {
        JsonDocument input = loader.load("{\"name\":\"Jan\",\"age\":23}");
        JsonTransformer decorator = new IncludeFieldsDecorator(base, Collections.emptyList());

        assertEquals(loader.load("{}"), decorator.transform(input).getDocument());
    }

    @Test
    void doesNotMutateOriginalDocument() {
        JsonDocument input = loader.load("{\"name\":\"Jan\",\"items\":[{\"id\":1,\"x\":2},5]}");
        JsonDocument snapshot = input.copy();
        JsonTransformer decorator = new IncludeFieldsDecorator(base, Collections.singletonList("items.id"));

        decorator.transform(input);

        assertEquals(snapshot, input);
    }

    @Test
    void preservesOutputFormatFromWrappedTransformer() {
        JsonDocument input = loader.load("{\"name\":\"Jan\",\"age\":23}");
        JsonTransformer prettyWrapped = doc -> new JsonOutput(doc, OutputFormat.PRETTY);
        JsonTransformer decorator = new IncludeFieldsDecorator(prettyWrapped, Collections.singletonList("name"));

        assertEquals(OutputFormat.PRETTY, decorator.transform(input).getFormat());
    }

    @Test
    void rejectsNullOrInvalidPropertyPaths() {
        assertThrows(NullPointerException.class, () -> new IncludeFieldsDecorator(base, null));
        assertThrows(IllegalArgumentException.class, () -> new IncludeFieldsDecorator(base, Collections.singletonList(" ")));
        assertThrows(IllegalArgumentException.class, () -> new IncludeFieldsDecorator(base, List.of("address.")));
    }
}
