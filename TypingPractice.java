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
    
    private boolean isStarted;
    private boolean isPaused;
    private boolean isFinished;
    
    private int totalCharsTyped;
    private int correctCharsTyped;
    private int errorCount;
    
    private PracticeCallback callback;

    public interface PracticeCallback {
        void onTextGenerated(String text);
        void onInputUpdate(List<Integer> errorPositions);
        void onTimerUpdate(int remainingSeconds);
        void onPracticeStart();
        void onPracticePause();
        void onPracticeResume();
        void onPracticeFinish(Score score, int rank);
        void onStatsUpdate(int speed, double accuracy, int errors);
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
    }

    public void setCallback(PracticeCallback callback) {
        this.callback = callback;
    }

    public void generateNewText() {
        originalText = textUtil.generateRandomText(difficulty, textType, 500);
        userInput = "";
        totalCharsTyped = 0;
        correctCharsTyped = 0;
        errorCount = 0;
        
        if (callback != null) {
            callback.onTextGenerated(originalText);
            callback.onStatsUpdate(0, 1.0, 0);
        }
    }

    public void startPractice() {
        if (originalText == null || originalText.isEmpty()) {
            generateNewText();
        }
        
        isStarted = true;
        isPaused = false;
        isFinished = false;
        userInput = "";
        totalCharsTyped = 0;
        correctCharsTyped = 0;
        errorCount = 0;
        
        timerThread = new TimerThread(practiceDuration, this);
        timerThread.start();
        
        if (callback != null) {
            callback.onPracticeStart();
            callback.onStatsUpdate(0, 1.0, 0);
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
        
        int speed = calculateSpeed(elapsedSeconds);
        double accuracy = calculateAccuracy();
        
        Score score = new Score(speed, accuracy, elapsedSeconds, difficulty.name(), textType.name());
        scoreManager.addScore(score);
        
        int rank = scoreManager.getRank(score);
        
        if (callback != null) {
            callback.onPracticeFinish(score, rank);
        }
    }

    public void handleUserInput(String input) {
        if (!isStarted || isPaused || isFinished) {
            return;
        }
        
        if (!input.startsWith(userInput) && input.length() == userInput.length() + 1) {
            char newChar = input.charAt(input.length() - 1);
            char expectedChar = originalText.charAt(input.length() - 1);
            
            totalCharsTyped++;
            
            if (newChar == expectedChar) {
                correctCharsTyped++;
            } else {
                errorCount++;
            }
        }
        
        userInput = input;
        
        List<Integer> errorPositions = textUtil.getErrorPositions(originalText, userInput);
        
        int elapsedSeconds = practiceDuration - (timerThread != null ? timerThread.getRemainingSeconds() : practiceDuration);
        if (elapsedSeconds <= 0) {
            elapsedSeconds = 1;
        }
        
        int speed = calculateSpeed(elapsedSeconds);
        double accuracy = calculateAccuracy();
        
        if (callback != null) {
            callback.onInputUpdate(errorPositions);
            callback.onStatsUpdate(speed, accuracy, errorCount);
        }
    }

    private int calculateSpeed(int elapsedSeconds) {
        if (elapsedSeconds <= 0) {
            return 0;
        }
        double minutes = elapsedSeconds / 60.0;
        return (int) Math.round(totalCharsTyped / minutes);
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
}
