package com.penfight.render;

import com.penfight.core.GameEngine;
import javafx.scene.canvas.GraphicsContext;

/**
 * Abstract renderer: each subclass draws one layer of the match.
 * Renderers only READ the engine; they never change game state.
 */
public abstract class Renderer {

    public abstract void render(GraphicsContext gc, GameEngine engine);
}
