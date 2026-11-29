# Diagram UML JSON tools

Docelowy model części serwerowej.

```mermaid
classDiagram
    direction TB

    class JsonToolsApplication {
        +main(args: String[]) void
    }
    class JsonToolsController {
        +minimize(json: String) String
        +format(json: String) String
        +transform(json: String, options: TransformOptions) String
        +compare(left: String, right: String) ComparisonResult
    }
    class JsonTransformerFactory {
        +create(options: TransformOptions) JsonTransformer
    }
    class JsonTransformer {
        <<interface>>
        +transform(document: JsonDocument) JsonOutput
    }
    class BaseJsonTransformer {
        +transform(document: JsonDocument) JsonOutput
    }
    class JsonTransformerDecorator {
        <<abstract>>
        #wrapped: JsonTransformer
        +transform(document: JsonDocument) JsonOutput
    }
    class IncludeFieldsDecorator {
        -properties: Set~String~
        +transform(document: JsonDocument) JsonOutput
    }
    class ExcludeFieldsDecorator {
        -properties: Set~String~
        +transform(document: JsonDocument) JsonOutput
    }
    class MinifyingDecorator {
        +transform(document: JsonDocument) JsonOutput
    }
    class FormattingDecorator {
        +transform(document: JsonDocument) JsonOutput
    }
    class JsonOutput {
        -document: JsonDocument
        -format: OutputFormat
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
    JsonToolsController ..> JsonTransformerFactory : zleca złożenie łańcucha
    JsonToolsController ..> JsonTransformer : uruchamia łańcuch
    JsonToolsController ..> JsonOutput : wywołuje render
    JsonToolsController ..> TextComparator : zleca porównanie
    JsonTransformerFactory ..> BaseJsonTransformer : tworzy bazę
    JsonTransformerFactory ..> JsonTransformerDecorator : dobiera dekoratory
    JsonTransformer <|.. BaseJsonTransformer
    JsonTransformer <|.. JsonTransformerDecorator
    JsonTransformerDecorator --> JsonTransformer : zawija
    JsonTransformerDecorator <|-- IncludeFieldsDecorator
    JsonTransformerDecorator <|-- ExcludeFieldsDecorator
    JsonTransformerDecorator <|-- MinifyingDecorator
    JsonTransformerDecorator <|-- FormattingDecorator
    JsonTransformer ..> JsonOutput : zwraca
    JsonOutput --> JsonDocument : przechowuje
    JsonLoader ..> JsonDocument : tworzy
    TextComparator ..> ComparisonResult : zwraca
```

## Przepływ transformacji

Kontroler wczytuje JSON przez `JsonLoader`. Fabryka dobiera dekoratory według `TransformOptions`, czyli wyboru filtra, listy pól i opcjonalnego formatu. Wywołania `/api/minimize` i `/api/format` przekazują odpowiednio gotową opcję minifikacji lub formatowania.

```text
MinifyingDecorator
    └── IncludeFieldsDecorator(wybrane pola)
            └── BaseJsonTransformer
```

Baza przekazuje dokument jako `JsonOutput`. Filtr działa na kopii dokumentu i zachowuje ustawienie formatu. Dekorator formatu ustawia `COMPACT` lub `PRETTY` i zachowuje dokument. Kontroler wywołuje `render()` na gotowym wyniku, więc JSON jest parsowany raz na wejściu i serializowany raz na wyjściu.

Projekt zakłada maksymalnie jeden filtr i jeden format na żądanie. Dla nowej operacji `transform` proponowany format domyślny to `PRETTY`. Porównywanie tekstów ma osobny przepływ.

## Stan implementacji

Stan według porównanych commitów `bb92092` (baza), `7e0c8c1` (refaktoryzacja) i `cc8e808` (formatowanie).

| Klasy | Stan i następna zmiana |
|---|---|
| `JsonToolsApplication`, `JsonLoader`, `JsonDocument` | Są w bazie. Użyć istniejących klas. |
| `JsonToolsController` | Minifikacja jest w bazie, formatowanie w `cc8e808`. Podpiąć fabrykę do obu ścieżek. Metody `transform` i `compare` są planowane. |
| `JsonTransformer`, `BaseJsonTransformer`, `JsonTransformerDecorator` | Są w `7e0c8c1`. Zachować wspólną klasę i delegowanie. Zmienić wynik z `String` na `JsonOutput`. |
| `MinifyingDecorator`, `FormattingDecorator` | Są odpowiednio w `7e0c8c1` i `cc8e808`. Dekoratory mają ustawiać format, a istniejący zapis zwarty i zapis z wcięciami można wykorzystać w `JsonOutput.render()`. |
| `JsonTransformerFactory`, `JsonOutput` | Do dodania. Fabryka buduje łańcuch, a wynik łączy dokument z formatem. |
| `IncludeFieldsDecorator`, `ExcludeFieldsDecorator` | Do dodania osobno. Uzgodnić zakres filtrowania zagnieżdżonych pól i kryterium wykluczania z backlogu. |
| `TextComparator`, `ComparisonResult` | Do dodania. Porównują dwa teksty i opisują różnice między liniami. |

