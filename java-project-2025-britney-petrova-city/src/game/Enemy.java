package game;

import city.cs.engine.*;

/**
 * Abstract class representing an enemy that can walk and move between two bounds.
 */
public abstract class Enemy extends Walker {
    protected float leftBound, rightBound; // movement limits

    /**
     * Create a new Enemy with movement boundaries.
     * @param world The game world the enemy belongs to.
     * @param shape The physical shape of the enemy.
     * @param leftBound The leftmost position the enemy can walk to.
     * @param rightBound The rightmost position the enemy can walk to.
     */
    public Enemy(World world, Shape shape, float leftBound, float rightBound) {
        // call superclass (walker) constructor
        super(world, shape);
        this.leftBound = leftBound; // assign left bound reference
        this.rightBound = rightBound; // assign right bound referenc

    }

    /**
     * Abstract method for updating the enemy's behavior each frame.
     * Subclasses must define how the enemy moves or acts.
     */
    public abstract void update();
}
