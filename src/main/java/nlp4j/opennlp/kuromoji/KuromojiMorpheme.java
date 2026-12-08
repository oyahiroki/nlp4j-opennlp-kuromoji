package nlp4j.opennlp.kuromoji;

/**
 * Represents a Japanese morpheme analyzed by Kuromoji.
 *
 * <p>
 * Offsets are UTF-16 code unit offsets. The begin offset is inclusive and the
 * end offset is exclusive.
 * </p>
 *
 * @since 0.1.0.0
 */
public record KuromojiMorpheme(

		int begin, int end,

		String surface, String baseForm,

		String partOfSpeech, String reading, String pronunciation,

		String inflectionType, String inflectionForm

) {

}