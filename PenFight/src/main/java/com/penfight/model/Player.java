package com.penfight.model;

/** A player: identity + the pen this player shoots. */
public class Player {

    private final String name;
    private final PenColor color;
    private final Pen pen;

    public Player(String name, PenColor color, Pen pen) {
        this.name = name;
        this.color = color;
        this.pen = pen;
    }

    public String getName()    { return name; }
    public PenColor getColor() { return color; }
    public Pen getPen()        { return pen; }
}
