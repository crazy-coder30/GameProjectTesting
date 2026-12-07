package com.penfight.core;

import com.penfight.model.PenColor;
import com.penfight.model.PlayerProfile;

/** All options chosen by the players before and between matches. */
public class GameSettings {

    public static final int MIN_MINUTES = 3;
    public static final int MAX_MINUTES = 15;

    private int durationMinutes = 5;
    private boolean soundOn = true;
    private boolean musicOn = true;
    private double volume = 0.7;
    private PlayerProfile player1 = new PlayerProfile("Player 1", PenColor.BLUE);
    private PlayerProfile player2 = new PlayerProfile("Player 2", PenColor.RED);

    public int getDurationMinutes() { return durationMinutes; }

    public void setDurationMinutes(int minutes) {
        if (minutes < MIN_MINUTES || minutes > MAX_MINUTES) {
            throw new IllegalArgumentException("Duration must be " + MIN_MINUTES + "-" + MAX_MINUTES + " minutes");
        }
        this.durationMinutes = minutes;
    }

    public boolean isSoundOn()  { return soundOn; }
    public boolean isMusicOn()  { return musicOn; }
    public double getVolume()   { return volume; }

    public void setSoundOn(boolean soundOn) { this.soundOn = soundOn; }
    public void setMusicOn(boolean musicOn) { this.musicOn = musicOn; }
    public void setVolume(double volume)    { this.volume = Math.max(0, Math.min(1, volume)); }

    public PlayerProfile getPlayer1() { return player1; }
    public PlayerProfile getPlayer2() { return player2; }

    public void setPlayers(PlayerProfile first, PlayerProfile second) {
        if (first.color() == second.color()) {
            throw new IllegalArgumentException("Both players cannot use the same pen colour");
        }
        this.player1 = first;
        this.player2 = second;
    }
}
