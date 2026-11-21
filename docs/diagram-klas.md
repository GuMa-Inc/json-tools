# Diagram UML JSON tools

```mermaid
classDiagram
    direction TB

    class JsonToolsApplication {
        +main(args: String[]) void
    }
    class JsonTools {
        +transform(text: String) String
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

## Dekorator

`JsonOutput` jest wspólnym interfejsem. Obiekt bazowy udostępnia dokument, a dekoratory zawijają go i dodają kolejne operacje. Przykład:

```text
FormatDecorator(MINIFY)
    └── FilterDecorator(INCLUDE, wybrane pola)
            └── BaseJsonOutput(dokument)
```

Wynik przechodzi najpierw przez filtr, a potem przez minifikację. Fabryka tworzy łańcuch na podstawie opcji żądania.

`JsonToolsApplication`, `JsonToolsController` i `JsonTools` pochodzą z ramy bazowej. `JsonLoader` i `JsonDocument` dodano w `4816f5b`. Pozostałe klasy oraz nowe metody kontrolera są planowane.
