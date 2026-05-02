import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ScoreManager {
    private static final String SCORE_FILE = "typing_scores.dat";
    private List<Score> scores;
    private static ScoreManager instance;

    private ScoreManager() {
        scores = new ArrayList<>();
        loadScores();
    }

    public static synchronized ScoreManager getInstance() {
        if (instance == null) {
            instance = new ScoreManager();
        }
        return instance;
    }

    @SuppressWarnings("unchecked")
    private void loadScores() {
        File file = new File(SCORE_FILE);
        if (!file.exists()) {
            return;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            scores = (List<Score>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("加载成绩历史失败: " + e.getMessage());
            scores = new ArrayList<>();
        }
    }

    private void saveScores() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SCORE_FILE))) {
            oos.writeObject(scores);
        } catch (IOException e) {
            System.err.println("保存成绩失败: " + e.getMessage());
        }
    }

    public void addScore(Score score) {
        scores.add(score);
        saveScores();
    }

    public List<Score> getAllScores() {
        return new ArrayList<>(scores);
    }

    public List<Score> getSortedScores() {
        List<Score> sortedList = new ArrayList<>(scores);
        Collections.sort(sortedList);
        return sortedList;
    }

    public List<Score> getSortedScoresByDifficulty(String difficulty) {
        return scores.stream()
                .filter(s -> s.getDifficulty().equalsIgnoreCase(difficulty))
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Score> getTopScores(int n) {
        return getSortedScores().stream()
                .limit(n)
                .collect(Collectors.toList());
    }

    public List<Score> getTopScoresByDifficulty(int n, String difficulty) {
        return getSortedScoresByDifficulty(difficulty).stream()
                .limit(n)
                .collect(Collectors.toList());
    }

    public int getRank(Score score) {
        List<Score> sortedScores = getSortedScores();
        for (int i = 0; i < sortedScores.size(); i++) {
            Score s = sortedScores.get(i);
            if (s.getSpeed() < score.getSpeed()) {
                return i + 1;
            } else if (s.getSpeed() == score.getSpeed()) {
                if (s.getAccuracy() <= score.getAccuracy()) {
                    return i + 1;
                }
            }
        }
        return sortedScores.size() + 1;
    }

    public void clearAllScores() {
        scores.clear();
        saveScores();
    }

    public int getTotalSessions() {
        return scores.size();
    }

    public double getAverageSpeed() {
        if (scores.isEmpty()) {
            return 0.0;
        }
        return scores.stream()
                .mapToInt(Score::getSpeed)
                .average()
                .orElse(0.0);
    }

    public double getAverageAccuracy() {
        if (scores.isEmpty()) {
            return 0.0;
        }
        return scores.stream()
                .mapToDouble(Score::getAccuracy)
                .average()
                .orElse(0.0);
    }

    public int getBestSpeed() {
        if (scores.isEmpty()) {
            return 0;
        }
        return scores.stream()
                .mapToInt(Score::getSpeed)
                .max()
                .orElse(0);
    }

    public double getBestAccuracy() {
        if (scores.isEmpty()) {
            return 0.0;
        }
        return scores.stream()
                .mapToDouble(Score::getAccuracy)
                .max()
                .orElse(0.0);
    }
}
