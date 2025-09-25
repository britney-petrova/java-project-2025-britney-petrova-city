package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

/**
 * Second level of the game.
 * Introduces more coins and slightly harder platforming.
 */
public class Level2 extends GameLevel {

    /**
     * Populate the world with platforms, enemies, coins, and barriers.
     */
    @Override
    public void populate() {
        // make a player character
        Shape playerShape = new BoxShape(1, 2);
        player = new Player(this, playerShape);
        player.setPosition(new Vec2(15, -5));
        // player.setAlwaysOutline(true);

        // flying enemy
        Shape flyingEnemyShape = new BoxShape(1, 0.8f);
        FlyingEnemy flyingEnemy = new FlyingEnemy(this, flyingEnemyShape, -16, 16);
        flyingEnemy.setPosition(new Vec2(-16f, 2f));
        FlyingEnemyController controller = new FlyingEnemyController(flyingEnemy);
        this.addStepListener(controller);
        new javax.swing.Timer(50, e -> flyingEnemy.update()).start();
        addEnemy(flyingEnemy);

        // ground enemy
        Shape enemyShape = new BoxShape(1, 1.5f);
        GroundEnemy enemy = new GroundEnemy(this, enemyShape, -15, -2);
        enemy.setPosition(new Vec2(4, -10.5f));
        new javax.swing.Timer(50, e -> enemy.update()).start();
        addEnemy(enemy);

        // ground platform
        Shape groundShape = new PolygonShape(20.75f,-0.56f, -20.57f,-0.47f, -20.57f,-2.24f, 20.66f,-2.16f);
        Platform ground = new Platform(this, groundShape, 0f, -10.5f);
        ground.addImage(new BodyImage("data/ground.png", 23));

        // platforms
        Shape platformShape1 = new BoxShape(7, 0.5f);
        Platform platform1 = new Platform(this, platformShape1, -7, -4f);
        platform1.addImage(new BodyImage("data/grass2.png", 15));

        Shape platformShape2 = new BoxShape(2.5f, 0.3f);
        Platform platform2 = new Platform(this, platformShape2, 8f, -7f);
        platform2.addImage(new BodyImage("data/grass.png", 15));

        // coins
        Coin coin1 = new Coin(this);
        coin1.setPosition(new Vec2(8, -5.5f));
        Coin coin2 = new Coin(this);
        coin2.setPosition(new Vec2(-1, -2));
        Coin coin3 = new Coin(this);
        coin3.setPosition(new Vec2(-7, -2));
        Coin coin4 = new Coin(this);
        coin4.setPosition(new Vec2(-13, -2));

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
        return new Vec2(-20, -5);
    }

    /**
     * Check if the level is complete.
     * Requires collecting at least 4 coins and defeating all enemies.
     *
     * @return true if the level is complete
     */
    @Override
    public boolean isComplete() {
        return getPlayer().getCoinsCollected() >= 4 && allEnemiesDefeated();
    }
}
