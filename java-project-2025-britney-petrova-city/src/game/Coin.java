package game;

import city.cs.engine.*;

/**
 * Coin class represents collectible coins in the game world.
 * When the player collides with a coin, it is collected and removed.
 */
public class Coin extends DynamicBody implements CollisionListener {

    /**
     * Create a new coin in the world.
     * @param world The world in which the coin exists.
     */
    public Coin(World world) {
        super(world);
        // set coin image
        addImage(new BodyImage("data/coin.png", 1.5f));
        // define coin shape
        Shape coinShape = new CircleShape(0.5f);
        new SolidFixture(this, coinShape);

        // make coin float
        setGravityScale(0); // disable gravity

        // listen for collisions
        addCollisionListener(this);
    }

    /**
     * Handle collision events.
     * If the player touches the coin, it gets collected and disappears.
     * @param e The collision event.
     */
    @Override
    public void collide(CollisionEvent e) {
        if (e.getOtherBody() instanceof Player) {
            Player player = (Player) e.getOtherBody();
            player.collectCoin(); // increment player's coin counter
            this.destroy(); // remove the coin after collecting
        }
    }
}