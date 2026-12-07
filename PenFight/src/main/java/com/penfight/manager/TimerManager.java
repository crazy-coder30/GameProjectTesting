package com.penfight.manager;

import com.penfight.core.GameSettings;

/** Match countdown. Only counts while running, so pause simply stops it. */
public class TimerManager {

    private double remainingSeconds;
    private boolean running;

    public void configure(int minutes) {
        if (minutes < GameSettings.MIN_MINUTES || minutes > GameSettings.MAX_MINUTES) {
            throw new IllegalArgumentException("Duration must be "
                    + GameSettings.MIN_MINUTES + "-" + GameSettings.MAX_MINUTES + " minutes");
        }
        remainingSeconds = minutes * 60.0;
        running = false;
    }

    public void start() { running = true; }
    public void stop()  { running = false; }

    public void tick(double deltaSeconds) {
        if (running) {
            remainingSeconds = Math.max(0, remainingSeconds - deltaSeconds);
        }
    }

    public boolean isRunning()           { return running; }
    public boolean isFinished()          { return remainingSeconds <= 0; }
    public double getRemainingSeconds()  { return remainingSeconds; }

    /** mm:ss text for the HUD. */
    public String format() {
        int total = (int) Math.ceil(remainingSeconds);
        return String.format("%02d:%02d", total / 60, total % 60);
    }
}
