package examples;

import java.io.File;
import java.io.IOException;

import nlp4j.opennlp.kuromoji.KuromojiAnnotator;
import nlp4j.opennlp.kuromoji.KuromojiLayers;
import nlp4j.opennlp.kuromoji.KuromojiTokenizer;
import opennlp.tools.document.Document;

public class KuromojiTokenizerExampleUserDic4 {

	public static void main(String[] args) throws IOException {
		KuromojiTokenizer tokenizer = KuromojiTokenizer.builder()
				.userDictionaryJson(new File("src/test/resources/userDic.json")).discardPunctuation(true).build();

		Document doc = Document.of("令和の米騒動");

		doc = new KuromojiAnnotator(tokenizer).annotate(doc);

		doc.get(KuromojiLayers.MORPHEMES).forEach(System.out::println);

	}

}
//Annotation[span=[0..2), value=KuromojiMorpheme[begin=0, end=2, surface=令和, baseForm=令和, partOfSpeech=名詞, reading=レイワ, pronunciation=null, inflectionType=null, inflectionForm=null]]
//Annotation[span=[2..3), value=KuromojiMorpheme[begin=2, end=3, surface=の, baseForm=の, partOfSpeech=助詞, reading=ノ, pronunciation=null, inflectionType=null, inflectionForm=null]]
//Annotation[span=[3..6), value=KuromojiMorpheme[begin=3, end=6, surface=米騒動, baseForm=米騒動X, partOfSpeech=名詞, reading=コメソウドウ, pronunciation=null, inflectionType=null, inflectionForm=null]]
