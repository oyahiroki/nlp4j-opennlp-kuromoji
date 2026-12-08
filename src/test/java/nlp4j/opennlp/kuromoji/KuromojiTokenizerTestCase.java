package nlp4j.opennlp.kuromoji;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import junit.framework.TestCase;
import opennlp.tools.util.Span;

/**
 * @since 0.1.0.0
 */
public class KuromojiTokenizerTestCase extends TestCase {

	public void testTokenize() {

		KuromojiTokenizer tokenizer = new KuromojiTokenizer();

		String[] tokens = tokenizer.tokenize("私は学校に行きました。");

		assertEquals(8, tokens.length);
		assertEquals("私", tokens[0]);
	}

	public void testAnalyze() {

		KuromojiTokenizer tokenizer = new KuromojiTokenizer();

		List<KuromojiMorpheme> morphemes = tokenizer.analyze("私は学校に行きました。");

		assertEquals(8, morphemes.size());

		assertEquals("行く", morphemes.get(4).baseForm());
	}

	public void testDiscardPunctuation() {

		KuromojiTokenizer tokenizer = KuromojiTokenizer.builder().discardPunctuation(true).build();

		String[] tokens = tokenizer.tokenize("私は学校に行きました。");

		assertEquals(7, tokens.length);

		assertFalse(Arrays.asList(tokens).contains("。"));
	}

	public void testTokenizePos() {

		String text = "私は学校に行きました。";

		KuromojiTokenizer tokenizer = new KuromojiTokenizer();

		Span[] spans = tokenizer.tokenizePos(text);

		assertEquals(8, spans.length);

		assertEquals("私", text.substring(spans[0].getStart(), spans[0].getEnd()));
	}

	public void testUserDictionary() {

		KuromojiTokenizer tokenizer = KuromojiTokenizer.builder().addUserDicEntry("令和", "レイワ", "名詞")
				.addUserDicEntry("米騒動", "米騒動X", "コメソウドウ", "名詞").build();

		List<KuromojiMorpheme> morphemes = tokenizer.analyze("令和の米騒動");

		assertEquals(3, morphemes.size());

		assertEquals("令和", morphemes.get(0).surface());

		assertEquals("レイワ", morphemes.get(0).reading());

		assertEquals("名詞", morphemes.get(0).partOfSpeech());

		assertEquals("米騒動", morphemes.get(2).surface());

		assertEquals("米騒動X", morphemes.get(2).baseForm());
	}

	public void testEmptyText() {

		KuromojiTokenizer tokenizer = new KuromojiTokenizer();

		assertEquals(0, tokenizer.tokenize("").length);
	}

	/**
	 * Tests a JSON-based user dictionary.
	 */
	public void testUserDictionaryJson() throws Exception {

		String json = """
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
				      "reading": "コメソウドウ"
				    }
				  ]
				}
				""";

		KuromojiTokenizer tokenizer = KuromojiTokenizer.builder().userDictionaryJson(json).build();

		List<KuromojiMorpheme> morphemes = tokenizer.analyze("令和の米騒動");

		assertEquals(3, morphemes.size());

		assertEquals("令和", morphemes.get(0).surface());
		assertEquals("令和", morphemes.get(0).baseForm());
		assertEquals("レイワ", morphemes.get(0).reading());
		assertEquals("名詞", morphemes.get(0).partOfSpeech());

		assertEquals("の", morphemes.get(1).surface());

		assertEquals("米騒動", morphemes.get(2).surface());
		assertEquals("米騒動X", morphemes.get(2).baseForm());
		assertEquals("コメソウドウ", morphemes.get(2).reading());
		assertEquals("名詞", morphemes.get(2).partOfSpeech());
	}

	public void testInvalidUserDictionaryJson() throws Exception {

		String json = """
				{
				  "entries": [
				    {
				      "word": "米騒動"
				    }
				  ]
				}
				""";

		try {

			KuromojiTokenizer.builder().userDictionaryJson(json).build();

			fail("IOException expected.");

		} catch (IOException expected) {

			assertTrue(expected.getMessage().contains("reading"));
		}
	}
}