package com.penfight.input.mouse;

import com.penfight.core.GameEngine;
import com.penfight.model.Vector2D;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/**
 * Handles mouse click, drag and release on the game canvas.
 * It only converts screen coordinates to table coordinates and forwards
 * them to the engine; the engine decides whether the click is allowed
 * (right player, right phase). Press on any part of the active pen, drag
 * BACKWARD, release to shoot. Right click cancels the aim.
 */
public class MouseController {

    private final Canvas canvas;
    private final GameEngine engine;
    private final double margin;

    public MouseController(Canvas canvas, GameEngine engine, double tableMargin) {
        this.canvas = canvas;
        this.engine = engine;
        this.margin = tableMargin;
    }

    /** Starts listening. */
    public void attach() {
        canvas.setOnMousePressed(this::onPressed);
        canvas.setOnMouseDragged(this::onDragged);
        canvas.setOnMouseReleased(this::onReleased);
        canvas.setOnMouseMoved(this::onMoved);
    }

    /** Stops listening and cancels any drag (no leftovers from a finished match). */
    public void detach() {
        canvas.setOnMousePressed(null);
        canvas.setOnMouseDragged(null);
        canvas.setOnMouseReleased(null);
        canvas.setOnMouseMoved(null);
        canvas.setCursor(Cursor.DEFAULT);
        engine.cancelAim();
    }

    private Vector2D toTable(MouseEvent event) {
        // getX/getY are in canvas coordinates, which already include the window scaling
        return new Vector2D(event.getX() - margin, event.getY() - margin);
    }

    private void onPressed(MouseEvent event) {
        if (event.getButton() == MouseButton.SECONDARY) {
            engine.cancelAim();
            updateCursor(event);
            return;
        }
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        if (engine.beginAim(toTable(event))) {
            canvas.setCursor(Cursor.CLOSED_HAND);
        }
    }

    private void onDragged(MouseEvent event) {
        if (engine.getAim().isActive()) {
            engine.updateAim(toTable(event));
        }
    }

    private void onReleased(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY) {
            engine.releaseAim();
        }
        updateCursor(event);
    }

    private void onMoved(MouseEvent event) {
        updateCursor(event);
    }

    private void updateCursor(MouseEvent event) {
        canvas.setCursor(engine.canGrab(toTable(event)) ? Cursor.OPEN_HAND : Cursor.DEFAULT);
    }
}
