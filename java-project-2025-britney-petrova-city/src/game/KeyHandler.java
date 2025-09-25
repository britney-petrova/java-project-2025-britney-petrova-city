package game;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Handles keyboard input for player movement, jumping, running, and shooting.
 */
public class KeyHandler extends KeyAdapter {
    private Player player; // reference to player
    private boolean moveLeft, moveRight, jump, run; // movement flags

    /**
     * Create a KeyHandler for the specified player.
     *
     * @param player the player controlled by keyboard input
     */
    public KeyHandler(Player player) {
        this.player = player;
    }

    /**
     * Called when a key is pressed.
     * Updates movement flags and triggers player actions like shooting.
     *
     * @param e KeyEvent containing information about the key pressed
     */
    @Override
    public void keyPressed(KeyEvent e) {
        if (player == null) return; // ignore if no player is attached

        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                moveLeft = true;
                break;
            case KeyEvent.VK_RIGHT:
                moveRight = true;
                break;
            case KeyEvent.VK_UP:
                jump = true;
                break;
            case KeyEvent.VK_SHIFT:
                run = true;
                break;
            case KeyEvent.VK_SPACE:
                player.shoot();
                break;
        }

        // pass updated movement states to the player
        player.handleInput(moveLeft, moveRight, jump, run);
    }

    /**
     * Called when a key is released.
     * Updates movement flags.
     *
     * @param e KeyEvent containing information about the key released
     */
    @Override
    public void keyReleased(KeyEvent e) {
        if (player == null) return; // ignore if no player is attached

        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                moveLeft = false;
                break;
            case KeyEvent.VK_RIGHT:
                moveRight = false;
                break;
            case KeyEvent.VK_UP:
                jump = false;
                break;
            case KeyEvent.VK_SHIFT:
                run = false;
                break;
        }

        // pass updated movement states to the player
        player.handleInput(moveLeft, moveRight, jump, run);
    }
}
