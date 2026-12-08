package examples;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import nlp4j.opennlp.kuromoji.KuromojiTokenizer;

public class KuromojiTokenizerExampleUserDic1 {

	public static void main(String[] args) throws IOException {
		KuromojiTokenizer tokenizer = KuromojiTokenizer.builder()
				.userDictionaryJson(new File("src/test/resources/userDic.json")).build();

		String[] tokens = tokenizer.tokenize("令和の米騒動");

		System.out.println(Arrays.toString(tokens));

	}

}
//[令和, の, 米騒動]
