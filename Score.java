import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Score implements Serializable, Comparable<Score> {
    private static final long serialVersionUID = 1L;
    
    private int speed;
    private double accuracy;
    private int duration;
    private Date date;
    private String difficulty;
    private String textType;

    public Score(int speed, double accuracy, int duration, String difficulty, String textType) {
        this.speed = speed;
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

    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(date);
    }

    @Override
    public int compareTo(Score other) {
        if (this.speed != other.speed) {
            return other.speed - this.speed;
        }
        return Double.compare(other.accuracy, this.accuracy);
    }

    @Override
    public String toString() {
        return String.format("速度: %d字/分, 正确率: %.1f%%, 时长: %d秒, 难度: %s, 日期: %s",
                speed, accuracy * 100, duration, difficulty, getFormattedDate());
    }
}
