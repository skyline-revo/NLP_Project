import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.lemmatizer.LemmatizerModel;
import opennlp.tools.lemmatizer.LemmatizerME;
import java.io.InputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Opennlp {

    private SentenceDetectorME sentenceDetector;
    private TokenizerME tokenizer;
    private POSTaggerME posTagger;
    private LemmatizerME lemmatizer;

    public Opennlp() {
        try {
            InputStream modelIn = getClass().getClassLoader().getResourceAsStream("models/opennlp-en-ud-ewt-sentence-1.3-2.5.4.bin");
            SentenceModel sentenceModel = new SentenceModel(modelIn);
            sentenceDetector = new SentenceDetectorME(sentenceModel);
            modelIn.close();

            modelIn = getClass().getClassLoader().getResourceAsStream("models/opennlp-en-ud-ewt-tokens-1.3-2.5.4.bin");
            TokenizerModel tokenModel = new TokenizerModel(modelIn);
            tokenizer = new TokenizerME(tokenModel);
            modelIn.close();

            modelIn = getClass().getClassLoader().getResourceAsStream("models/opennlp-en-ud-ewt-pos-1.3-2.5.4.bin");
            POSModel posModel = new POSModel(modelIn);
            posTagger = new POSTaggerME(posModel);
            modelIn.close();

            modelIn = getClass().getClassLoader().getResourceAsStream("models/opennlp-en-ud-ewt-lemmas-1.3-2.5.4.bin");
            LemmatizerModel lemmaModel = new LemmatizerModel(modelIn);
            lemmatizer = new LemmatizerME(lemmaModel);
            modelIn.close();

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("fail to download model");
        }
    }

    public String analyze(String inputText,
                          boolean caseSensitive,
                          String exactWord,
                          String lemma,
                          String posTag,
                          int leftNeighbor,
                          int rightNeighbor) {

        StringBuilder sb = new StringBuilder();
        String[] sentences = sentenceDetector.sentDetect(inputText);
        sb.append("Number of Sentences : ").append(sentences.length).append("\n\n");

        for (String sentence : sentences) {
            sb.append(" sentence :").append(sentence).append("\n");

            String[] tokens = tokenizer.tokenize(sentence);
            String[] posTags = posTagger.tag(tokens);
            String[] lemmas = lemmatizer.lemmatize(tokens, posTags);

            for (int i = 0; i < tokens.length; i++) {
                sb.append(String.format("%s [%s] -> %s\n", tokens[i], posTags[i], lemmas[i]));
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    public List<SentenceResult> analyzeStruct(String inputText) {
        List<SentenceResult> results = new ArrayList<>();
        String[] sentences = sentenceDetector.sentDetect(inputText);

        for (String sentence : sentences) {
            String[] tokens = tokenizer.tokenize(sentence);
            String[] posTags = posTagger.tag(tokens);
            String[] lemmas = lemmatizer.lemmatize(tokens, posTags);

            SentenceResult sr = new SentenceResult();
            sr.originalSentence = sentence;

            for (int i = 0; i < tokens.length; i++) {
                sr.tokens.add(new TokenInfo(tokens[i], posTags[i], lemmas[i]));
            }

            results.add(sr);
        }

        return results;
    }

    public SentenceDetectorME getSentenceDetector() {
        return sentenceDetector;
    }

    public TokenizerME getTokenizer() {
        return tokenizer;
    }

    public POSTaggerME getPosTagger() {
        return posTagger;
    }

    public LemmatizerME getLemmatizer() {
        return lemmatizer;
    }
}
class TokenInfo {
    String token;
    String pos;
    String lemma;

    public TokenInfo(String token, String pos, String lemma) {
        this.token = token;
        this.pos = pos;
        this.lemma = lemma;
    }
}

class SentenceResult {
    String originalSentence;
    List<TokenInfo> tokens = new ArrayList<>();
}
