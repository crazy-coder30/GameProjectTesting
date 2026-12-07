package com.penfight.ui;

import javafx.scene.Parent;

/** A screen of the game. Each screen builds its own scene graph. */
public interface View {

    Parent getRoot();

    /** Called after the screen became visible. */
    default void onShow() { }

    /** Called just before another screen replaces this one. */
    default void onHide() { }
}
