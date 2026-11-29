# Diagram UML JSON tools

```mermaid
classDiagram
    direction TB

    class JsonToolsApplication {
        +main(args: String[]) void
    }
    class JsonToolsController {
        +minimize(json: String) String
        +transform(json: String, options: TransformOptions) String
        +compare(left: String, right: String) ComparisonResult
    }
    class JsonOutputFactory {
        +create(document: JsonDocument, options: TransformOptions) JsonOutput
    }
    class JsonOutput {
        <<interface>>
        +render() String
    }
    class BaseJsonOutput {
        -document: JsonDocument
        +render() String
    }
    class FilterDecorator {
        -wrapped: JsonOutput
        -properties: Set~String~
        -mode: FilterMode
        +render() String
    }
    class FormatDecorator {
        -wrapped: JsonOutput
        -mode: FormatMode
        +render() String
    }
    class JsonLoader {
        +load(json: String) JsonDocument
    }
    class JsonDocument {
        +getRoot() JsonNode
        +copy() JsonDocument
    }
    class TextComparator {
        +compare(left: String, right: String) ComparisonResult
    }
    class ComparisonResult {
        +differences: List
    }

    JsonToolsApplication ..> JsonToolsController : uruchamia aplikację REST
    JsonToolsController ..> JsonLoader : wczytuje JSON
    JsonToolsController ..> JsonOutputFactory : zleca złożenie
    JsonToolsController ..> JsonOutput : wywołuje render
    JsonToolsController ..> TextComparator : zleca porównanie
    JsonOutputFactory ..> JsonOutput : tworzy łańcuch
    JsonOutputFactory ..> BaseJsonOutput : tworzy
    JsonOutputFactory ..> FilterDecorator : opcjonalnie tworzy
    JsonOutputFactory ..> FormatDecorator : opcjonalnie tworzy
    JsonLoader ..> JsonDocument : tworzy
    BaseJsonOutput --> JsonDocument : używa
    JsonOutput <|.. BaseJsonOutput
    JsonOutput <|.. FilterDecorator
    JsonOutput <|.. FormatDecorator
    FilterDecorator --> JsonOutput : zawija
    FormatDecorator --> JsonOutput : zawija
    FilterDecorator ..> JsonLoader : parsuje wynik
    FormatDecorator ..> JsonLoader : parsuje wynik
    TextComparator ..> ComparisonResult : zwraca
```

## Stan implementacji

Porównanie `main` (`bb92092`) z PR-em `refactor` (`7e0c8c1`).

| Klasa w UML | Rola | Co już jest |
|---|---|---|
| `JsonToolsApplication` | Uruchamia aplikację Spring Boot. | Na `main`. |
| `JsonToolsController` | Obsługuje żądania REST. | Na `main` działa `/api/minimize`. Brakuje `transform` i `compare`. |
| `JsonLoader` | Sprawdza JSON i wczytuje go do modelu. | Na `main` od `4816f5b`. |
| `JsonDocument` | Przechowuje drzewo JSON i pozwala je skopiować. | Na `main` od `4816f5b`. |
| `JsonOutput` | Udostępnia wynik przez `render()`. | W PR podobną rolę pełni `JsonTransformer.transform(document)`. |
| `BaseJsonOutput` | Przechowuje dokument i zwraca jego tekst jako początek łańcucha. | W PR `BaseJsonTransformer` dostaje dokument przy każdym wywołaniu. |
| `JsonOutputFactory` | Składa dekoratory według opcji żądania. | Do implementacji. W PR kontroler tworzy jeden stały łańcuch. |
| `FilterDecorator` | Zachowuje lub usuwa wskazane pola. | Do implementacji. |
| `FormatDecorator` | Zapisuje JSON w jednej linii lub z wcięciami. | Minifikacja jest w `JsonMinifier` na `main` i w `MinifyingDecorator` w PR. Brakuje trybu z wcięciami. |
| `TextComparator` | Wskazuje różniące się linie dwóch tekstów. | Do implementacji. |
| `ComparisonResult` | Przechowuje listę różnic do zwrócenia przez API. | Do implementacji. |

## Dekorator

`JsonOutput` jest wspólnym interfejsem. Obiekt bazowy udostępnia dokument, a dekoratory zawijają go i dodają kolejne operacje. Przykład:

```text
FormatDecorator(MINIFY)
    └── FilterDecorator(INCLUDE, wybrane pola)
            └── BaseJsonOutput(dokument)
```

Wynik przechodzi najpierw przez filtr, a potem przez minifikację. Fabryka tworzy łańcuch na podstawie opcji żądania.

