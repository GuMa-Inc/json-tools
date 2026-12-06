package pl.put.poznan.tools.logic;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TextComparatorTest {

    private final TextComparator comparator = new TextComparator();

    @Test
    void findsDifferingLinesWithLineNumbersAndContent() {
        String text1 = "{\n  \"name\": \"Jan\",\n  \"age\": 23\n}";
        String text2 = "{\n  \"name\": \"Jan\",\n  \"age\": 25\n}";

        ComparisonResult result = comparator.compare(text1, text2);

        assertEquals(
                List.of(new LineDifference(3, "  \"age\": 23", "  \"age\": 25")),
                result.getDifferences());
    }

    @Test
    void worksForArbitraryNonJsonText() {
        String text1 = "Ala ma kota\nKot ma Ale\nKoniec";
        String text2 = "Ala ma psa\nKot ma Ale\nKoniec!";

        ComparisonResult result = comparator.compare(text1, text2);

        assertEquals(
                List.of(
                        new LineDifference(1, "Ala ma kota", "Ala ma psa"),
                        new LineDifference(3, "Koniec", "Koniec!")),
                result.getDifferences());
    }

    @Test
    void returnsNoDifferencesForIdenticalTexts() {
        String text = "pierwsza\ndruga\ntrzecia";

        ComparisonResult result = comparator.compare(text, text);

        assertTrue(result.getDifferences().isEmpty());
    }

    @Test
    void returnsNoDifferencesWhenBothTextsAreEmpty() {
        ComparisonResult result = comparator.compare("", "");

        assertTrue(result.getDifferences().isEmpty());
    }

    @Test
    void marksEntireSecondTextAsDifferenceWhenFirstIsEmpty() {
        ComparisonResult result = comparator.compare("", "linia 1\nlinia 2");

        assertEquals(
                List.of(
                        new LineDifference(1, null, "linia 1"),
                        new LineDifference(2, null, "linia 2")),
                result.getDifferences());
    }

    @Test
    void marksEntireFirstTextAsDifferenceWhenSecondIsEmpty() {
        ComparisonResult result = comparator.compare("linia 1\nlinia 2", "");

        assertEquals(
                List.of(
                        new LineDifference(1, "linia 1", null),
                        new LineDifference(2, "linia 2", null)),
                result.getDifferences());
    }

    @Test
    void handlesTextsWithDifferentLineCounts() {
        ComparisonResult result = comparator.compare("a\nb", "a\nb\nc\nd");

        assertEquals(
                List.of(
                        new LineDifference(3, null, "c"),
                        new LineDifference(4, null, "d")),
                result.getDifferences());
    }

    @Test
    void normalizesWindowsAndUnixLineEndings() {
        ComparisonResult result = comparator.compare("a\r\nb\r\nc", "a\nb\nc");

        assertTrue(result.getDifferences().isEmpty());
    }

    @Test
    void rejectsNullArgumentsAndReturnsUnmodifiableResult() {
        assertThrows(NullPointerException.class, () -> comparator.compare(null, "a"));
        assertThrows(NullPointerException.class, () -> comparator.compare("a", null));
        assertThrows(IllegalArgumentException.class, () -> new LineDifference(0, "a", "b"));

        ComparisonResult result = comparator.compare("a", "b");
        assertThrows(UnsupportedOperationException.class,
                () -> result.getDifferences().add(new LineDifference(2, "c", "d")));
    }

    @Test
    void handlesFirstTextLongerThanSecond() {
        ComparisonResult result = comparator.compare("a\nb\nc", "a");

        assertEquals(
                List.of(
                        new LineDifference(2, "b", null),
                        new LineDifference(3, "c", null)),
                result.getDifferences());
    }

    @Test
    void detectsTrailingNewlineAndBlankLines() {
        ComparisonResult trailing = comparator.compare("a\n", "a");
        assertEquals(
                List.of(new LineDifference(2, "", null)),
                trailing.getDifferences());

        ComparisonResult blank = comparator.compare("a\n\nb", "a\nb");
        assertEquals(
                List.of(
                        new LineDifference(2, "", "b"),
                        new LineDifference(3, "b", null)),
                blank.getDifferences());
    }

    @Test
    void preservesAndDetectsWhitespaceDifferences() {
        ComparisonResult result = comparator.compare("  hello", "hello ");

        assertEquals(
                List.of(new LineDifference(1, "  hello", "hello ")),
                result.getDifferences());
    }

    @Test
    void normalizesCarriageReturnLineEndings() {
        ComparisonResult result = comparator.compare("a\rb\rc", "a\nb\nc");

        assertTrue(result.getDifferences().isEmpty());
    }

    @Test
    void comparisonResultRejectsNullAndCopiesInputList() {
        assertThrows(NullPointerException.class, () -> new ComparisonResult(null));

        java.util.List<LineDifference> source = new java.util.ArrayList<>();
        source.add(new LineDifference(1, "a", "b"));
        ComparisonResult result = new ComparisonResult(source);
        source.clear();

        assertEquals(1, result.getDifferences().size());
    }
}