package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;
import city.cs.engine.World;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract class representing a generic game level.
 * Handles shared functionality between levels such as player and enemy management.
 */
public abstract class GameLevel extends World {
    protected Player player;
    protected GameView view;
    protected List<Body> enemies = new ArrayList<>(); // track all enemy bodies

    /**
     * Create a new GameLevel (calls World constructor).
     */
    public GameLevel() {
        super();
    }

    /**
     * Populate the level with platforms, enemies, collectibles, etc.
     */
    public abstract void populate();

    /**
     * Get the starting position for the player.
     * @return Vec2 start position
     */
    public abstract Vec2 startPosition();

    /**
     * Get the exit position to finish the level.
     * @return Vec2 exit position
     */
    public abstract Vec2 exitPosition();

    /**
     * Check if the level's objective is complete.
     * @return true if complete
     */
    public abstract boolean isComplete();

    /**
     * Get the player character in the current level.
     * @return the Player instance
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Add an enemy to the tracking list.
     * @param enemy the enemy body to add
     */
    public void addEnemy(Body enemy) {
        enemies.add(enemy);
    }

    /**
     * Remove an enemy from the tracking list.
     * @param enemy the enemy body to remove
     */
    public void removeEnemy(Body enemy) {
        enemies.remove(enemy);
    }

    /**
     * Check if all enemies have been defeated.
     * @return true if no enemies remain
     */
    public boolean allEnemiesDefeated() {
        return enemies.isEmpty();
    }

    /**
     * Set the player for the level and hook it to the view if available.
     * @param player the player character
     */
    public void setPlayer(Player player) {
        this.player = player;

        if (view != null) {
            // if view already set, link player to it
            player.setGameView(view);
            player.addCollisionListener(player); // listen for collisions
        }
    }

    /**
     * Set the view (visual display) for the level and hook it to the player if available.
     * @param view the game view
     */
    public void setView(GameView view) {
        this.view = view;

        // if player already exists, hook it up too
        if (player != null) {
            player.setGameView(view);
            player.addCollisionListener(player);
        }
    }
}
