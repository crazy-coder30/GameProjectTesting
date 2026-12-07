package com.penfight.controller;

import com.penfight.core.Game;
import com.penfight.core.GameSettings;
import com.penfight.model.PenColor;
import com.penfight.model.PlayerProfile;

/**
 * Receives button clicks and key shortcuts from the views and tells the
 * Game what to do. Views never touch the Game directly.
 */
public class GameController {

    private static final int MAX_NAME_LENGTH = 12;

    private final Game game;

    public GameController(Game game) {
        this.game = game;
    }

    public GameSettings getSettings() { return game.getSettings(); }

    // ----- menus -----
    public void onPlay()               { game.showPlayerSetup(); }
    public void onHowToPlay()          { game.showHowToPlay(); }
    public void onSettings()           { game.showSettings(); }
    public void onExit()               { game.exit(); }
    public void onBackToMenu()         { game.showMainMenu(); }
    public void onBackToPlayerSetup()  { game.showPlayerSetup(); }
    public void onSettingsChanged()    { game.applySoundSettings(); }

    // ----- setup -----
    public void onPlayersConfirmed(String name1, PenColor color1, String name2, PenColor color2) {
        game.getSettings().setPlayers(
                new PlayerProfile(cleanName(name1, "Player 1"), color1),
                new PlayerProfile(cleanName(name2, "Player 2"), color2));
        game.showGameSetup();
    }

    public void onStartMatch(int minutes) {
        game.getSettings().setDurationMinutes(minutes);
        game.startMatch();
    }

    // ----- during and after a match -----
    public void onPause()        { game.pauseMatch(); }
    public void onResume()       { game.resumeMatch(); }
    public void onTogglePause()  { game.togglePause(); }
    public void onRestart()      { game.startMatch(); }
    public void onRematch()      { game.startMatch(); }
    public void onMainMenu()     { game.showMainMenu(); }

    private static String cleanName(String raw, String fallback) {
        String name = raw == null ? "" : raw.trim();
        if (name.isEmpty()) {
            return fallback;
        }
        return name.length() > MAX_NAME_LENGTH ? name.substring(0, MAX_NAME_LENGTH) : name;
    }
}
