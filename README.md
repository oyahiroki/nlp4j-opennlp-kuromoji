# NLP4J OpenNLP Kuromoji

**Japanese morphological analysis for Apache OpenNLP using Kuromoji and NLP4J.**

`nlp4j-opennlp-kuromoji` integrates the Kuromoji implementation of [NLP4J](https://nlp4j.org/) with [Apache OpenNLP](https://opennlp.apache.org/).

It provides both an implementation of the standard OpenNLP `Tokenizer` interface and a `DocumentAnnotator` for the OpenNLP Document Annotation API. Applications can perform Japanese tokenization and morphological analysis without having to work directly with NLP4J's internal document model.

## Features

- Japanese tokenization through the OpenNLP `Tokenizer` interface
- Token spans with offsets into the original text
- Morphological analysis, including surface forms, base forms, part-of-speech tags, and readings
- Integration with the OpenNLP Document Annotation API
- Standard token layers and Kuromoji-specific annotation layers
- Sentence-aware analysis when a sentence layer is already present
- Configurable tokenization modes: `NORMAL`, `SEARCH`, and `EXTENDED`
- Optional punctuation filtering
- CSV and JSON user dictionaries
- Programmatic user dictionary registration and custom lexical normalization

## Getting Started

### Build from source

This is a Java library built with Maven. Use a JDK compatible with the project's `pom.xml`, which also defines the required versions of Apache OpenNLP and NLP4J.

From the root directory of the repository, run:

```bash
mvn clean install
```

To run the unit tests:

```bash
mvn test
```

Use an Apache OpenNLP version that provides the `opennlp.tools.document` API when working with document annotations.

## Usage

### 1. Basic tokenization

`KuromojiTokenizer` implements `opennlp.tools.tokenize.Tokenizer` and can be used through the standard OpenNLP interface.

```java
import java.util.Arrays;

import nlp4j.opennlp.kuromoji.KuromojiTokenizer;
import opennlp.tools.tokenize.Tokenizer;

Tokenizer tokenizer = new KuromojiTokenizer();

String[] tokens = tokenizer.tokenize("自動車が故障した。");

System.out.println(Arrays.toString(tokens));
```

Output:

```text
[自動車, が, 故障, し, た, 。]
```

The input sentence means "The car broke down."

### 2. Token spans

Use `tokenizePos()` to obtain the positions of tokens in the original text.

```java
import nlp4j.opennlp.kuromoji.KuromojiTokenizer;
import opennlp.tools.tokenize.Tokenizer;
import opennlp.tools.util.Span;

String text = "自動車が故障した。";
Tokenizer tokenizer = new KuromojiTokenizer();

for (Span span : tokenizer.tokenizePos(text)) {
    System.out.println(span + " " +
        text.substring(span.getStart(), span.getEnd()));
}
```

Offsets use Java's UTF-16 code units, with an inclusive start offset and an exclusive end offset. They can be used directly with `String.substring()`.

### 3. Morphological analysis

Use `analyze()` to obtain detailed morphological information rather than just token strings.

```java
import nlp4j.opennlp.kuromoji.KuromojiMorpheme;
import nlp4j.opennlp.kuromoji.KuromojiTokenizer;

KuromojiTokenizer tokenizer = new KuromojiTokenizer();

for (KuromojiMorpheme m : tokenizer.analyze("自動車が故障した。")) {
    System.out.printf("%d\t%d\t%s\t%s\t%s\t%s%n",
        m.begin(), m.end(), m.surface(), m.baseForm(),
        m.partOfSpeech(), m.reading());
}
```

Example result:

| Begin | End | Surface | Base form | Part of speech | Reading |
| ---: | ---: | --- | --- | --- | --- |
| 0 | 3 | 自動車 | 自動車 | 名詞 | ジドウシャ |
| 3 | 4 | が | が | 助詞 | ガ |
| 4 | 6 | 故障 | 故障 | 名詞 | コショウ |
| 6 | 7 | し | する | 動詞 | シ |
| 7 | 8 | た | た | 助動詞 | タ |
| 8 | 9 | 。 | 。 | 記号 | 。 |

Part-of-speech tags and readings are obtained from the NLP4J Kuromoji implementation. They are not converted to Universal Dependencies tags or another standardized tag set.

### 4. OpenNLP Document Annotation API

`KuromojiAnnotator` implements `opennlp.tools.document.DocumentAnnotator`.

```java
import nlp4j.opennlp.kuromoji.KuromojiAnnotator;
import nlp4j.opennlp.kuromoji.KuromojiLayers;
import opennlp.tools.document.Document;
import opennlp.tools.document.DocumentAnnotator;
import opennlp.tools.document.Layers;

Document doc = Document.of("自動車が故障した。");

DocumentAnnotator annotator = new KuromojiAnnotator();
doc = annotator.annotate(doc);

System.out.println("--- TOKENS ---");
doc.get(Layers.TOKENS).forEach(System.out::println);

System.out.println("--- MORPHEMES ---");
doc.get(KuromojiLayers.MORPHEMES).forEach(System.out::println);

System.out.println("--- READINGS ---");
doc.get(KuromojiLayers.READINGS).forEach(System.out::println);
```

The standard token layer contains annotations such as:

```text
Annotation[span=[0..3), value=自動車]
Annotation[span=[3..4), value=が]
Annotation[span=[4..6), value=故障]
Annotation[span=[6..7), value=し]
Annotation[span=[7..8), value=た]
Annotation[span=[8..9), value=。]
```

The annotator requires no existing annotation layers. If `Layers.SENTENCES` is present, it analyzes each annotated sentence separately and maps morpheme offsets back to the original document. Otherwise, it analyzes the entire document. It does not perform sentence detection itself.

Always use the `Document` returned by `annotate()`. If any of the output layers already exists, the annotator throws an `IllegalArgumentException` rather than overwriting it.

## Tokenizer Configuration

Use `KuromojiTokenizer.builder()` to configure the tokenizer.

```java
import nlp4j.opennlp.kuromoji.KuromojiTokenizer;

KuromojiTokenizer tokenizer = KuromojiTokenizer.builder()
    .mode(KuromojiTokenizer.Mode.SEARCH)
    .discardPunctuation(true)
    .build();
```

| Option | Description |
| --- | --- |
| `mode(Mode.NORMAL)` | Normal tokenization mode |
| `mode(Mode.SEARCH)` | Search-oriented tokenization mode |
| `mode(Mode.EXTENDED)` | Extended tokenization mode |
| `discardPunctuation(boolean)` | Controls whether punctuation is discarded |
| `userDictionary(...)` | Loads a CSV user dictionary |
| `userDictionaryJson(...)` | Loads a JSON user dictionary |
| `addUserDicEntry(...)` | Registers an individual user dictionary entry |

The configured tokenizer can also be passed to `new KuromojiAnnotator(tokenizer)` to use the same configuration with the Document Annotation API.

## User Dictionaries

User dictionaries allow applications to control the treatment of domain-specific terminology, proper nouns, product names, and other expressions.

### 1. JSON user dictionary

Create a UTF-8 file named `userDic.json`:

```json
{
  "schemaVersion": "1.0",
  "language": "ja",
  "entries": [
    {
      "word": "令和",
      "reading": "レイワ",
      "pos": "名詞"
    },
    {
      "word": "米騒動",
      "lex": "米騒動X",
      "reading": "コメソウドウ",
      "pos": "名詞"
    }
  ]
}
```

The following fields are supported:

| Field | Required | Default | Description |
| --- | --- | --- | --- |
| `schemaVersion` | No | `"1.0"` | Dictionary schema version; currently only `1.0` is supported |
| `language` | No | `"ja"` | Dictionary language; currently only `ja` (case-insensitive) is supported |
| `entries` | Yes | — | Array of dictionary entry objects |
| `entries[].word` | Yes | — | Surface form |
| `entries[].lex` | No | Value of `word` | Custom normalized lexical form |
| `entries[].reading` | Yes | — | Reading |
| `entries[].pos` | No | `"名詞"` | Part-of-speech tag |

String fields must be non-blank when supplied. Optional string fields use their defaults when omitted or explicitly set to `null`. Invalid JSON or invalid dictionary fields detected by the parser result in an `IOException`.

#### Load from a file

```java
import java.io.File;
import nlp4j.opennlp.kuromoji.KuromojiTokenizer;

KuromojiTokenizer tokenizer = KuromojiTokenizer.builder()
    .userDictionaryJson(new File("userDic.json"))
    .build();

tokenizer.analyze("令和の米騒動")
    .forEach(System.out::println);
```

With the example dictionary, the expected token sequence is `令和`, `の`, `米騒動`. The last morpheme retains `米騒動` as its surface form and has `米騒動X` as its base form (the custom lexical value).

#### Load from a JSON string

```java
import nlp4j.opennlp.kuromoji.KuromojiTokenizer;

String json = """
    {
      "entries": [
        {
          "word": "米騒動",
          "lex": "米騒動X",
          "reading": "コメソウドウ"
        }
      ]
    }
    """;

KuromojiTokenizer tokenizer = KuromojiTokenizer.builder()
    .userDictionaryJson(json)
    .build();
```

#### Load from a classpath resource

The following example assumes that `userDic.json` is available at the root of the classpath:

```java
import java.io.InputStream;
import java.util.Objects;
import nlp4j.opennlp.kuromoji.KuromojiTokenizer;

KuromojiTokenizer tokenizer;

try (InputStream in = Objects.requireNonNull(
        KuromojiTokenizer.class.getResourceAsStream("/userDic.json"),
        "userDic.json not found")) {

    tokenizer = KuromojiTokenizer.builder()
        .userDictionaryJson(in)
        .build();
}
```

JSON dictionaries can be loaded from a `File`, `InputStream`, JSON `String`, or `Reader`. Files and input streams are decoded as UTF-8. The caller is responsible for closing supplied input streams and readers. The dictionary-loading examples assume that the enclosing method handles or declares `IOException`.

### 2. CSV user dictionary

Existing CSV dictionaries supported by the NLP4J Kuromoji implementation can also be used:

```java
import java.io.File;
import nlp4j.opennlp.kuromoji.KuromojiTokenizer;

KuromojiTokenizer tokenizer = KuromojiTokenizer.builder()
    .userDictionary(new File("userDic.csv"))
    .build();
```

The builder accepts a `File` or an `InputStream`. The underlying NLP4J Kuromoji implementation handles the CSV dictionary format.

### 3. Programmatic dictionary registration

Dictionary entries can be registered directly without external dictionary files.

```java
import nlp4j.opennlp.kuromoji.KuromojiTokenizer;

KuromojiTokenizer tokenizer = KuromojiTokenizer.builder()
    .addUserDicEntry("令和", "レイワ", "名詞")
    .addUserDicEntry("米騒動", "米騒動X", "コメソウドウ", "名詞")
    .build();
```

The three-argument overload uses the surface form as the lexical form. The four-argument overload accepts a custom lexical form:

```java
addUserDicEntry(word, reading, pos)
addUserDicEntry(word, lex, reading, pos)
```

### 4. User dictionaries with Document Annotation

```java
import java.io.File;
import nlp4j.opennlp.kuromoji.KuromojiAnnotator;
import nlp4j.opennlp.kuromoji.KuromojiLayers;
import nlp4j.opennlp.kuromoji.KuromojiTokenizer;
import opennlp.tools.document.Document;

KuromojiTokenizer tokenizer = KuromojiTokenizer.builder()
    .userDictionaryJson(new File("userDic.json"))
    .discardPunctuation(true)
    .build();

Document doc = Document.of("令和の米騒動");
doc = new KuromojiAnnotator(tokenizer).annotate(doc);

doc.get(KuromojiLayers.MORPHEMES).forEach(System.out::println);
```

## Annotation Layers

The annotator provides an OpenNLP standard token layer and a set of Kuromoji-specific layers.

| Java constant | Layer name | Annotation value type |
| --- | --- | --- |
| `Layers.TOKENS` | OpenNLP standard token layer | `String` |
| `KuromojiLayers.MORPHEMES` | `kuromoji:morphemes` | `KuromojiMorpheme` |
| `KuromojiLayers.BASE_FORMS` | `kuromoji:base_forms` | `String` |
| `KuromojiLayers.POS_TAGS` | `kuromoji:pos_tags` | `String` |
| `KuromojiLayers.READINGS` | `kuromoji:readings` | `String` |
| `KuromojiLayers.PRONUNCIATIONS` | `kuromoji:pronunciations` | `String` |
| `KuromojiLayers.INFLECTION_TYPES` | `kuromoji:inflection_types` | `String` |
| `KuromojiLayers.INFLECTION_FORMS` | `kuromoji:inflection_forms` | `String` |

Annotations in these layers use spans in the original document. Individual morphological attributes are added only when their values are non-null; therefore, attribute layers do not necessarily contain the same number of annotations as the token layer. Use spans to associate annotations across layers.

The pronunciation, inflection type, and inflection form layers are currently created but empty (see [Current Limitations](#current-limitations)).

## Morphological Data Model

`KuromojiMorpheme` is a Java record representing an individual morpheme.

| Accessor | Type | Description |
| --- | --- | --- |
| `begin()` | `int` | Inclusive start offset |
| `end()` | `int` | Exclusive end offset |
| `surface()` | `String` | Original surface form |
| `baseForm()` | `String` | NLP4J lexical value, including custom normalized forms |
| `partOfSpeech()` | `String` | Part-of-speech tag supplied by NLP4J |
| `reading()` | `String` | Reading, when available |
| `pronunciation()` | `String` | Reserved; currently `null` |
| `inflectionType()` | `String` | Reserved; currently `null` |
| `inflectionForm()` | `String` | Reserved; currently `null` |

## Architecture

The public API is based on OpenNLP, while Japanese morphological analysis is delegated to the existing NLP4J Kuromoji implementation.

```mermaid
flowchart TD
    App[OpenNLP Application]
    App --> TA[OpenNLP Tokenizer API]
    App --> DA[OpenNLP Document Annotation API]
    TA --> KT[KuromojiTokenizer]
    DA --> KA[KuromojiAnnotator]
    KA --> KT
    KA --> L[KuromojiLayers]
    KT --> M[KuromojiMorpheme]
    D[CSV / JSON / Programmatic User Dictionaries] --> KT
    KT --> NLP[NLP4J Kuromoji Implementation]
    NLP --> K[Kuromoji]
```

All four core classes are in the `nlp4j.opennlp.kuromoji` package:

| Class | Responsibility |
| --- | --- |
| `KuromojiTokenizer` | OpenNLP-compatible tokenization, morphological analysis, and configuration |
| `KuromojiAnnotator` | Converts morphological results into OpenNLP document annotations |
| `KuromojiMorpheme` | Represents a Japanese morpheme |
| `KuromojiLayers` | Defines Kuromoji-specific annotation layer keys |

The package serves as an adapter between the two libraries. It reuses the existing NLP4J analysis engine and exposes familiar interfaces to OpenNLP applications.

## Current Limitations

- Pronunciation, inflection type, and inflection form are not populated by the current adapter. Their record fields return `null`, and their annotation layers are empty.
- `baseForm()` contains NLP4J's lexical value, which may be a user-defined normalized form rather than a linguistic lemma.
- Part-of-speech tags are not mapped to the OpenNLP standard POS layer or to an external standardized tag set.
- The annotator uses existing sentence annotations if available but does not perform sentence detection.
- Existing output annotation layers are not overwritten.

## Examples and Tests

The project includes example programs for basic tokenization, document annotation, and dictionary loading:

- `KuromojiTokenizerExample`
- `KuromojiAnnotatorExample`
- `KuromojiTokenizerExampleUserDic1` through `KuromojiTokenizerExampleUserDic4`

`KuromojiTokenizerTestCase` contains tests for tokenization, morphological analysis, token spans, punctuation filtering, empty input, programmatic dictionary registration, JSON dictionary loading, and invalid dictionary input.

## Contributing

Feedback, bug reports, and contributions are welcome. When reporting a tokenization or annotation issue, please include a minimal input example, the expected and actual results, tokenizer settings, and relevant dependency versions. If a user dictionary is involved, include a minimal dictionary that reproduces the issue.

## Related Projects

- [NLP4J](https://nlp4j.org/) — natural language processing and text analytics tools
- [NLP4J on GitHub](https://github.com/oyahiroki/nlp4j)
- [Apache OpenNLP](https://opennlp.apache.org/) — a machine learning-based natural language processing toolkit
- [Kuromoji](https://www.atilika.org/) — a Japanese morphological analyzer

---

`nlp4j-opennlp-kuromoji` is an NLP4J integration for Apache OpenNLP and is not an official Apache OpenNLP component.
