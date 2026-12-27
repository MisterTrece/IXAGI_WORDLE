package eus.ehu.adsi.wordle;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Game {

    public static final int WORD_LENGTH = 5;
    public static final int MAX_ATTEMPTS = 6;
    public static final int DEFAULT_MODE_ID = 1;
    public static final int CHALLENGE_MODE_ID = 4;

    private final Dictionary dictionary;
    private final WordEvaluator evaluator;
    private final int maxAttempts;
    private final int idModua;
    private final int wordLength;
    private final String fixedTargetWord;
    private final boolean validateInDictionary;
    private final List<Attempt> attempts;

    private String targetWord;
    private boolean finished;
    private boolean won;

    public Game(Dictionary dictionary) {
        this(dictionary, new WordEvaluator(), MAX_ATTEMPTS, DEFAULT_MODE_ID);
    }

    public Game(Dictionary dictionary, int maxAttempts) {
        this(dictionary, new WordEvaluator(), maxAttempts, DEFAULT_MODE_ID);
    }

    public Game(Dictionary dictionary, int maxAttempts, int idModua) {
        this(dictionary, new WordEvaluator(), maxAttempts, idModua);
    }

    public Game(Dictionary dictionary, WordEvaluator evaluator) {
        this(dictionary, evaluator, MAX_ATTEMPTS, DEFAULT_MODE_ID);
    }

    public Game(Dictionary dictionary, WordEvaluator evaluator, int maxAttempts) {
        this(dictionary, evaluator, maxAttempts, DEFAULT_MODE_ID);
    }

    public Game(Dictionary dictionary, WordEvaluator evaluator, int maxAttempts, int idModua) {
        if (maxAttempts <= 0) {
            throw new IllegalArgumentException("maxAttempts debe ser mayor que 0");
        }
        this.dictionary = dictionary;
        this.evaluator = evaluator;
        this.maxAttempts = maxAttempts;
        this.idModua = idModua;
        this.wordLength = WORD_LENGTH;
        this.fixedTargetWord = null;
        this.validateInDictionary = true;
        this.attempts = new ArrayList<>();
        startNewGame();
    }

    public Game(String fixedTargetWord, int maxAttempts) {
        String normalized = normalize(fixedTargetWord);
        if (normalized.isEmpty() || !normalized.matches("[A-ZÑ]+")) {
            throw new IllegalArgumentException("La palabra objetivo del reto no es válida");
        }
        if (maxAttempts <= 0) {
            throw new IllegalArgumentException("maxAttempts debe ser mayor que 0");
        }
        this.dictionary = null;
        this.evaluator = new WordEvaluator();
        this.maxAttempts = maxAttempts;
        this.idModua = CHALLENGE_MODE_ID;
        this.wordLength = normalized.length();
        this.fixedTargetWord = normalized;
        this.validateInDictionary = false;
        this.attempts = new ArrayList<>();
        startNewGame();
    }

    public Attempt tryWord(String word) {
        if (finished) {
            throw new IllegalStateException("La partida ya ha terminado");
        }

        String normalizedWord = normalize(word);

        if (normalizedWord.length() != WORD_LENGTH) {
            throw new IllegalArgumentException(
                    "La palabra debe tener " + WORD_LENGTH + " letras");
        }

        if (!dictionary.contains(normalizedWord)) {
            throw new IllegalArgumentException("La palabra no está en el diccionario");
        }

        Attempt attempt = new Attempt(
                normalizedWord,
                evaluator.evaluate(targetWord, normalizedWord));
        attempts.add(attempt);

        if (normalizedWord.equals(targetWord)) {
            won = true;
            finished = true;
        } else if (attempts.size() == maxAttempts) {
            finished = true;
        }

        return attempt;
    }

    public void startNewGame() {
    	boolean seedPasatu;
    	if(idModua == 1) {
    		LocalDate gaur = LocalDate.now();
    		long seed = gaur.toEpochDay(); //para sacar la seed de hoy
    		seedPasatu = true;
    		targetWord = dictionary.randomWord(seed, seedPasatu);
    		System.out.println(targetWord);
    	}else {
    		targetWord = dictionary.randomWord(0, false);
    	}
    	
        attempts.clear();
        finished = false;
        won = false;
    }

    public int getIdModua() {
        return idModua;
    }

    public int getWordLength() {return wordLength;}

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public List<Attempt> getAttempts() {
        return List.copyOf(attempts);
    }

    public int getRemainingAttempts() {
        return maxAttempts - attempts.size();
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean hasWon() {
        return won;
    }

    public String getTargetWord() {
        if (!finished) {
            throw new IllegalStateException(
                    "La palabra objetivo solo puede consultarse al terminar la partida");
        }
        return targetWord;
    }

    private String normalize(String word) {
        if (word == null) {
            return "";
        }
        return word.trim().toUpperCase(Locale.ROOT);
    }
}