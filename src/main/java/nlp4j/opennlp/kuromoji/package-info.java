/**
 * Provides Japanese morphological analysis for Apache OpenNLP
 * using Kuromoji and NLP4J.
 *
 * <p>
 * This package integrates the NLP4J Kuromoji implementation
 * with the standard Apache OpenNLP APIs, allowing applications
 * to perform Japanese tokenization and morphological analysis
 * without directly depending on the NLP4J document model.
 * </p>
 *
 * <h2>Core Classes</h2>
 *
 * <ul>
 * <li>{@link nlp4j.opennlp.kuromoji.KuromojiTokenizer}
 * - Kuromoji-based implementation of the OpenNLP Tokenizer interface.</li>
 *
 * <li>{@link nlp4j.opennlp.kuromoji.KuromojiAnnotator}
 * - Japanese morphological annotator for the OpenNLP Document API.</li>
 *
 * <li>{@link nlp4j.opennlp.kuromoji.KuromojiMorpheme}
 * - Immutable representation of a Japanese morpheme.</li>
 *
 * <li>{@link nlp4j.opennlp.kuromoji.KuromojiLayers}
 * - Annotation layer definitions for Japanese morphological analysis.</li>
 * </ul>
 *
 * <h2>Features</h2>
 *
 * <ul>
 * <li>Japanese tokenization using the OpenNLP Tokenizer interface.</li>
 * <li>Token surface forms and character offsets.</li>
 * <li>Morphological information, including base forms,
 * part-of-speech tags, and readings.</li>
 * <li>Integration with the OpenNLP Document Annotation API.</li>
 * <li>Sentence-aware morphological analysis.</li>
 * <li>Configurable tokenization modes: NORMAL, SEARCH, and EXTENDED.</li>
 * <li>Optional punctuation filtering.</li>
 * <li>CSV and JSON-based user dictionaries.</li>
 * <li>Programmatic registration of user dictionary entries.</li>
 * <li>Custom lexical normalization through user dictionaries.</li>
 * </ul>
 *
 * <h2>Basic Tokenization</h2>
 *
 * <pre>{@code
 * Tokenizer tokenizer = new KuromojiTokenizer();
 *
 * String[] tokens = tokenizer.tokenize("自動車が故障した。");
 * }</pre>
 *
 * <h2>Morphological Analysis</h2>
 *
 * <pre>{@code
 * KuromojiTokenizer tokenizer = new KuromojiTokenizer();
 *
 * tokenizer.analyze("自動車が故障した。")
 *     .forEach(System.out::println);
 * }</pre>
 *
 * <h2>Document Annotation</h2>
 *
 * <pre>{@code
 * Document doc = Document.of("自動車が故障した。");
 *
 * doc = new KuromojiAnnotator().annotate(doc);
 *
 * doc.get(Layers.TOKENS)
 *     .forEach(System.out::println);
 *
 * doc.get(KuromojiLayers.MORPHEMES)
 *     .forEach(System.out::println);
 * }</pre>
 *
 * <h2>User Dictionaries</h2>
 *
 * <p>
 * User dictionaries can be configured through
 * {@link nlp4j.opennlp.kuromoji.KuromojiTokenizer.Builder}.
 * Dictionary entries can be loaded from CSV or JSON,
 * or registered programmatically.
 * </p>
 *
 * <pre>{@code
 * KuromojiTokenizer tokenizer = KuromojiTokenizer.builder()
 *     .addUserDicEntry("令和", "レイワ", "名詞")
 *     .addUserDicEntry("米騒動", "コメソウドウ", "名詞")
 *     .build();
 *
 * tokenizer.analyze("令和の米騒動")
 *     .forEach(System.out::println);
 * }</pre>
 *
 * <h2>Character Offsets</h2>
 *
 * <p>
 * Character offsets are expressed in UTF-16 code units,
 * with an inclusive begin offset and an exclusive end offset.
 * When an existing sentence layer is used, morpheme offsets
 * are mapped to the original document.
 * </p>
 *
 * <h2>Morphological Information</h2>
 *
 * <p>
 * Base forms are derived from NLP4J lexical values and may
 * contain custom normalized forms defined by user dictionaries.
 * Pronunciation, inflection type, and inflection form are
 * reserved for future support and are not populated by the
 * current implementation.
 * </p>
 *
 * @see nlp4j.opennlp.kuromoji.KuromojiTokenizer
 * @see nlp4j.opennlp.kuromoji.KuromojiAnnotator
 * @see nlp4j.opennlp.kuromoji.KuromojiMorpheme
 * @see nlp4j.opennlp.kuromoji.KuromojiLayers
 * @see <a href="https://nlp4j.org/">NLP4J</a>
 * @see <a href="https://opennlp.apache.org/">Apache OpenNLP</a>
 *
 * @since 0.1.0.0
 */
package nlp4j.opennlp.kuromoji;