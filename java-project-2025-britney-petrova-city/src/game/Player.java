package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

/**
 * Player character that can walk, run, jump, shoot and interact with coins and enemies.
 */
public class Player extends Walker implements SensorListener, CollisionListener {

    private static final float WALK_SPEED = 5f; // player's walking speed
    private static final float RUN_SPEED = 9f; // player's  running speed
    private static final float JUMP_SPEED = 10f; // player's jump speed
    private static final int MAX_HEALTH = 100; // maximum health (100-based system)

    private boolean jumping = false; // track if player is in air (jumping)
    private Sensor footSensor; // detect ground beneath player
    private int health = MAX_HEALTH; // start with full health
    private boolean isFacingRight = true; // track player's direction

    private GameView gameView; // reference to GameView for UI updates
    private CoinCounter coinCounter;  // reference to the UI element
    private int coinCount = 0; // track collected coins

    /**
     * Create a new player with specified shape.
     * @param world the world the player belongs to
     * @param shape the physical shape of the player
     */
    public Player(World world, Shape shape) {
        super(world, shape); // call superclass (walker) constructor
        addImage(new BodyImage("data/freya.png", 8)); // set player's initial image
        health = MAX_HEALTH; // ensure player starts with full health

        // create a foot sensor below the player to detect ground
        footSensor = new Sensor(this, new BoxShape(0.9f, 0.1f, new Vec2(0, -2)));
        footSensor.addSensorListener(this); // add this class as a listener for sensor events

        this.coinCounter = coinCounter;
    }

    /** Handle coin collection. */
    public void collectCoin() {
        coinCount++;
        System.out.println("Coins Collected: " + coinCount);
        coinCounter.updateCoins(coinCount); // update the UI
    }

    /** Set the UI coin counter. */
    public void setCoinCounter(CoinCounter counter) {
        this.coinCounter = counter;
    }

    /** Update coins collected manually. */
    public void setCoinsCollected(int coins) {
        this.coinCount = coins;

        if (coinCounter != null) {
            coinCounter.updateCoins(coinCount);
        }
    }

    /** @return the number of coins collected */
    public int getCoinsCollected() {
        return coinCount;
    }

    /** Set the game view reference. */
    public void setGameView(GameView gameView) {
        this.gameView = gameView;
    }

    /**
     * Handle input for movement and jumping.
     * @param moveLeft true to move left
     * @param moveRight true to move right
     * @param jump true to jump
     * @param run true to run (instead of walk)
     */
    public void handleInput(boolean moveLeft, boolean moveRight, boolean jump, boolean run) {
        float speed = run ? RUN_SPEED : WALK_SPEED; // increase speed when running

        // walking/running logic
        if (moveLeft) {
            startWalking(-speed); // move left
            setDirection(false); // face left
        } else if (moveRight) {
            startWalking(speed); // move right
            setDirection(true); // face right
        } else {
            stopWalking(); // stop if no movement keys are pressed
        }

        // jumping logic
        if (jump && !jumping) { // check if jump key is pressed and player is not already jumping
            jumping = true; // set jumping state to true
            jump(JUMP_SPEED); // make the player jump
        }
    }

    /** Flip the player images depending on the direction faced. */
    private void setDirection(boolean facingRight) {
        removeAllImages(); // remove existing images to update direction

        isFacingRight = facingRight;

        if (facingRight) {
            addImage(new BodyImage("data/freya_pos2.png", 8)); // right-facing image
        } else {
            addImage(new BodyImage("data/freya.png", 8)); // left-facing image
        }
    }

    /**
     * Override to handle sprite flipping when walking.
     * @param speed walking speed (positive for right, negative for left)
     */
    @Override
    public void startWalking(float speed) {
        super.startWalking(speed);

        if (speed < 0 && isFacingRight) {
            // if moving left but currently facing right, flip image
            setDirection(false);
        } else if (speed > 0 && !isFacingRight) {
            // if moving right but currently facing left, flip image
            setDirection(true);
        }
    }

    /**
     * Handle collision events with other bodies (coins, enemies).
     * @param e collision event
     */
    @Override
    public void collide(CollisionEvent e) {
        if (e.getOtherBody() instanceof Coin) {
            collectCoin(); // increase the coin count
            e.getOtherBody().destroy(); // remove coin from world
        } else if (e.getOtherBody() instanceof GroundEnemy) {
            decreaseHealth(5); // take 5 damage when hitting enemy
            System.out.println("Player hit by enemy! Health is now: " + getHealth());
        }
    }

    /**
     * Called when the foot sensor touches a ground object.
     * @param e sensor event
     */
    @Override
    public void beginContact(SensorEvent e) {
        if (e.getSensor() == footSensor && e.getContactBody() instanceof StaticBody) {
            jumping = false; // landed
        }
    }

    /**
     * Called when the foot sensor leaves contact with a ground object.
     * @param e sensor event
     */
    @Override
    public void endContact(SensorEvent e) {
        if (e.getContactBody() instanceof StaticBody) { // check if leaving the ground
            jumping = true; // prevent double jumping
        }
    }

    /**
     * Decrease player's health by given damage amount.
     * If health reaches zero, trigger death behavior.
     * @param damage amount of damage taken
     */
    public void decreaseHealth(int damage) {
        health -= damage; // reduce health by damage amount

        if (health <= 0) { // check if health is depleted
            health = 0; // ensure health doesn't go negative
            System.out.println("You died! Game Over!"); // display death message

            if (gameView != null) {
                gameView.showGameOver(); // <<< add this
            }

            // stop movement completely
            stopWalking();
            setLinearVelocity(new Vec2(0, 0)); // ensure no movement

            // small force to push player down to the ground
            applyForce(new Vec2(0, -10));

            // change player image to "dead" state
            removeAllImages();
            addImage(new BodyImage("data/freya_pos3.png", 8));

            // move player down slightly to ensure they are on the ground
            Vec2 currentPos = getPosition();
            setPosition(new Vec2(currentPos.x, currentPos.y - 1.5f)); // adjust y position

            getWorld().stop(); // stop game world when player dies
        }
    }

    /** Heal player by 5 points (half heart), but not over max health. */
    public void heal() {
        health = Math.min(MAX_HEALTH, health + 5); // increases health without exceeding max health
    }

    /** @return player's current health */
    public int getHealth() {
        return health;
    }

    /** Set player's health manually (does not exceed max health). */
    public void setHealth(int health) {
        this.health = Math.min(health, MAX_HEALTH); // ensure it doesn't exceed max
    }

    /**
     * Apply knock-back force to player.
     * @param force the knock-back force vector
     */
    public void knockbackJump(Vec2 force) {
        setLinearVelocity(force); // apply knock-back force
        jumping = true; // prevent double jump when knock-backed
    }

    /** Shoot a bullet in the direction the player is facing. */
    public void shoot() {
        // determine bullet direction
        boolean bulletFacingRight = isFacingRight;

        // ensure player's position is retrieved correctly
        Vec2 playerPos = getPosition(); // get the player's current position

        // offset to position bullet in front of player
        int direction = bulletFacingRight ? 1 : -1; // convert boolean to int
        float xOffset = direction * 1.5f;

        Vec2 bulletStartPos = new Vec2(playerPos.x + xOffset, playerPos.y + 0.5f);

        // spawn bullet
        Bullet bullet = new Bullet(getWorld(), bulletStartPos, bulletFacingRight);
    }

    /** @return direction of bullet: 1 if right, -1 if left */
    private int getBulletDirection() {
        return (getLinearVelocity().x >= 0) ? 1 : -1; // shoots in the direction the player is facing
    }
}
