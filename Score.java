import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Score implements Serializable, Comparable<Score> {
    private static final long serialVersionUID = 2L;
    
    private int speed;
    private int wpm;
    private double accuracy;
    private int duration;
    private Date date;
    private String difficulty;
    private String textType;
    
    private static final double EASY_WEIGHT = 0.8;
    private static final double MEDIUM_WEIGHT = 1.0;
    private static final double HARD_WEIGHT = 1.3;

    public Score(int speed, int wpm, double accuracy, int duration, String difficulty, String textType) {
        this.speed = speed;
        this.wpm = wpm;
        this.accuracy = accuracy;
        this.duration = duration;
        this.date = new Date();
        this.difficulty = difficulty;
        this.textType = textType;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public int getWpm() {
        return wpm;
    }

    public void setWpm(int wpm) {
        this.wpm = wpm;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(double accuracy) {
        this.accuracy = accuracy;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getTextType() {
        return textType;
    }

    public void setTextType(String textType) {
        this.textType = textType;
    }

    public double getWeightedSpeed() {
        double weight = getDifficultyWeight();
        return speed * weight;
    }

    public double getDifficultyWeight() {
        switch (difficulty.toUpperCase()) {
            case "EASY":
                return EASY_WEIGHT;
            case "HARD":
                return HARD_WEIGHT;
            case "MEDIUM":
            default:
                return MEDIUM_WEIGHT;
        }
    }

    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(date);
    }

    @Override
    public int compareTo(Score other) {
        double thisWeighted = this.getWeightedSpeed();
        double otherWeighted = other.getWeightedSpeed();
        
        if (Math.abs(thisWeighted - otherWeighted) > 0.001) {
            return Double.compare(otherWeighted, thisWeighted);
        }
        
        if (Math.abs(this.accuracy - other.accuracy) > 0.001) {
            return Double.compare(other.accuracy, this.accuracy);
        }
        
        return other.date.compareTo(this.date);
    }

    public int compareToSameDifficulty(Score other) {
        if (!this.difficulty.equalsIgnoreCase(other.difficulty)) {
            return this.difficulty.compareTo(other.difficulty);
        }
        
        if (this.speed != other.speed) {
            return other.speed - this.speed;
        }
        
        if (Math.abs(this.accuracy - other.accuracy) > 0.001) {
            return Double.compare(other.accuracy, this.accuracy);
        }
        
        return other.date.compareTo(this.date);
    }

    @Override
    public String toString() {
        return String.format("速度: %d字/分 (%d WPM), 正确率: %.1f%%, 时长: %d秒, 难度: %s, 日期: %s",
                speed, wpm, accuracy * 100, duration, difficulty, getFormattedDate());
    }
}
