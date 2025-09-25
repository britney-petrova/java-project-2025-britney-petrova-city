package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

/**
 * First level of the game.
 * Defines the environment, enemies, coins, and player start/exit positions.
 */
public class Level1 extends GameLevel {

    /**
     * Populate the world with platforms, enemies, coins, and boundaries.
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
        FlyingEnemy flyingEnemy = new FlyingEnemy(this, flyingEnemyShape, -16, 10);
        flyingEnemy.setPosition(new Vec2(-16f, 2f));
        FlyingEnemyController controller = new FlyingEnemyController(flyingEnemy);
        this.addStepListener(controller); // allow controller to update position
        new javax.swing.Timer(50, e -> flyingEnemy.update()).start(); // periodic update
        addEnemy(flyingEnemy);

        // ground enemy
        Shape enemyShape = new BoxShape(1, 1.5f);
        GroundEnemy enemy = new GroundEnemy(this, enemyShape, -10, 10);
        enemy.setPosition(new Vec2(8, -10.5f));
        new javax.swing.Timer(50, e -> enemy.update()).start(); // periodic update
        addEnemy(enemy);

        // ground platform
        Shape groundShape = new PolygonShape(20.75f,-0.56f, -20.57f,-0.47f, -20.57f,-2.24f, 20.66f,-2.16f);
        Platform ground = new Platform(this, groundShape, 0f, -10.5f);
        ground.addImage(new BodyImage("data/ground.png", 23));

        // platforms
        Shape platformShape1 = new BoxShape(7, 0.5f);
        Platform platform1 = new Platform(this, platformShape1, -10, -6f);
        platform1.addImage(new BodyImage("data/grass2.png", 15));

        Shape platformShape2 = new BoxShape(2.5f, 0.3f);
        Platform platform2 = new Platform(this, platformShape2, 8f, -6.5f);
        platform2.addImage(new BodyImage("data/grass.png", 15));

        // coins
        Coin coin1 = new Coin(this);
        coin1.setPosition(new Vec2(8, -4.5f));
        Coin coin2 = new Coin(this);
        coin2.setPosition(new Vec2(-4, -3));

        // barriers
        createBoundaries(41, 26);
    }

    /**
     * Create boundary walls and ceiling to prevent the player from leaving the world.
     *
     * @param worldWidth  total width of the world
     * @param worldHeight total height of the world
     */
    private void createBoundaries(float worldWidth, float worldHeight) {
        float thickness = 0.5f; // thickness of walls and ceiling

        Shape leftWallShape = new BoxShape(thickness, worldHeight / 2);
        StaticBody leftWall = new StaticBody(this, leftWallShape);
        leftWall.setPosition(new Vec2(-worldWidth / 2, 0));

        Shape rightWallShape = new BoxShape(thickness, worldHeight / 2);
        StaticBody rightWall = new StaticBody(this, rightWallShape);
        rightWall.setPosition(new Vec2(worldWidth / 2, 0));

        Shape ceilingShape = new BoxShape(worldWidth / 2, thickness);
        StaticBody ceiling = new StaticBody(this, ceilingShape);
        ceiling.setPosition(new Vec2(0, worldHeight / 2));
    }

    /**
     * Defines the player’s starting position.
     *
     * @return the Vec2 position where the player starts
     */
    @Override
    public Vec2 startPosition() {
        return new Vec2(15, -5);
    }

    /**
     * Defines the player’s exit point to complete the level.
     *
     * @return the Vec2 position of the level exit
     */
    @Override
    public Vec2 exitPosition() {
        return new Vec2(-20, -5);
    }

    /**
     * Check if the level is complete.
     * Player must collect at least 2 coins and defeat all enemies.
     *
     * @return true if the level conditions are met
     */
    @Override
    public boolean isComplete() {
        return getPlayer().getCoinsCollected() >= 2 && allEnemiesDefeated();
    }
}
