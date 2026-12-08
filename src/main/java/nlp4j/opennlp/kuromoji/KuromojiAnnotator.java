package nlp4j.opennlp.kuromoji;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import opennlp.tools.document.Annotation;
import opennlp.tools.document.Document;
import opennlp.tools.document.DocumentAnnotator;
import opennlp.tools.document.LayerKey;
import opennlp.tools.document.Layers;
import opennlp.tools.util.Span;

/**
 * Kuromoji morphological annotator for Apache OpenNLP.
 *
 * @since 0.1.0.0
 */
public class KuromojiAnnotator implements DocumentAnnotator {

	private final KuromojiTokenizer tokenizer;

	/**
	 * Creates an annotator with the default tokenizer.
	 */
	public KuromojiAnnotator() {
		this(new KuromojiTokenizer());
	}

	/**
	 * Creates an annotator with a custom tokenizer.
	 *
	 * @param tokenizer the Kuromoji tokenizer
	 */
	public KuromojiAnnotator(KuromojiTokenizer tokenizer) {

		this.tokenizer = Objects.requireNonNull(tokenizer, "tokenizer");

	}

	/**
	 * No input annotation layers are required.
	 */
	@Override
	public Set<LayerKey<?>> requires() {

		return Set.of();

	}

	/**
	 * Returns the layers provided by this annotator.
	 */
	@Override
	public Set<LayerKey<?>> provides() {

		return Set.of(

				// OpenNLP standard layers
				Layers.TOKENS,

				// Kuromoji-specific layers
				KuromojiLayers.MORPHEMES, KuromojiLayers.BASE_FORMS, KuromojiLayers.POS_TAGS, KuromojiLayers.READINGS,
				KuromojiLayers.PRONUNCIATIONS, KuromojiLayers.INFLECTION_TYPES, KuromojiLayers.INFLECTION_FORMS

		);

	}

	/**
	 * Annotates the document using Kuromoji.
	 */
	@Override
	public Document annotate(Document document) {

		if (document == null) {
			throw new IllegalArgumentException("document must not be null");
		}

		// Reject duplicate layers before analysis.
		for (LayerKey<?> layer : provides()) {

			if (document.layers().contains(layer)) {
				throw new IllegalArgumentException("Layer already exists: " + layer);
			}

		}

		String text = document.text().toString();

		List<KuromojiMorpheme> morphemes = analyzeDocument(document, text);

		List<Annotation<String>> tokens = new ArrayList<>();

		List<Annotation<KuromojiMorpheme>> annotations = new ArrayList<>();

		List<Annotation<String>> baseForms = new ArrayList<>();

		List<Annotation<String>> posTags = new ArrayList<>();

		List<Annotation<String>> readings = new ArrayList<>();

		List<Annotation<String>> pronunciations = new ArrayList<>();

		List<Annotation<String>> inflectionTypes = new ArrayList<>();

		List<Annotation<String>> inflectionForms = new ArrayList<>();

		for (KuromojiMorpheme m : morphemes) {

			validateMorpheme(text, m);

			Span span = new Span(m.begin(), m.end());

			tokens.add(new Annotation<>(span, m.surface()));

			annotations.add(new Annotation<>(span, m));

			addIfPresent(baseForms, span, m.baseForm());

			addIfPresent(posTags, span, m.partOfSpeech());

			addIfPresent(readings, span, m.reading());

			addIfPresent(pronunciations, span, m.pronunciation());

			addIfPresent(inflectionTypes, span, m.inflectionType());

			addIfPresent(inflectionForms, span, m.inflectionForm());

		}

		return document

				.with(Layers.TOKENS, tokens)

				.with(KuromojiLayers.MORPHEMES, annotations)

				.with(KuromojiLayers.BASE_FORMS, baseForms)

				.with(KuromojiLayers.POS_TAGS, posTags)

				.with(KuromojiLayers.READINGS, readings)

				.with(KuromojiLayers.PRONUNCIATIONS, pronunciations)

				.with(KuromojiLayers.INFLECTION_TYPES, inflectionTypes)

				.with(KuromojiLayers.INFLECTION_FORMS, inflectionForms);

	}

	/**
	 * Analyzes each sentence when a sentence layer exists. Otherwise, analyzes the
	 * entire document.
	 */
	private List<KuromojiMorpheme> analyzeDocument(Document document, String text) {

		if (!document.layers().contains(Layers.SENTENCES)) {

			return tokenizer.analyze(text);

		}

		List<KuromojiMorpheme> results = new ArrayList<>();

		for (Annotation<String> sentence : document.get(Layers.SENTENCES)) {

			int offset = sentence.span().getStart();

			String sentenceText = text.substring(offset, sentence.span().getEnd());

			for (KuromojiMorpheme m : tokenizer.analyze(sentenceText)) {

				validateMorpheme(sentenceText, m);

				results.add(new KuromojiMorpheme(m.begin() + offset, m.end() + offset, m.surface(), m.baseForm(),
						m.partOfSpeech(), m.reading(), m.pronunciation(), m.inflectionType(), m.inflectionForm()));

			}

		}

		return results;

	}

	/**
	 * Validates offsets and the original surface form.
	 */
	private static void validateMorpheme(String text, KuromojiMorpheme m) {

		if (m.begin() < 0 || m.end() <= m.begin() || m.end() > text.length()) {

			throw new IllegalArgumentException("Invalid morpheme offsets: " + m);

		}

		if (!text.substring(m.begin(), m.end()).equals(m.surface())) {

			throw new IllegalArgumentException("Invalid morpheme surface: " + m);

		}

	}

	/**
	 * Adds an annotation if a value is available.
	 */
	private static <T> void addIfPresent(List<Annotation<T>> annotations, Span span, T value) {

		if (value != null) {

			annotations.add(new Annotation<>(span, value));

		}

	}

	@Override
	public String toString() {

		return getClass().getSimpleName();

	}

}