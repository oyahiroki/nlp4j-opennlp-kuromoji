package examples;

import java.io.IOException;
import java.io.InputStream;

import nlp4j.opennlp.kuromoji.KuromojiTokenizer;

public class KuromojiTokenizerExampleUserDic3 {

	public static void main(String[] args) throws IOException {
		try (InputStream is = KuromojiTokenizerExampleUserDic3.class.getResourceAsStream("/userDic.json")) {

			KuromojiTokenizer tokenizer = KuromojiTokenizer.builder().userDictionaryJson(is).build();

			tokenizer.analyze("令和の米騒動").forEach(System.out::println);
		}
	}

}
//KuromojiMorpheme[begin=0, end=2, surface=令和, baseForm=令和, partOfSpeech=名詞, reading=レイワ, pronunciation=null, inflectionType=null, inflectionForm=null]
//KuromojiMorpheme[begin=2, end=3, surface=の, baseForm=の, partOfSpeech=助詞, reading=ノ, pronunciation=null, inflectionType=null, inflectionForm=null]
//KuromojiMorpheme[begin=3, end=6, surface=米騒動, baseForm=米騒動X, partOfSpeech=名詞, reading=コメソウドウ, pronunciation=null, inflectionType=null, inflectionForm=null]
