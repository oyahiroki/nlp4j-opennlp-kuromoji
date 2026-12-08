package nlp4j.opennlp.kuromoji;

import opennlp.tools.document.LayerKey;

/**
 * Annotation layer keys for Kuromoji.
 *
 * @since 0.1.0.0
 */
public final class KuromojiLayers {

	private KuromojiLayers() {
	}

	/**
	 * Full morphological analysis results.
	 */
	public static final LayerKey<KuromojiMorpheme> MORPHEMES = LayerKey.of("kuromoji:morphemes",
			KuromojiMorpheme.class);

	/**
	 * Base forms of morphemes.
	 */
	public static final LayerKey<String> BASE_FORMS = LayerKey.of("kuromoji:base_forms", String.class);

	/**
	 * Native Kuromoji part-of-speech tags.
	 */
	public static final LayerKey<String> POS_TAGS = LayerKey.of("kuromoji:pos_tags", String.class);

	/**
	 * Readings of morphemes.
	 */
	public static final LayerKey<String> READINGS = LayerKey.of("kuromoji:readings", String.class);

	/**
	 * Pronunciations of morphemes.
	 */
	public static final LayerKey<String> PRONUNCIATIONS = LayerKey.of("kuromoji:pronunciations", String.class);

	/**
	 * Inflection types.
	 */
	public static final LayerKey<String> INFLECTION_TYPES = LayerKey.of("kuromoji:inflection_types", String.class);

	/**
	 * Inflection forms.
	 */
	public static final LayerKey<String> INFLECTION_FORMS = LayerKey.of("kuromoji:inflection_forms", String.class);

}