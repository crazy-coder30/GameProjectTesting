package com.penfight.model;

/** The six selectable pen colours (no JavaFX dependency: the view converts). */
public enum PenColor {
    BLUE("#2F6FDE"), RED("#D93636"), GREEN("#2E9E4F"),
    YELLOW("#E8C21A"), PURPLE("#8A4FD6"), ORANGE("#F08A1C");

    private final String hex;

    PenColor(String hex) { this.hex = hex; }

    public String getHex() { return hex; }
}
