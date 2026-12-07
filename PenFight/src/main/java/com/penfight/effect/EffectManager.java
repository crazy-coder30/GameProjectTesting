package com.penfight.effect;

import com.penfight.core.GameEventListener;
import com.penfight.core.Updatable;
import com.penfight.model.Pen;
import com.penfight.model.Player;
import com.penfight.model.Vector2D;
import com.penfight.physics.Shot;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * Owns all running effects. It listens to game events (Observer pattern),
 * creates the matching effect, updates them and removes finished ones.
 */
public class EffectManager implements GameEventListener, Updatable {

    private final List<Effect> effects = new ArrayList<>();

    @Override
    public void onShot(Player player, Shot shot) {
        Pen pen = player.getPen();
        effects.add(new ShotEffect(pen.getPosition(), shot.direction().angle(), shot.power(), colorOf(player)));
    }

    @Override
    public void onCollision(Player first, Player second, Vector2D point, double impactSpeed) {
        effects.add(new CollisionEffect(point));
    }

    @Override
    public void onPenOut(Player player, Vector2D exitPosition) {
        effects.add(new FloatingTextEffect(clampForText(exitPosition), "-1", Color.web("#ff5a4d")));
        effects.add(new RespawnEffect(player.getPen().getSpawnPoint(), colorOf(player)));
    }

    @Override
    public void onTurnTimeout(Player player) {
        effects.add(new FloatingTextEffect(clampForText(player.getPen().getPosition()),
                "TIME UP", Color.web("#ffb24d")));
    }

    @Override
    public void update(double deltaSeconds) {
        for (Effect effect : effects) {
            effect.update(deltaSeconds);                 // polymorphism
        }
        effects.removeIf(Effect::isFinished);
    }

    public void render(GraphicsContext gc) {
        for (Effect effect : effects) {
            effect.render(gc);                           // polymorphism
        }
    }

    public void clear() { effects.clear(); }

    private static Color colorOf(Player player) {
        return Color.web(player.getColor().getHex());
    }

    /** Keeps floating text visible even when the pen left far outside. */
    private static Vector2D clampForText(Vector2D point) {
        double x = Math.max(80, Math.min(920, point.getX()));
        double y = Math.max(80, Math.min(500, point.getY()));
        return new Vector2D(x, y);
    }
}
