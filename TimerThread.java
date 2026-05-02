public class TimerThread extends Thread {
    private int durationSeconds;
    private int remainingSeconds;
    private boolean running;
    private boolean paused;
    private TimerCallback callback;

    public interface TimerCallback {
        void onTick(int remainingSeconds);
        void onFinish();
    }

    public TimerThread(int durationSeconds, TimerCallback callback) {
        this.durationSeconds = durationSeconds;
        this.remainingSeconds = durationSeconds;
        this.callback = callback;
        this.running = false;
        this.paused = false;
    }

    @Override
    public void run() {
        running = true;
        
        while (running && remainingSeconds > 0) {
            try {
                if (!paused) {
                    if (callback != null) {
                        callback.onTick(remainingSeconds);
                    }
                    
                    Thread.sleep(1000);
                    remainingSeconds--;
                } else {
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                System.err.println("计时线程被中断: " + e.getMessage());
                running = false;
                Thread.currentThread().interrupt();
            }
        }
        
        if (remainingSeconds <= 0 && callback != null) {
            callback.onFinish();
        }
        
        running = false;
    }

    public void pauseTimer() {
        paused = true;
    }

    public void resumeTimer() {
        paused = false;
    }

    public void stopTimer() {
        running = false;
        paused = false;
    }

    public void resetTimer() {
        remainingSeconds = durationSeconds;
        running = false;
        paused = false;
    }

    public void setDuration(int seconds) {
        this.durationSeconds = seconds;
        this.remainingSeconds = seconds;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isPaused() {
        return paused;
    }

    public String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
