package examples;

import java.io.IOException;

import nlp4j.opennlp.kuromoji.KuromojiTokenizer;

public class KuromojiTokenizerExampleUserDic2 {

	public static void main(String[] args) throws IOException {
		String json = """
				{
				  "entries": [
				    {
				      "word": "米騒動",
				      "lex": "米騒動X",
				      "reading": "コメソウドウ",
				      "pos": "名詞"
				    }
				  ]
				}
				""";

		KuromojiTokenizer tokenizer = KuromojiTokenizer.builder().userDictionaryJson(json).build();

		tokenizer.analyze("米騒動").forEach(System.out::println);
	}

}
//KuromojiMorpheme[begin=0, end=3, surface=米騒動, baseForm=米騒動X, partOfSpeech=名詞, reading=コメソウドウ, pronunciation=null, inflectionType=null, inflectionForm=null]
