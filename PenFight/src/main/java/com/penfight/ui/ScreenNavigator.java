package com.penfight.ui;

import javafx.scene.Scene;

/** Shows one View at a time inside the Scene. */
public class ScreenNavigator {

    private final Scene scene;
    private View current;

    public ScreenNavigator(Scene scene) {
        this.scene = scene;
    }

    public void show(View next) {
        if (current != null) {
            current.onHide();
        }
        current = next;
        scene.setRoot(next.getRoot());
        next.onShow();
    }
}
