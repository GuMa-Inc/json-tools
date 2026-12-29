# Diagram UML JSON tools

Docelowy model części serwerowej. Tabela pod diagramem rozróżnia istniejące klasy i planowane zmiany.

```mermaid
classDiagram
    direction LR

    class JsonToolsApplication
    class JsonToolsController {
        +minimize(json: String) String
        +format(json: String) String
        +filterInclude(json: String) String
        +filterExclude(json: String) String
        +transform(json: String, options: TransformOptions) String
        +sortKeys(json: String) String
        +diff(json: String) ComparisonResult
        +validate(json: String) JsonValidationResult
        +merge(left: String, right: String) String
        +query(json: String, expression: String) ArrayNode
    }
    class JsonLoader {
        +load(json: String) JsonDocument
    }
    class JsonTransformerFactory {
        +create(options: TransformOptions) JsonTransformer
    }
    class TransformOptions {
        +isSortKeys() boolean
    }
    class JsonTransformer {
        <<interface>>
        +transform(document: JsonDocument) JsonOutput
    }
    class BaseJsonTransformer
    class JsonTransformerDecorator {
        <<abstract>>
        #wrapped: JsonTransformer
        +transform(document: JsonDocument) JsonOutput
    }
    class IncludeFieldsDecorator {
        -properties: Set~String~
    }
    class ExcludeFieldsDecorator {
        -properties: Set~String~
    }
    class MinifyingDecorator
    class FormattingDecorator
    class SortKeysDecorator
    class JsonOutput {
        -document: JsonDocument
        -format: OutputFormat
        +render() String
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
    class JsonSyntaxValidator {
        +validate(text: String) JsonValidationResult
    }
    class JsonValidationResult {
        +valid: boolean
        +message: String
        +line: Integer
        +column: Integer
    }
    class JsonMerger {
        +merge(base: JsonDocument, override: JsonDocument) JsonDocument
    }
    class JsonQueryEngine {
        +query(document: JsonDocument, expression: String) ArrayNode
    }

    JsonToolsApplication ..> JsonToolsController : uruchamia REST
    JsonToolsController ..> JsonLoader : wczytuje
    JsonToolsController ..> JsonTransformerFactory : zleca transformację
    JsonTransformerFactory ..> TransformOptions : odczytuje
    JsonTransformerFactory ..> JsonTransformer : składa
    JsonTransformer <|.. BaseJsonTransformer
    JsonTransformer <|.. JsonTransformerDecorator
    JsonTransformerDecorator <|-- IncludeFieldsDecorator
    JsonTransformerDecorator <|-- ExcludeFieldsDecorator
    JsonTransformerDecorator <|-- MinifyingDecorator
    JsonTransformerDecorator <|-- FormattingDecorator
    JsonTransformerDecorator <|-- SortKeysDecorator
    JsonTransformer ..> JsonOutput : zwraca
    JsonOutput --> JsonDocument : przechowuje
    JsonToolsController ..> TextComparator : porównuje
    JsonToolsController ..> JsonSyntaxValidator : waliduje
    JsonToolsController ..> JsonMerger : łączy
    JsonToolsController ..> JsonQueryEngine : odpytuje
    JsonSyntaxValidator ..> JsonValidationResult : zwraca
    TextComparator ..> ComparisonResult : zwraca
```

Pole `wrapped` wskazuje kolejny `JsonTransformer` w łańcuchu. Sygnatura `transform` jest wspólna dla bazy i wszystkich dekoratorów.

Walidator używa `JsonLoader` i pobiera pozycję błędu z `InvalidJsonException`. Przy łączeniu i zapytaniach kontroler przekazuje operacjom dokumenty już wczytane przez `JsonLoader`.

## Przepływ transformacji

Kontroler wczytuje JSON przez `JsonLoader`. Fabryka dobiera dekoratory według `TransformOptions`, czyli wyboru filtra, listy pól, sortowania i opcjonalnego formatu. Wywołania `/api/minimize` i `/api/format` przekazują odpowiednio gotową opcję minifikacji lub formatowania. Planowany `sortKeys` przekazuje opcję sortowania, a ogólne `transform` pozwala składać te opcje.

```text
MinifyingDecorator
    └── IncludeFieldsDecorator(wybrane pola)
            └── BaseJsonTransformer
```

Baza przekazuje dokument jako `JsonOutput`. Filtr działa na kopii dokumentu i zachowuje ustawienie formatu. Dekorator formatu ustawia `COMPACT` lub `PRETTY` i zachowuje dokument. Kontroler wywołuje `render()` na gotowym wyniku, więc JSON jest parsowany raz na wejściu i serializowany raz na wyjściu.

Projekt zakłada maksymalnie jeden filtr i jeden format na żądanie. Dla nowej operacji `transform` proponowany format domyślny to `PRETTY`. Porównywanie tekstów ma osobny przepływ.

## Operacje produktu

REST udostępnia operacje klientom zewnętrznym. Dashboard korzysta z tych samych endpointów. Wiersze poniżej opisują kontrakty operacji, a tabela stanu wskazuje, które są już zaimplementowane.

| Operacja | Odpowiedzialność i kontrakt |
|---|---|
| **Minifikacja** | `MinifyingDecorator` ustawia zwarty format. `JsonOutput.render()` zwraca jednowierszowy JSON z tymi samymi danymi. Endpoint `POST /api/minimize` odrzuca błędny JSON. |
| **Formatowanie** | `FormattingDecorator` ustawia zapis z wcięciami. `JsonOutput.render()` zwraca czytelny JSON z tymi samymi danymi. Endpoint `POST /api/format` odrzuca błędny JSON. |
| **Pozostawianie pól** | `IncludeFieldsDecorator` zachowuje wskazane pola, w tym pola określone ścieżką zagnieżdżoną. Wynik zachowuje strukturę kontenerów i pozycje w tablicach. Endpoint `POST /api/filter/include` odrzuca błędny JSON i niepoprawne opcje. |
| **Usuwanie pól** | `ExcludeFieldsDecorator` usuwa wskazane pola, w tym pola określone ścieżką zagnieżdżoną. Wynik zachowuje strukturę kontenerów i pozycje w tablicach. Endpoint `POST /api/filter/exclude` odrzuca błędny JSON i niepoprawne opcje. |
| **Porównywanie tekstów** | `TextComparator` zwraca numery i treść różniących się linii. Dwa puste teksty dają pustą listę. Jeśli tylko jeden tekst jest pusty, każda linia drugiego jest różnicą. Endpoint `POST /api/diff` odrzuca żądania bez dwóch pól tekstowych. |
| **TICKET-19 · Sprawdzanie składni** | `JsonSyntaxValidator` przekazuje oryginalny tekst do istniejącego `JsonLoader`. Wynik potwierdza poprawność albo zawiera komunikat i dostępną pozycję błędu. Brak pozycji to `null` w wyniku. Pusty tekst i same białe znaki dają wynik niepoprawny. GUI zachowuje wpisany tekst. |
| **TICKET-18 · Sortowanie kluczy** | Fabryka dodaje `SortKeysDecorator` z opcji żądania. Dekorator porządkuje rosnąco klucze w kopii drzewa, także w obiektach wewnątrz tablic. Zachowuje wartości, kolejność elementów tablic i ustawienie formatu. `JsonLoader` zgłasza błędny JSON przed sortowaniem. Przy łączeniu opcji sortowanie następuje po filtrowaniu i przed zapisem. |
| **TICKET-17 · Łączenie obiektów** | Kontroler wczytuje oba teksty. `JsonMerger` wymaga dwóch korzeni typu obiekt i zwraca sumę ich kluczy. Dla wspólnego klucza cała wartość z drugiego obiektu zastępuje pierwszą, również gdy wartością jest obiekt lub tablica. Na przykład `{"a":{"x":1}}` i `{"a":{"y":2}}` dają `{"a":{"y":2}}`. |
| **TICKET-16 · Zapytania JSONPath** | `JsonQueryEngine` odczytuje dokument i zwraca tablicę wartości w kolejności trafień. Obsługuje wybór pola, indeksu i wszystkich elementów tablicy, np. `$.users[0].name` i `$.users[*].email`. Jedno trafienie daje tablicę z jednym elementem, brak trafień daje `[]`. Błędne lub nieobsługiwane zapytanie oraz błędny JSON dają czytelny błąd. REST i GUI przekazują dokument oraz zapytanie, a dokument wejściowy pozostaje bez zmian. |

Propozycja algorytmu dla TICKET-18 wykorzystuje programowanie dynamiczne do znalezienia najdłuższego rosnącego podciągu kluczy w każdym obiekcie. Następnie sortuje pozostałe klucze i scala obie uporządkowane listy. Zespół może potwierdzić ten wybór przed implementacją.

## Stan implementacji

| Klasy | Stan i następna zmiana |
|---|---|
| `JsonToolsApplication`, `JsonLoader`, `JsonDocument`, `InvalidJsonException` | Istnieją. Użyć przy nowych operacjach. |
| `JsonToolsController` | Minifikacja, oba filtry i porównywanie są na sprawdzonym `origin/main`. Formatowanie jest na `origin/format_endpoint`. Ogólne `transform` i metody z czterech nowych zadań są planowane. |
| `JsonTransformer`, `BaseJsonTransformer`, `JsonTransformerDecorator`, `JsonOutput` | Istnieją. Łańcuch operuje na dokumencie i formacie, a zapis wykonuje `render()`. |
| `JsonTransformerFactory`, `TransformOptions` | Istnieją. Rozszerzyć o wybór sortowania. |
| `MinifyingDecorator`, `IncludeFieldsDecorator`, `ExcludeFieldsDecorator` | Istnieją. |
| `FormattingDecorator` | Istnieje na `origin/format_endpoint`. |
| `TextComparator`, `ComparisonResult` | Istnieją. Obsługują porównywanie tekstów według linii. |
| `JsonSyntaxValidator`, `JsonValidationResult`, `SortKeysDecorator`, `JsonMerger`, `JsonQueryEngine` | Planowane w TICKET-19, TICKET-18, TICKET-17 i TICKET-16. |

