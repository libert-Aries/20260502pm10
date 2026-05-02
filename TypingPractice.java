import java.util.List;

public class TypingPractice implements TimerThread.TimerCallback {
    private TextUtil textUtil;
    private TimerThread timerThread;
    private ScoreManager scoreManager;
    
    private String originalText;
    private String userInput;
    private int practiceDuration;
    private TextUtil.Difficulty difficulty;
    private TextUtil.TextType textType;
    
    private volatile boolean isStarted;
    private volatile boolean isPaused;
    private volatile boolean isFinished;
    
    private int totalCharsTyped;
    private int correctCharsTyped;
    private int errorCount;
    private int maxContiguousCorrect;
    
    private long lastInputTime;
    private long totalInputTimeMs;
    private static final int PAUSE_THRESHOLD_MS = 5000;
    private static final int CHARS_PER_WORD = 5;
    
    private PracticeCallback callback;

    public interface PracticeCallback {
        void onTextGenerated(String text);
        void onInputUpdate(List<Integer> errorPositions);
        void onTimerUpdate(int remainingSeconds);
        void onPracticeStart();
        void onPracticePause();
        void onPracticeResume();
        void onPracticeFinish(Score score, int rank, int wpm);
        void onStatsUpdate(int speed, int wpm, double accuracy, int errors);
    }

    public TypingPractice() {
        this.textUtil = new TextUtil();
        this.scoreManager = ScoreManager.getInstance();
        this.practiceDuration = 60;
        this.difficulty = TextUtil.Difficulty.EASY;
        this.textType = TextUtil.TextType.WORDS;
        this.isStarted = false;
        this.isPaused = false;
        this.isFinished = false;
        this.userInput = "";
        this.totalInputTimeMs = 0;
        this.lastInputTime = 0;
        this.maxContiguousCorrect = 0;
    }

    public void setCallback(PracticeCallback callback) {
        this.callback = callback;
    }

    public void generateNewText() {
        originalText = textUtil.generateRandomText(difficulty, textType, 500);
        resetStats();
        
        if (callback != null) {
            callback.onTextGenerated(originalText);
            callback.onStatsUpdate(0, 0, 1.0, 0);
        }
    }
    
    private void resetStats() {
        userInput = "";
        totalCharsTyped = 0;
        correctCharsTyped = 0;
        errorCount = 0;
        totalInputTimeMs = 0;
        lastInputTime = 0;
        maxContiguousCorrect = 0;
    }

    public void startPractice() {
        if (originalText == null || originalText.isEmpty()) {
            generateNewText();
        }
        
        isStarted = true;
        isPaused = false;
        isFinished = false;
        resetStats();
        lastInputTime = System.currentTimeMillis();
        
        timerThread = new TimerThread(practiceDuration, this);
        timerThread.start();
        
        if (callback != null) {
            callback.onPracticeStart();
            callback.onStatsUpdate(0, 0, 1.0, 0);
        }
    }

    public void pausePractice() {
        if (isStarted && !isPaused && !isFinished) {
            isPaused = true;
            if (timerThread != null) {
                timerThread.pauseTimer();
            }
            if (callback != null) {
                callback.onPracticePause();
            }
        }
    }

    public void resumePractice() {
        if (isStarted && isPaused && !isFinished) {
            isPaused = false;
            lastInputTime = System.currentTimeMillis();
            if (timerThread != null) {
                timerThread.resumeTimer();
            }
            if (callback != null) {
                callback.onPracticeResume();
            }
        }
    }

    public void stopPractice() {
        if (isStarted) {
            isFinished = true;
            if (timerThread != null) {
                timerThread.stopTimer();
            }
            finishPracticeInternal();
        }
    }

    private void finishPracticeInternal() {
        int elapsedSeconds = practiceDuration - (timerThread != null ? timerThread.getRemainingSeconds() : practiceDuration);
        if (elapsedSeconds <= 0) {
            elapsedSeconds = practiceDuration;
        }
        
        int timeForCalculation = (totalInputTimeMs > 0) ? (int) (totalInputTimeMs / 1000.0) : elapsedSeconds;
        if (timeForCalculation <= 0) {
            timeForCalculation = 1;
        }
        
        int cpm = calculateCPM(timeForCalculation);
        int wpm = calculateWPM(timeForCalculation);
        double accuracy = calculateAccuracy();
        
        Score score = new Score(cpm, wpm, accuracy, elapsedSeconds, difficulty.name(), textType.name());
        scoreManager.addScore(score);
        
        int rank = scoreManager.getRank(score, difficulty.name());
        
        if (callback != null) {
            callback.onPracticeFinish(score, rank, wpm);
        }
    }

    public void handleUserInput(String input) {
        if (!isStarted || isPaused || isFinished) {
            userInput = input;
            return;
        }
        
        long currentTime = System.currentTimeMillis();
        long timeSinceLastInput = currentTime - lastInputTime;
        
        if (timeSinceLastInput < PAUSE_THRESHOLD_MS && lastInputTime > 0) {
            totalInputTimeMs += timeSinceLastInput;
        }
        lastInputTime = currentTime;
        
        int newChars = input.length() - userInput.length();
        
        if (newChars > 0) {
            int startIdx = userInput.length();
            int endIdx = startIdx + newChars;
            
            for (int i = startIdx; i < endIdx && i < input.length() && i < originalText.length(); i++) {
                char typedChar = input.charAt(i);
                char expectedChar = originalText.charAt(i);
                
                totalCharsTyped++;
                
                if (typedChar == expectedChar) {
                    correctCharsTyped++;
                } else {
                    errorCount++;
                }
            }
        }
        
        userInput = input;
        
        int currentCorrect = 0;
        for (int i = 0; i < input.length() && i < originalText.length(); i++) {
            if (input.charAt(i) == originalText.charAt(i)) {
                currentCorrect = i + 1;
            } else {
                break;
            }
        }
        if (currentCorrect > maxContiguousCorrect) {
            maxContiguousCorrect = currentCorrect;
        }
        
        List<Integer> errorPositions = textUtil.getErrorPositions(originalText, userInput);
        
        int elapsedSeconds = practiceDuration - (timerThread != null ? timerThread.getRemainingSeconds() : practiceDuration);
        if (elapsedSeconds <= 0) {
            elapsedSeconds = 1;
        }
        
        int timeForCalculation = (totalInputTimeMs > 0) ? (int) Math.ceil(totalInputTimeMs / 1000.0) : elapsedSeconds;
        if (timeForCalculation <= 0) {
            timeForCalculation = 1;
        }
        
        int cpm = calculateCPM(timeForCalculation);
        int wpm = calculateWPM(timeForCalculation);
        double accuracy = calculateAccuracy();
        
        if (callback != null) {
            callback.onInputUpdate(errorPositions);
            callback.onStatsUpdate(cpm, wpm, accuracy, errorCount);
        }
    }

    private int calculateCPM(int elapsedSeconds) {
        if (elapsedSeconds <= 0) {
            return 0;
        }
        
        int charsToUse = Math.max(correctCharsTyped, maxContiguousCorrect);
        
        if (charsToUse <= 0) {
            return 0;
        }
        
        double minutes = elapsedSeconds / 60.0;
        return (int) Math.round(charsToUse / minutes);
    }

    private int calculateWPM(int elapsedSeconds) {
        if (elapsedSeconds <= 0) {
            return 0;
        }
        
        int charsToUse = Math.max(correctCharsTyped, maxContiguousCorrect);
        
        if (charsToUse <= 0) {
            return 0;
        }
        
        double minutes = elapsedSeconds / 60.0;
        double words = (double) charsToUse / CHARS_PER_WORD;
        return (int) Math.round(words / minutes);
    }

    private double calculateAccuracy() {
        if (totalCharsTyped == 0) {
            return 1.0;
        }
        return (double) correctCharsTyped / totalCharsTyped;
    }

    @Override
    public void onTick(int remainingSeconds) {
        if (callback != null) {
            callback.onTimerUpdate(remainingSeconds);
        }
    }

    @Override
    public void onFinish() {
        isFinished = true;
        finishPracticeInternal();
    }

    public void setPracticeDuration(int seconds) {
        this.practiceDuration = seconds;
    }

    public int getPracticeDuration() {
        return practiceDuration;
    }

    public void setDifficulty(TextUtil.Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public TextUtil.Difficulty getDifficulty() {
        return difficulty;
    }

    public void setTextType(TextUtil.TextType textType) {
        this.textType = textType;
    }

    public TextUtil.TextType getTextType() {
        return textType;
    }

    public TextUtil getTextUtil() {
        return textUtil;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public String getOriginalText() {
        return originalText;
    }

    public String getUserInput() {
        return userInput;
    }

    public boolean isStarted() {
        return isStarted;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public boolean isFinished() {
        return isFinished;
    }

    public int getTotalCharsTyped() {
        return totalCharsTyped;
    }

    public int getCorrectCharsTyped() {
        return correctCharsTyped;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public long getTotalInputTimeMs() {
        return totalInputTimeMs;
    }
}
