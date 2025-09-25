package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;
import java.util.Random;

/**
 * FlyingEnemy is an enemy that floats, moves between two bounds,
 * takes damage from bullets, and respawns after colliding with the player.
 */
public class FlyingEnemy extends Enemy implements CollisionListener, StepListener {
    private static final float SPEED = 5.2f; // movement speed
    private boolean movingRight = true; // track direction
    private Random random = new Random(); // random number generator for positioning
    private FlyingEnemyController controller; // step listener controller
    private GameLevel level; // reference to the current game level

    // safe spawn margins
    private static final float SAFE_MARGIN = 3.0f; // ensures it doesn't spawn too close to walls
    private static final float MIN_Y = 2.0f; // above ground level
    private static final float MAX_Y = 4.0f; // below the ceiling

    // health-related fields
    private int health; // enemy's current health
    private StaticBody healthBarFg; // foreground (green) health bar
    private static final float HEALTH_BAR_WIDTH = 2.5f;
    private static final float HEALTH_BAR_HEIGHT = 0.3f;
    private static final int MAX_HEALTH = 60; // enemy's max health

    /**
     * Create a new FlyingEnemy.
     * @param level The current game level.
     * @param shape The physical shape of the enemy.
     * @param leftBound Left boundary for movement.
     * @param rightBound Right boundary for movement.
     */
    public FlyingEnemy(GameLevel level, Shape shape, float leftBound, float rightBound) {
        // call superclass (enemy) constructor
        super(level, shape, leftBound, rightBound);
        this.level = level; // assign world reference
        this.health = MAX_HEALTH; // start with full health

        // add enemy image
        addImage(new BodyImage("data/eyeball.png", 6));

        setGravityScale(0); // disable gravity for floating movement
        setPosition(new Vec2(randomX(), randomY())); // random initial position
        startWalking(SPEED); // start moving
        addCollisionListener(this); // listen for collisions

        // initialise controller
        controller = new FlyingEnemyController(this);
        level.addStepListener(controller); // add step listener

        // create health bar
        healthBarFg = new StaticBody(level);
        new SolidFixture(healthBarFg, new BoxShape(HEALTH_BAR_WIDTH / 2, HEALTH_BAR_HEIGHT / 2));
        healthBarFg.setFillColor(java.awt.Color.RED);

        level.addStepListener(this);
        updateHealthBar();
    }

    /**
     * Update the health bar size and position based on current health.
     */
    private void updateHealthBar() {
        Vec2 pos = getPosition();
        float healthRatio = (float) health / MAX_HEALTH;
        float newWidth = HEALTH_BAR_WIDTH * healthRatio;

        healthBarFg.destroy();
        healthBarFg = new StaticBody(getWorld());
        new SolidFixture(healthBarFg, new BoxShape(newWidth / 2, HEALTH_BAR_HEIGHT / 2));
        healthBarFg.setFillColor(java.awt.Color.RED);
        healthBarFg.setPosition(new Vec2(pos.x - (HEALTH_BAR_WIDTH - newWidth) / 2, pos.y + 2));
    }

    /**
     * Flip the enemy's image depending on the movement direction.
     * @param facingRight True if moving right, false if moving left.
     */
    private void setDirection(boolean facingRight) {
        removeAllImages(); // remove existing image
        if (facingRight) {
            addImage(new BodyImage("data/eyeball.png", 6)); // right-facing image
        } else {
            addImage(new BodyImage("data/eyeball_pos2.png", 6)); // left-facing image
        }
    }

    /**
     * Updates the enemy’s movement logic every game step.
     * Changes direction when reaching boundaries.
     */
    @Override
    public void update() {
        float x = getPosition().x; // get current x position

        // reverse direction if reaching movement bounds
        if (x >= rightBound) {
            movingRight = false; // switch direction
            startWalking(-SPEED); // move left
            setDirection(false); // update image
        } else if (x <= leftBound) {
            movingRight = true; // switch direction
            startWalking(SPEED); // move right
            setDirection(true); // update image
        }
    }

    /**
     * Handles collision events with players and bullets.
     * @param e The collision event.
     */
    @Override
    public void collide(CollisionEvent e) {
        // check if colliding with player
        if (e.getOtherBody() instanceof Player) {
            // get player reference
            Player player = (Player) e.getOtherBody();

            // knock-back effect
            Vec2 knockback = new Vec2(-5, 4); // define knock-back vector
            player.knockbackJump(knockback); // apply knock-back to player

            // reduce player health
            player.decreaseHealth(10); // decrease health by 10 (half heart)

            // respawn the flying enemy after collision
            respawn();
        }

        // check if colliding with a bullet
        if (e.getOtherBody() instanceof Bullet) {
            takeDamage(10); // lose 10 HP per bullet hit
            e.getOtherBody().destroy(); // destroy bullet upon impact
        }
    }

    /**
     * Reduce enemy's health by a given amount.
     * @param damage Amount of damage taken.
     */
    public void takeDamage(int damage) {
        health -= damage;
        if (health <= 0) {
            die(); // destroy enemy when health reaches zero
        }
        updateHealthBar();
    }

    /**
     * Handle enemy death: remove from world and level.
     */
    private void die() {
        healthBarFg.destroy();
        level.removeEnemy(this);
        this.destroy();
    }

    /**
     * Called before each physics step.
     * (Unused but required by StepListener interface)
     */
    @Override
    public void preStep(StepEvent stepEvent) {
    }

    /**
     * Called after each physics step.
     * Updates the health bar position and size.
     */
    @Override
    public void postStep(StepEvent stepEvent) {
        updateHealthBar();
    }

    /**
     * Respawn a new FlyingEnemy at a random location.
     */
    private void respawn() {
        int currentHealth = this.health;
        this.destroy(); // remove enemy
        healthBarFg.destroy(); // remove health bar

        // create a new flying enemy at a random position
        Shape flyingEnemyShape = new BoxShape(1, 1.5f); // define enemy shape
        // initialise enemy
        FlyingEnemy newEnemy = new FlyingEnemy(level, flyingEnemyShape, leftBound, rightBound);
        newEnemy.setPosition(new Vec2(randomX(), randomY())); // set new random position

        // restore the enemy's health
        newEnemy.setHealth(currentHealth); // restore previous health
        newEnemy.updateHealthBar(); // update health bar based on new health

        // start moving in a random direction
        newEnemy.startWalking(SPEED);
    }

    /**
     * Set enemy's current health manually.
     * @param health New health value.
     */
    public void setHealth(int health) {
        this.health = health;
    }

    /**
     * Generate a random safe x-coordinate within movement bounds.
     * @return Random x-position.
     */
    private float randomX() {
        float minX = Math.max(leftBound + SAFE_MARGIN, -16); // ensure within bounds
        float maxX = Math.min(rightBound - SAFE_MARGIN, 16); // ensure within bounds
        return minX + random.nextFloat() * (maxX - minX); // return random x
    }

    /**
     * Generate a random y-coordinate between allowed min and max.
     * @return Random y-position.
     */
    private float randomY() {
        return MIN_Y + random.nextFloat() * (MAX_Y - MIN_Y); // return random y
    }
}