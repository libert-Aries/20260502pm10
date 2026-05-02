import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ScoreManager {
    private static final String SCORE_FILE = "typing_scores.dat";
    private final List<Score> scores;
    private static ScoreManager instance;
    private final Object lock = new Object();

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
        
        synchronized (lock) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                Object obj = ois.readObject();
                if (obj instanceof List) {
                    scores.clear();
                    scores.addAll((List<Score>) obj);
                }
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("加载成绩历史失败: " + e.getMessage());
                scores.clear();
            }
        }
    }

    private void saveScores() {
        synchronized (lock) {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SCORE_FILE))) {
                oos.writeObject(new ArrayList<>(scores));
            } catch (IOException e) {
                System.err.println("保存成绩失败: " + e.getMessage());
            }
        }
    }

    public void addScore(Score score) {
        synchronized (lock) {
            scores.add(score);
            saveScores();
        }
    }

    public List<Score> getAllScores() {
        synchronized (lock) {
            return new ArrayList<>(scores);
        }
    }

    public List<Score> getSortedScores() {
        synchronized (lock) {
            List<Score> sortedList = new ArrayList<>(scores);
            Collections.sort(sortedList);
            return sortedList;
        }
    }

    public List<Score> getSortedScoresByDifficulty(String difficulty) {
        synchronized (lock) {
            return scores.stream()
                    .filter(s -> s.getDifficulty().equalsIgnoreCase(difficulty))
                    .sorted((s1, s2) -> {
                        if (s1.getSpeed() != s2.getSpeed()) {
                            return s2.getSpeed() - s1.getSpeed();
                        }
                        return Double.compare(s2.getAccuracy(), s1.getAccuracy());
                    })
                    .collect(Collectors.toList());
        }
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
        return getRank(score, null);
    }

    public int getRank(Score score, String difficultyFilter) {
        List<Score> sortedScores;
        
        if (difficultyFilter != null && !difficultyFilter.isEmpty()) {
            sortedScores = getSortedScoresByDifficulty(difficultyFilter);
        } else {
            sortedScores = getSortedScores();
        }
        
        for (int i = 0; i < sortedScores.size(); i++) {
            Score s = sortedScores.get(i);
            if (difficultyFilter != null && !difficultyFilter.isEmpty()) {
                if (s.getSpeed() < score.getSpeed()) {
                    return i + 1;
                } else if (s.getSpeed() == score.getSpeed()) {
                    if (s.getAccuracy() <= score.getAccuracy()) {
                        return i + 1;
                    }
                }
            } else {
                double thisWeighted = score.getWeightedSpeed();
                double otherWeighted = s.getWeightedSpeed();
                
                if (otherWeighted < thisWeighted) {
                    return i + 1;
                } else if (Math.abs(otherWeighted - thisWeighted) < 0.001) {
                    if (s.getAccuracy() <= score.getAccuracy()) {
                        return i + 1;
                    }
                }
            }
        }
        return sortedScores.size() + 1;
    }

    public void clearAllScores() {
        synchronized (lock) {
            scores.clear();
            saveScores();
        }
    }

    public int getTotalSessions() {
        synchronized (lock) {
            return scores.size();
        }
    }

    public int getTotalSessionsByDifficulty(String difficulty) {
        synchronized (lock) {
            return (int) scores.stream()
                    .filter(s -> s.getDifficulty().equalsIgnoreCase(difficulty))
                    .count();
        }
    }

    public double getAverageSpeed() {
        synchronized (lock) {
            if (scores.isEmpty()) {
                return 0.0;
            }
            return scores.stream()
                    .mapToInt(Score::getSpeed)
                    .average()
                    .orElse(0.0);
        }
    }

    public double getAverageSpeedByDifficulty(String difficulty) {
        synchronized (lock) {
            List<Score> filtered = scores.stream()
                    .filter(s -> s.getDifficulty().equalsIgnoreCase(difficulty))
                    .collect(Collectors.toList());
            
            if (filtered.isEmpty()) {
                return 0.0;
            }
            return filtered.stream()
                    .mapToInt(Score::getSpeed)
                    .average()
                    .orElse(0.0);
        }
    }

    public double getAverageAccuracy() {
        synchronized (lock) {
            if (scores.isEmpty()) {
                return 0.0;
            }
            return scores.stream()
                    .mapToDouble(Score::getAccuracy)
                    .average()
                    .orElse(0.0);
        }
    }

    public double getAverageAccuracyByDifficulty(String difficulty) {
        synchronized (lock) {
            List<Score> filtered = scores.stream()
                    .filter(s -> s.getDifficulty().equalsIgnoreCase(difficulty))
                    .collect(Collectors.toList());
            
            if (filtered.isEmpty()) {
                return 0.0;
            }
            return filtered.stream()
                    .mapToDouble(Score::getAccuracy)
                    .average()
                    .orElse(0.0);
        }
    }

    public int getBestSpeed() {
        synchronized (lock) {
            if (scores.isEmpty()) {
                return 0;
            }
            return scores.stream()
                    .mapToInt(Score::getSpeed)
                    .max()
                    .orElse(0);
        }
    }

    public int getBestSpeedByDifficulty(String difficulty) {
        synchronized (lock) {
            List<Score> filtered = scores.stream()
                    .filter(s -> s.getDifficulty().equalsIgnoreCase(difficulty))
                    .collect(Collectors.toList());
            
            if (filtered.isEmpty()) {
                return 0;
            }
            return filtered.stream()
                    .mapToInt(Score::getSpeed)
                    .max()
                    .orElse(0);
        }
    }

    public double getBestAccuracy() {
        synchronized (lock) {
            if (scores.isEmpty()) {
                return 0.0;
            }
            return scores.stream()
                    .mapToDouble(Score::getAccuracy)
                    .max()
                    .orElse(0.0);
        }
    }

    public double getBestAccuracyByDifficulty(String difficulty) {
        synchronized (lock) {
            List<Score> filtered = scores.stream()
                    .filter(s -> s.getDifficulty().equalsIgnoreCase(difficulty))
                    .collect(Collectors.toList());
            
            if (filtered.isEmpty()) {
                return 0.0;
            }
            return filtered.stream()
                    .mapToDouble(Score::getAccuracy)
                    .max()
                    .orElse(0.0);
        }
    }

    public int getBestWpm() {
        synchronized (lock) {
            if (scores.isEmpty()) {
                return 0;
            }
            return scores.stream()
                    .mapToInt(Score::getWpm)
                    .max()
                    .orElse(0);
        }
    }

    public int getBestWpmByDifficulty(String difficulty) {
        synchronized (lock) {
            List<Score> filtered = scores.stream()
                    .filter(s -> s.getDifficulty().equalsIgnoreCase(difficulty))
                    .collect(Collectors.toList());
            
            if (filtered.isEmpty()) {
                return 0;
            }
            return filtered.stream()
                    .mapToInt(Score::getWpm)
                    .max()
                    .orElse(0);
        }
    }
}
