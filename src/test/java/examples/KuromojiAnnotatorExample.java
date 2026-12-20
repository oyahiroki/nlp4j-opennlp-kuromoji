package examples;

import nlp4j.opennlp.kuromoji.KuromojiAnnotator;
import nlp4j.opennlp.kuromoji.KuromojiLayers;

import opennlp.tools.document.Document;
import opennlp.tools.document.Layers;

public class KuromojiAnnotatorExample {

	public static void main(String[] args) {

		opennlp.tools.document.Document doc = Document.of("自動車が故障した。");

		doc = new KuromojiAnnotator().annotate(doc);

		System.out.println("--- TOKENS ---");

		doc.get(Layers.TOKENS).forEach(System.out::println);

		System.out.println("--- MORPHEMES ---");

		doc.get(KuromojiLayers.MORPHEMES).forEach(System.out::println);

		System.out.println("--- READINGS ---");

		doc.get(KuromojiLayers.READINGS).forEach(System.out::println);

	}

}
//--- TOKENS ---
//Annotation[span=[0..3), value=自動車]
//Annotation[span=[3..4), value=が]
//Annotation[span=[4..6), value=故障]
//Annotation[span=[6..7), value=し]
//Annotation[span=[7..8), value=た]
//Annotation[span=[8..9), value=。]
//--- MORPHEMES ---
//Annotation[span=[0..3), value=KuromojiMorpheme[begin=0, end=3, surface=自動車, baseForm=自動車, partOfSpeech=名詞, reading=ジドウシャ, pronunciation=null, inflectionType=null, inflectionForm=null]]
//Annotation[span=[3..4), value=KuromojiMorpheme[begin=3, end=4, surface=が, baseForm=が, partOfSpeech=助詞, reading=ガ, pronunciation=null, inflectionType=null, inflectionForm=null]]
//Annotation[span=[4..6), value=KuromojiMorpheme[begin=4, end=6, surface=故障, baseForm=故障, partOfSpeech=名詞, reading=コショウ, pronunciation=null, inflectionType=null, inflectionForm=null]]
//Annotation[span=[6..7), value=KuromojiMorpheme[begin=6, end=7, surface=し, baseForm=する, partOfSpeech=動詞, reading=シ, pronunciation=null, inflectionType=null, inflectionForm=null]]
//Annotation[span=[7..8), value=KuromojiMorpheme[begin=7, end=8, surface=た, baseForm=た, partOfSpeech=助動詞, reading=タ, pronunciation=null, inflectionType=null, inflectionForm=null]]
//Annotation[span=[8..9), value=KuromojiMorpheme[begin=8, end=9, surface=。, baseForm=。, partOfSpeech=記号, reading=。, pronunciation=null, inflectionType=null, inflectionForm=null]]
//--- READINGS ---
//Annotation[span=[0..3), value=ジドウシャ]
//Annotation[span=[3..4), value=ガ]
//Annotation[span=[4..6), value=コショウ]
//Annotation[span=[6..7), value=シ]
//Annotation[span=[7..8), value=タ]
//Annotation[span=[8..9), value=。]
