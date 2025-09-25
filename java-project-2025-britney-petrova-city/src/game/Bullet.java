package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

/**
 * Bullet class represents projectiles fired by the player.
 * Bullets move in a straight line, collide with enemies to deal damage,
 * and are destroyed on impact.
 */
public class Bullet extends DynamicBody {
    private static final float SPEED = 10f; // bullet speed

    /**
     * Create a new bullet in the world.
     * @param world The world in which the bullet exists.
     * @param position The initial position of the bullet.
     * @param facingRight Whether the player is facing right (true) or left (false).
     */
    public Bullet(World world, Vec2 position, boolean facingRight) {
        super(world);
        // define the bullet shape
        Shape shape = new CircleShape(0.2f);
        SolidFixture fixture = new SolidFixture(this, shape);
        fixture.setRestitution(0.5f); // slight bounce

        // change bullet image based on direction
        String bulletImage = facingRight ? "data/bullet.png" : "data/bullet_pos2.png";
        addImage(new BodyImage(bulletImage, 2.5f));

        // set the initial position
        setPosition(position);

        // make the bullet move straight
        setGravityScale(0); // disable gravity

        // move the bullet in the direction the player is facing
        float direction = facingRight ? 1 : -1;
        setLinearVelocity(new Vec2(SPEED * direction, 0));

        // listen to collisions with enemies
        addCollisionListener(new CollisionListener() {
            @Override
            public void collide(CollisionEvent e) {
                // bullet hits a ground enemy
                if (e.getOtherBody() instanceof GroundEnemy) {
                    ((GroundEnemy) e.getOtherBody()).takeDamage(10); // apply 10 damage
                    destroy(); // remove bullet after hitting

                // bullet hits a flying enemy
                } else if (e.getOtherBody() instanceof FlyingEnemy) {
                    ((FlyingEnemy) e.getOtherBody()).takeDamage(10); // apply 10 damage
                    destroy(); // remove bullet

                // bullet hits the environment
                } else if (e.getOtherBody() instanceof StaticBody) {
                    destroy(); // bullet disappears when hitting walls or ground
                }
            }
        });
    }
}
