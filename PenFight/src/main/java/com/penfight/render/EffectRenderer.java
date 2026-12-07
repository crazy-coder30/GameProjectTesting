package com.penfight.render;

import com.penfight.core.GameEngine;
import com.penfight.effect.EffectManager;
import javafx.scene.canvas.GraphicsContext;

/** Draws all running visual effects on top of the pens. */
public class EffectRenderer extends Renderer {

    private final EffectManager effects;

    public EffectRenderer(EffectManager effects) {
        this.effects = effects;
    }

    @Override
    public void render(GraphicsContext gc, GameEngine engine) {
        effects.render(gc);
    }
}
