package examples;

import nlp4j.opennlp.kuromoji.KuromojiTokenizer;

import opennlp.tools.document.Document;
import opennlp.tools.document.Layers;
import opennlp.tools.tokenize.TokenizerAnnotator;

public class TokenizerAnnotatorExample {

	public static void main(String[] args) {

		Document doc = Document.of("自動車が故障した。");

		TokenizerAnnotator annotator = new TokenizerAnnotator(new KuromojiTokenizer());

		doc = annotator.annotate(doc);

		doc.get(Layers.TOKENS).forEach(System.out::println);

	}

}
//Annotation[span=[0..3), value=自動車]
//Annotation[span=[3..4), value=が]
//Annotation[span=[4..6), value=故障]
//Annotation[span=[6..7), value=し]
//Annotation[span=[7..8), value=た]
//Annotation[span=[8..9), value=。]
