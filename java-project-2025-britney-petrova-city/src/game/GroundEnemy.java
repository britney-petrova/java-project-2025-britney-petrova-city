package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

/**
 * A ground-based enemy that moves back and forth within defined bounds.
 * Handles health tracking, collisions with bullets, and simple AI movement.
 */
public class GroundEnemy extends Enemy implements CollisionListener, StepListener {
    private static final float SPEED = 3f; // movement speed
    private static final int MAX_HEALTH = 30; // enemy's max health
    private boolean movingRight = true; // track movement direction

    private int health; // enemy's current health
    private StaticBody healthBarFg;  // foreground (green) health bar
    private static final float HEALTH_BAR_WIDTH = 2.5f;
    private static final float HEALTH_BAR_HEIGHT = 0.3f;

    private GameLevel level;

    /**
     * Constructor to initialize a ground enemy with given bounds and shape.
     *
     * @param level The game level the enemy belongs to
     * @param shape The physical shape of the enemy
     * @param leftBound Leftmost x-coordinate enemy can walk to
     * @param rightBound Rightmost x-coordinate enemy can walk to
     */
    public GroundEnemy(GameLevel level, Shape shape, float leftBound, float rightBound) {
        super(level, shape, leftBound, rightBound); // call superclass (enemy) constructor
        this.level = level; // save reference

        this.health = MAX_HEALTH; // start with full health
        addImage(new BodyImage("data/goblin.png", 6)); // set initial image of the enemy

        // start moving in one direction
        startWalking(SPEED);

        // listen for collisions
        addCollisionListener(this);

        // create health bar
        healthBarFg = new StaticBody(level);
        new SolidFixture(healthBarFg, new BoxShape(HEALTH_BAR_WIDTH / 2, HEALTH_BAR_HEIGHT / 2));
        healthBarFg.setFillColor(java.awt.Color.RED);

        level.addStepListener(this); // step updates via level
        updateHealthBar();
    }

    /**
     * Update the health bar's size and position based on the current health.
     */
    private void updateHealthBar() {
        Vec2 pos = getPosition(); // get current position of the enemy

        float healthRatio = (float) health / MAX_HEALTH; // calculate % of health left
        float newWidth = HEALTH_BAR_WIDTH * healthRatio; // new width based on health

        healthBarFg.destroy(); // remove old bar
        healthBarFg = new StaticBody(getWorld()); // create a new bar
        new SolidFixture(healthBarFg, new BoxShape(newWidth / 2, HEALTH_BAR_HEIGHT / 2));
        healthBarFg.setFillColor(java.awt.Color.RED);

        // position the health bar slightly above the enemy
        healthBarFg.setPosition(new Vec2(pos.x - (HEALTH_BAR_WIDTH - newWidth) / 2, pos.y + 2));
    }

    /**
     * Set the direction the enemy is facing by changing its image.
     *
     * @param facingRight true if facing right, false if facing left
     */
    private void setDirection(boolean facingRight) {
        removeAllImages(); // remove current image
        if (facingRight) {
            addImage(new BodyImage("data/goblin.png", 6)); // right-facing image
        } else {
            addImage(new BodyImage("data/goblin_pos2.png", 6)); // left-facing image
        }
    }

    /**
     * Handle the enemy's movement, flipping direction when reaching bounds.
     */
    @Override
    public void update() {
        float x = getPosition().x; // get current position

        // reverse direction if reaching movement bounds
        if (x >= rightBound && movingRight) { // if at right bound and moving right
            movingRight = false; // change direction to left
            startWalking(-SPEED); // move left
            setDirection(false); // update image
        } else if (x <= leftBound && !movingRight) { // if at left bound and moving left
            movingRight = true; // change direction to right
            startWalking(SPEED); // move right
            setDirection(true); // update image

        }
    }

    /**
     * Handle collisions with other objects.
     * If collides with a Bullet, takes damage.
     *
     * @param e The collision event
     */
    @Override
    public void collide(CollisionEvent e) {
        if (e.getOtherBody() instanceof Bullet) {
            takeDamage(10); // reduce health when hit by a bullet
            e.getOtherBody().destroy(); // destroy bullet on impact
        }
    }

    /**
     * Reduce the enemy's health and check if it should die.
     *
     * @param damage Amount of damage taken
     */
    public void takeDamage(int damage) {
        health -= damage;
        if (health <= 0) {
            die(); // destroy enemy when health reaches zero
        }
        updateHealthBar();
    }

    /**
     * Handle enemy's death: destroy health bar, remove enemy from level, destroy body.
     */
    private void die() {
        healthBarFg.destroy();
        level.removeEnemy(this);
        this.destroy();
    }

    /**
     * Called before a simulation step.
     *
     * @param stepEvent event containing step details
     */
    @Override
    public void preStep(StepEvent stepEvent) {
    }

    /**
     * Called after a simulation step.
     * Updates health bar position to follow the enemy.
     *
     * @param stepEvent event containing step details
     */
    @Override
    public void postStep(StepEvent stepEvent) {
        updateHealthBar();
    }
}
