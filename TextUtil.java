import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TextUtil {
    private static final Random random = new Random();
    
    private static final String[] EASY_WORDS = {
        "the", "and", "for", "are", "but", "not", "you", "all", "can", "had",
        "her", "was", "one", "our", "out", "day", "get", "has", "him",
        "his", "how", "its", "may", "new", "now", "old", "see", "two", "way",
        "who", "boy", "did", "own", "say", "she", "use", "his", "man", "big",
        "come", "good", "time", "very", "make", "like", "just", "help", "with", "your"
    };
    
    private static final String[] MEDIUM_WORDS = {
        "program", "computer", "software", "hardware", "keyboard", "monitor",
        "printer", "network", "database", "algorithm", "function", "variable",
        "constant", "parameter", "interface", "inheritance", "polymorphism",
        "encapsulation", "abstraction", "exception", "collection", "iterator",
        "generic", "thread", "process", "memory", "pointer", "reference",
        "compile", "execute", "debug", "optimize", "refactor", "document",
        "version", "repository", "branch", "merge", "commit", "push", "pull"
    };
    
    private static final String[] SENTENCES = {
        "The quick brown fox jumps over the lazy dog.",
        "Pack my box with five dozen liquor jugs.",
        "How vexingly quick daft zebras jump!",
        "The five boxing wizards jump quickly.",
        "Sphinx of black quartz, judge my vow.",
        "Two driven jocks help fax my big quiz.",
        "Sympathizing would fix Quaker objectives.",
        "A wizard's job is to vex chumps quickly in fog.",
        "By Jove, my quick study of lexicography won a prize!",
        "Waxy and quivering, jocks fumble the pizza.",
        "When zombies arrive, quickly fax judge Pat.",
        "Heavy boxes perform quick waltzes and jigs.",
        "Jack quietly moved up front and seized the big ball of wax.",
        "Few black taxis drive up major roads on quiet hazy nights.",
        "The quick onyx goblin jumps over the lazy dwarf."
    };
    
    private static final String[] CODE_SNIPPETS = {
        "public static void main(String[] args) { System.out.println(\"Hello World!\"); }",
        "for (int i = 0; i < 10; i++) { System.out.println(i); }",
        "if (condition) { doSomething(); } else { doOther(); }",
        "List<String> list = new ArrayList<>(); list.add(\"test\");",
        "try { riskyMethod(); } catch (Exception e) { e.printStackTrace(); }",
        "int result = a + b * c - d / e % f;",
        "String text = \"Hello \" + name + \"!\";"
    };
    
    private static final String[] NUMBERS_SYMBOLS = {
        "1234567890",
        "!@#$%^&*()_+",
        "{}[]|\\:;\"'<>?,./",
        "1+2*3=7, (4+5)/3=3",
        "var x = 10; const PI = 3.14159;",
        "https://www.example.com/path?query=value#fragment"
    };

    private String customText = "";

    public enum Difficulty {
        EASY, MEDIUM, HARD
    }

    public enum TextType {
        WORDS, SENTENCES, CODE, NUMBERS, CUSTOM
    }

    public String generateRandomText(Difficulty difficulty, TextType textType, int length) {
        if (textType == TextType.CUSTOM) {
            return customText.isEmpty() ? generateWords(Difficulty.EASY, length) : customText;
        }
        
        switch (textType) {
            case SENTENCES:
                return generateSentences(difficulty, length);
            case CODE:
                return generateCode(difficulty, length);
            case NUMBERS:
                return generateNumbersSymbols(difficulty, length);
            case WORDS:
            default:
                return generateWords(difficulty, length);
        }
    }

    private String generateWords(Difficulty difficulty, int length) {
        StringBuilder sb = new StringBuilder();
        String[] wordPool = getWordPool(difficulty);
        
        while (sb.length() < length) {
            String word = wordPool[random.nextInt(wordPool.length)];
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(word);
        }
        
        return sb.substring(0, Math.min(length, sb.length()));
    }

    private String[] getWordPool(Difficulty difficulty) {
        switch (difficulty) {
            case HARD:
                return MEDIUM_WORDS;
            case MEDIUM:
                return mergeArrays(EASY_WORDS, MEDIUM_WORDS);
            case EASY:
            default:
                return EASY_WORDS;
        }
    }

    private String[] mergeArrays(String[] a1, String[] a2) {
        String[] result = new String[a1.length + a2.length];
        System.arraycopy(a1, 0, result, 0, a1.length);
        System.arraycopy(a2, 0, result, a1.length, a2.length);
        return result;
    }

    private String generateSentences(Difficulty difficulty, int length) {
        StringBuilder sb = new StringBuilder();
        
        while (sb.length() < length) {
            String sentence = SENTENCES[random.nextInt(SENTENCES.length)];
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(sentence);
        }
        
        return sb.substring(0, Math.min(length, sb.length()));
    }

    private String generateCode(Difficulty difficulty, int length) {
        StringBuilder sb = new StringBuilder();
        
        while (sb.length() < length) {
            String code = CODE_SNIPPETS[random.nextInt(CODE_SNIPPETS.length)];
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(code);
        }
        
        return sb.substring(0, Math.min(length, sb.length()));
    }

    private String generateNumbersSymbols(Difficulty difficulty, int length) {
        StringBuilder sb = new StringBuilder();
        
        while (sb.length() < length) {
            String text = NUMBERS_SYMBOLS[random.nextInt(NUMBERS_SYMBOLS.length)];
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(text);
        }
        
        return sb.substring(0, Math.min(length, sb.length()));
    }

    public boolean loadCustomTextFromFile(File file) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (sb.length() > 0) {
                    sb.append(" ");
                }
                sb.append(line);
            }
            customText = sb.toString();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void setCustomText(String text) {
        this.customText = text;
    }

    public String getCustomText() {
        return customText;
    }

    public List<Integer> getErrorPositions(String original, String input) {
        List<Integer> errors = new ArrayList<>();
        int minLength = Math.min(original.length(), input.length());
        
        for (int i = 0; i < minLength; i++) {
            if (original.charAt(i) != input.charAt(i)) {
                errors.add(i);
            }
        }
        
        for (int i = minLength; i < original.length(); i++) {
            errors.add(i);
        }
        
        return errors;
    }

    public int calculateCorrectChars(String original, String input) {
        int correct = 0;
        int minLength = Math.min(original.length(), input.length());
        
        for (int i = 0; i < minLength; i++) {
            if (original.charAt(i) == input.charAt(i)) {
                correct++;
            }
        }
        
        return correct;
    }
}
