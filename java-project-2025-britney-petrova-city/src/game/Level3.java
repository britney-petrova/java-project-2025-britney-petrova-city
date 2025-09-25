package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

/**
 * Third level of the game.
 * Features smaller platforms, vertical climbing, and many coins to collect.
 */
public class Level3 extends GameLevel {

    /**
     * Populate the world with platforms, enemies, coins, and barriers.
     */
    @Override
    public void populate() {
        // make a player character
        Shape playerShape = new BoxShape(1, 2);
        player = new Player(this, playerShape);
        player.setPosition(new Vec2(15, -5));

        // flying enemy
        Shape flyingEnemyShape = new BoxShape(1, 0.8f);
        FlyingEnemy flyingEnemy = new FlyingEnemy(this, flyingEnemyShape, -15, 3);
        flyingEnemy.setPosition(new Vec2(-20f, 5f));
        FlyingEnemyController controller = new FlyingEnemyController(flyingEnemy);
        this.addStepListener(controller);
        new javax.swing.Timer(50, e -> flyingEnemy.update()).start();
        addEnemy(flyingEnemy);

        // ground enemy
        Shape enemyShape = new BoxShape(1, 1.5f);
        GroundEnemy enemy = new GroundEnemy(this, enemyShape, 2, 10);
        enemy.setPosition(new Vec2(4, -10.5f));
        new javax.swing.Timer(50, e -> enemy.update()).start();
        addEnemy(enemy);

        // ground platform
        Shape groundShape = new PolygonShape(20.75f,-0.56f, -20.57f,-0.47f, -20.57f,-2.24f, 20.66f,-2.16f);
        Platform ground = new Platform(this, groundShape, 0f, -10.5f);
        ground.addImage(new BodyImage("data/ground.png", 23));

        // smaller and spaced out platforms
        for (int i = 0; i < 4; i++) {
            float x = i * 6 - 12; // 6 units apart
            float y = i * 3 - 7;  // 3 units apart vertically
            Platform step = new Platform(this, new BoxShape(1.5f, 0.3f), x, y);
            step.addImage(new BodyImage("data/grass.png", 10)); // adjust image scaling

            // put a coin on each platform
            Coin coin = new Coin(this);
            coin.setPosition(new Vec2(x, y + 1)); // slightly above platform
        }

        // barriers
        createBoundaries(41, 26);
    }

    /**
     * Create boundary walls and ceiling to keep player inside the world.
     *
     * @param w total width of the world
     * @param h total height of the world
     */
    private void createBoundaries(float w, float h) {
        float t = 0.5f;

        // left wall
        new StaticBody(this, new BoxShape(t, h / 2)).setPosition(new Vec2(-w / 2, 0));
        // right wall
        new StaticBody(this, new BoxShape(t, h / 2)).setPosition(new Vec2(w / 2, 0));
        // ceiling
        new StaticBody(this, new BoxShape(w / 2, t)).setPosition(new Vec2(0, h / 2));
    }

    /**
     * Defines the player’s starting position.
     *
     * @return the Vec2 starting position
     */
    @Override
    public Vec2 startPosition() {
        return new Vec2(15, -5);
    }

    /**
     * Defines the exit point to complete the level.
     *
     * @return the Vec2 exit position
     */
    @Override
    public Vec2 exitPosition() {
        return new Vec2(-24, -5);
    }

    /**
     * Check if the level is complete.
     * Requires collecting at least 12 coins and defeating all enemies.
     *
     * @return true if the level is complete
     */
    @Override
    public boolean isComplete() {
        return getPlayer().getCoinsCollected() >= 12 && allEnemiesDefeated();
    }
}
