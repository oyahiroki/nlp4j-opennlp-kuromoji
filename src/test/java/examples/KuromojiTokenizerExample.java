package examples;

import java.util.Arrays;

import nlp4j.opennlp.kuromoji.KuromojiTokenizer;
import opennlp.tools.tokenize.Tokenizer;

public class KuromojiTokenizerExample {

	public static void main(String[] args) {

		Tokenizer tokenizer = new KuromojiTokenizer();

		String[] tokens = tokenizer.tokenize("自動車が故障した。");

		System.out.println(Arrays.toString(tokens));

	}

}
//[自動車, が, 故障, し, た, 。]
