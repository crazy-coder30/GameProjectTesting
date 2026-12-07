package com.penfight.core;

import javafx.animation.AnimationTimer;
import java.util.function.DoubleConsumer;

/**
 * Wraps exactly ONE AnimationTimer. Calls the frame callback with the time
 * since the last frame (seconds). Stopping resets everything, so a new match
 * never inherits a stale timer.
 */
public class GameLoop {

    private static final double MAX_DELTA_SECONDS = 0.05;

    private final AnimationTimer timer;
    private long lastNanos;
    private boolean running;

    public GameLoop(DoubleConsumer onFrame) {
        this.timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0) {
                    lastNanos = now;
                    return;
                }
                double delta = Math.min((now - lastNanos) / 1_000_000_000.0, MAX_DELTA_SECONDS);
                lastNanos = now;
                onFrame.accept(delta);
            }
        };
    }

    public void start() {
        if (!running) {
            running = true;
            lastNanos = 0;
            timer.start();
        }
    }

    public void stop() {
        if (running) {
            running = false;
            timer.stop();
            lastNanos = 0;
        }
    }

    public boolean isRunning() { return running; }
}
