package nlp4j.opennlp.kuromoji;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import nlp4j.Document;
import nlp4j.Keyword;
import nlp4j.impl.DefaultDocument;
import nlp4j.ja.JapaneseUserDicEntry;
import nlp4j.krmj.annotator.KuromojiAnnotator.TokenizeMode;

import opennlp.tools.tokenize.Tokenizer;
import opennlp.tools.util.Span;

import java.io.Reader;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;

/**
 * Kuromoji-based tokenizer for Apache OpenNLP.
 *
 * <p>
 * This class uses the NLP4J Kuromoji implementation internally.
 * </p>
 *
 * @since 0.1.0.0
 */
public class KuromojiTokenizer implements Tokenizer {

	private static final String TARGET = "text";

	/**
	 * Tokenization mode.
	 */
	public enum Mode {
		NORMAL, SEARCH, EXTENDED
	}

	/**
	 * Internal NLP4J annotator.
	 */
	private final nlp4j.krmj.annotator.KuromojiAnnotator delegate;

	/**
	 * Creates a tokenizer with default settings.
	 */
	public KuromojiTokenizer() {
		this(nlp4j.krmj.annotator.KuromojiAnnotator.builder().target(TARGET).build());
	}

	/**
	 * Creates a tokenizer with a configured annotator.
	 */
	private KuromojiTokenizer(nlp4j.krmj.annotator.KuromojiAnnotator delegate) {

		this.delegate = Objects.requireNonNull(delegate, "delegate");
	}

	/**
	 * Returns a new builder.
	 *
	 * @return builder
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Performs Japanese morphological analysis.
	 *
	 * @param text original text
	 * @return morphological analysis results
	 */
	public List<KuromojiMorpheme> analyze(String text) {

		Objects.requireNonNull(text, "text");

		if (text.isEmpty()) {
			return List.of();
		}

		Document doc = new DefaultDocument();

		doc.putAttribute(TARGET, text);

		try {
			delegate.annotate(doc);
		} catch (Exception e) {
			throw new IllegalStateException("Kuromoji analysis failed.", e);
		}

		List<KuromojiMorpheme> results = new ArrayList<>();

		for (Keyword kwd : doc.getKeywords()) {

			KuromojiMorpheme morpheme = new KuromojiMorpheme(kwd.getBegin(), kwd.getEnd(), kwd.getStr(), kwd.getLex(),
					kwd.getFacet(), kwd.getReading(), null, // pronunciation
					null, // inflectionType
					null // inflectionForm
			);

			results.add(morpheme);
		}

		return List.copyOf(results);
	}

	/**
	 * Returns token surface forms.
	 *
	 * @param text original text
	 * @return tokens
	 */
	@Override
	public String[] tokenize(String text) {

		return analyze(text).stream().map(KuromojiMorpheme::surface).toArray(String[]::new);
	}

	/**
	 * Returns token spans.
	 *
	 * <p>
	 * Offsets are UTF-16 code unit offsets.
	 * </p>
	 *
	 * @param text original text
	 * @return token spans
	 */
	@Override
	public Span[] tokenizePos(String text) {

		return analyze(text).stream().map(m -> new Span(m.begin(), m.end())).toArray(Span[]::new);
	}

	/**
	 * Builder for KuromojiTokenizer.
	 *
	 * @since 0.1.0.0
	 */
	public static class Builder {

		private final nlp4j.krmj.annotator.KuromojiAnnotator.Builder delegateBuilder = nlp4j.krmj.annotator.KuromojiAnnotator
				.builder().target(TARGET);

		private Builder() {
		}

		/**
		 * Sets the tokenization mode.
		 *
		 * @param mode tokenization mode
		 * @return this builder
		 */
		public Builder mode(Mode mode) {

			Objects.requireNonNull(mode, "mode");

			delegateBuilder.mode(TokenizeMode.valueOf(mode.name()));

			return this;
		}

		/**
		 * Sets whether punctuation should be discarded.
		 *
		 * @param discardPunctuation discard punctuation
		 * @return this builder
		 */
		public Builder discardPunctuation(boolean discardPunctuation) {

			delegateBuilder.discardPunctuation(discardPunctuation);

			return this;
		}

		/**
		 * Loads a CSV user dictionary.
		 *
		 * @param file dictionary file
		 * @return this builder
		 * @throws IOException if reading fails
		 */
		public Builder userDictionary(File file) throws IOException {

			delegateBuilder.userDictionary(file);

			return this;
		}

		/**
		 * Loads a CSV user dictionary.
		 *
		 * <p>
		 * The caller is responsible for closing the stream.
		 * </p>
		 *
		 * @param inputStream dictionary input stream
		 * @return this builder
		 * @throws IOException if reading fails
		 */
		public Builder userDictionary(InputStream inputStream) throws IOException {

			delegateBuilder.userDictionary(inputStream);

			return this;
		}

		/**
		 * Adds a user dictionary entry.
		 *
		 * @param word    surface form
		 * @param reading reading
		 * @param pos     part of speech
		 * @return this builder
		 */
		public Builder addUserDicEntry(String word, String reading, String pos) {

			return addUserDicEntry(word, word, reading, pos);
		}

		/**
		 * Adds a user dictionary entry with a custom normalized form.
		 *
		 * @param word    surface form
		 * @param lex     normalized form
		 * @param reading reading
		 * @param pos     part of speech
		 * @return this builder
		 */
		public Builder addUserDicEntry(String word, String lex, String reading, String pos) {

			JapaneseUserDicEntry entry = JapaneseUserDicEntry.builder().word(word).lex(lex).reading(reading).pos(pos)
					.build();

			delegateBuilder.addUserDicEntry(entry);

			return this;
		}

		/**
		 * Builds a tokenizer.
		 *
		 * @return tokenizer
		 */
		public KuromojiTokenizer build() {

			return new KuromojiTokenizer(delegateBuilder.build());
		}

		/**
		 * Loads a JSON user dictionary from a file.
		 *
		 * @param file JSON dictionary file (UTF-8)
		 * @return this builder
		 * @throws IOException if reading fails
		 * @since 0.1.0.0
		 */
		public Builder userDictionaryJson(File file) throws IOException {

			Objects.requireNonNull(file, "file");

			try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {

				return userDictionaryJson(reader);
			}
		}

		/**
		 * Loads a JSON user dictionary from an input stream.
		 *
		 * <p>
		 * The caller is responsible for closing the stream.
		 * </p>
		 *
		 * @param inputStream JSON dictionary input stream (UTF-8)
		 * @return this builder
		 * @throws IOException if reading fails
		 * @since 0.1.0.0
		 */
		public Builder userDictionaryJson(InputStream inputStream) throws IOException {

			Objects.requireNonNull(inputStream, "inputStream");

			Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

			return userDictionaryJson(reader);
		}

		/**
		 * Loads a JSON user dictionary from a JSON string.
		 *
		 * @param json JSON dictionary string
		 * @return this builder
		 * @throws IOException if parsing fails
		 * @since 0.1.0.0
		 */
		public Builder userDictionaryJson(String json) throws IOException {

			Objects.requireNonNull(json, "json");

			return userDictionaryJson(new StringReader(json));
		}

		/**
		 * Loads a JSON user dictionary from a reader.
		 *
		 * <p>
		 * The caller is responsible for closing the reader.
		 * </p>
		 *
		 * @param reader JSON dictionary reader
		 * @return this builder
		 * @throws IOException if parsing or validation fails
		 * @since 0.1.0.0
		 */
		public Builder userDictionaryJson(Reader reader) throws IOException {

			Objects.requireNonNull(reader, "reader");

			try {

				JsonElement root = JsonParser.parseReader(reader);

				if (!root.isJsonObject()) {
					throw new IllegalArgumentException("User dictionary must be a JSON object.");
				}

				JsonObject json = root.getAsJsonObject();

				String schemaVersion = getOptionalString(json, "schemaVersion", "1.0");

				String language = getOptionalString(json, "language", "ja");

				if (!"1.0".equals(schemaVersion)) {
					throw new IllegalArgumentException("Unsupported schema version: " + schemaVersion);
				}

				if (!"ja".equalsIgnoreCase(language)) {
					throw new IllegalArgumentException("Unsupported language: " + language);
				}

				JsonElement entriesElement = json.get("entries");

				if (entriesElement == null || !entriesElement.isJsonArray()) {

					throw new IllegalArgumentException("'entries' must be a JSON array.");
				}

				JsonArray entries = entriesElement.getAsJsonArray();

				List<JapaneseUserDicEntry> dictionary = new ArrayList<>();

				for (int i = 0; i < entries.size(); i++) {

					JsonElement element = entries.get(i);

					if (!element.isJsonObject()) {
						throw new IllegalArgumentException("Invalid dictionary entry at index: " + i);
					}

					JsonObject entry = element.getAsJsonObject();

					try {

						String word = getRequiredString(entry, "word");

						String lex = getOptionalString(entry, "lex", word);

						String reading = getRequiredString(entry, "reading");

						String pos = getOptionalString(entry, "pos", "名詞");

						JapaneseUserDicEntry dicEntry = JapaneseUserDicEntry.builder().word(word).lex(lex)
								.reading(reading).pos(pos).build();

						dictionary.add(dicEntry);

					} catch (IllegalArgumentException e) {

						throw new IllegalArgumentException(
								"Invalid dictionary entry at index " + i + ": " + e.getMessage(), e);
					}
				}

				// Register entries only after validating
				// the entire JSON dictionary.
				for (JapaneseUserDicEntry entry : dictionary) {
					delegateBuilder.addUserDicEntry(entry);
				}

				return this;

			} catch (JsonParseException | IllegalArgumentException e) {

				throw new IOException("Invalid JSON user dictionary: " + e.getMessage(), e);
			}
		}

		/**
		 * Returns a required string property.
		 */
		private static String getRequiredString(JsonObject json, String key) {

			JsonElement element = json.get(key);

			if (element == null || element.isJsonNull()) {
				throw new IllegalArgumentException("Required property is missing: " + key);
			}

			if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {

				throw new IllegalArgumentException("Property must be a string: " + key);
			}

			String value = element.getAsString();

			if (value.isBlank()) {
				throw new IllegalArgumentException("Property must not be blank: " + key);
			}

			return value;
		}

		/**
		 * Returns an optional string property.
		 */
		private static String getOptionalString(JsonObject json, String key, String defaultValue) {

			JsonElement element = json.get(key);

			if (element == null || element.isJsonNull()) {
				return defaultValue;
			}

			return getRequiredString(json, key);
		}
	}
}