package game; // defines package name

import city.cs.engine.*; // imports physics engine classes
import org.jbox2d.common.Vec2; // imports Vec2 for 2D vector math

/**
 * Represents a static platform that the player and other entities can stand on.
 */
public class Platform extends StaticBody {

    /**
     * Create a new platform at the specified position.
     *
     * @param world the world in which the platform is created
     * @param shape the shape of the platform
     * @param x the x-coordinate of the platform
     * @param y the y-coordinate of the platform
     */
    public Platform(World world, Shape shape, float x, float y) {
        // call superclass (static body) constructor
        super(world, shape);
        this.setPosition(new Vec2(x, y)); // set platform position in game world
    }
}
