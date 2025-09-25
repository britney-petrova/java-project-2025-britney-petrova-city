package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

/**
 * Handles collision events between the player and enemies.
 */
public class PlayerEnemyCollision implements CollisionListener {
    private Player player; // reference player

    /**
     * Create a new PlayerEnemyCollision listener.
     *
     * @param player the player involved in collisions
     */
    public PlayerEnemyCollision(Player player) {
        this.player = player; // assign reference to player
    }

    /**
     * Called whenever a collision occurs.
     *
     * @param e the collision event
     */
    @Override
    public void collide(CollisionEvent e) {
        if (e.getReportingBody() instanceof Player && e.getOtherBody() instanceof Enemy) {
            Player player = (Player) e.getReportingBody();
            Enemy enemy = (Enemy) e.getOtherBody();

            // calculate knock-back direction based on relative positions
            float knockbackX = player.getPosition().x < enemy.getPosition().x ? -5 : 5;
            Vec2 knockback = new Vec2(knockbackX, 4);

            // apply knock-back and reduce player health
            player.knockbackJump(knockback);
            player.decreaseHealth(10);
        }
    }
}
