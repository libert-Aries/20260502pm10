public class TimerThread extends Thread {
    private final int durationSeconds;
    private volatile int remainingSeconds;
    private volatile boolean running;
    private volatile boolean paused;
    private volatile TimerCallback callback;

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
        this.setName("TypingTimerThread");
    }

    @Override
    public void run() {
        synchronized (this) {
            running = true;
        }
        
        while (isRunning() && remainingSeconds > 0) {
            try {
                if (!isPaused()) {
                    TimerCallback cb = this.callback;
                    if (cb != null) {
                        cb.onTick(remainingSeconds);
                    }
                    
                    Thread.sleep(1000);
                    remainingSeconds--;
                } else {
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                System.err.println("计时线程被中断: " + e.getMessage());
                synchronized (this) {
                    running = false;
                }
                Thread.currentThread().interrupt();
                return;
            }
        }
        
        if (remainingSeconds <= 0) {
            TimerCallback cb = this.callback;
            if (cb != null) {
                cb.onFinish();
            }
        }
        
        synchronized (this) {
            running = false;
        }
    }

    public synchronized void pauseTimer() {
        paused = true;
    }

    public synchronized void resumeTimer() {
        paused = false;
    }

    public synchronized void stopTimer() {
        running = false;
        paused = false;
        this.interrupt();
    }

    public synchronized void resetTimer() {
        remainingSeconds = durationSeconds;
        running = false;
        paused = false;
    }

    public synchronized void setCallback(TimerCallback callback) {
        this.callback = callback;
    }

    public synchronized int getRemainingSeconds() {
        return remainingSeconds;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public synchronized boolean isRunning() {
        return running;
    }

    public synchronized boolean isPaused() {
        return paused;
    }

    public String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
