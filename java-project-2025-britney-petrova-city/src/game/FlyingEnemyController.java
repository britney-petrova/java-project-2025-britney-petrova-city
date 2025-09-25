package game;

import city.cs.engine.*;

/**
 * FlyingEnemyController updates the FlyingEnemy's behavior every physics step.
 */
public class FlyingEnemyController implements StepListener {
    private final FlyingEnemy enemy; // reference to flying enemy class

    /**
     * Create a new FlyingEnemyController.
     * @param enemy The FlyingEnemy to control.
     */
    public FlyingEnemyController(FlyingEnemy enemy) {
        this.enemy = enemy; // assign enemy reference
    }

    /**
     * Called before each physics step.
     * Updates the FlyingEnemy's movement and boundary checks.
     * @param e The step event.
     */
    @Override
    public void preStep(StepEvent e) {
        enemy.update(); // update movement logic every step
    }

    /**
     * Called after each physics step.
     * (No additional behavior needed after step.)
     * @param e The step event.
     */
    @Override
    public void postStep(StepEvent e) {
    }
}