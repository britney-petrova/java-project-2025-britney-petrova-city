package game;

import javax.swing.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;


/**
 * Main Game class that sets up the level, player, view, UI components,
 * key controls, background music, and level progression.
 */
public class Game {
    private GameLevel currentLevel;
    private GameLevelManager levelManager;
    private GameView view;
    private Player player;
    private CoinCounter coinCounter;
    private Clip backgroundMusic;

    /**
     * Create and start a new game.
     */
    public Game() {
        // load and play background music
        try {
            AudioInputStream audioInput = AudioSystem.getAudioInputStream(new File("data/background_music.wav"));
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioInput);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY); // loop forever
            backgroundMusic.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }

        // level and view setup
        levelManager = new GameLevelManager();
        currentLevel = levelManager.getCurrentLevel(); // load first level
        player = currentLevel.getPlayer(); // retrieve player from level
        view = new GameView(currentLevel, 800, 500, player); // create game-view window
        currentLevel.setView(view); // link view to level

        // overlays setup
        coinCounter = new CoinCounter(); // create coin counter
        view.addOverlayComponent(coinCounter); // attach counter to view
        player.setGameView(view); // give player access to view for outputs
        player.setCoinCounter(coinCounter); // track collected coins

        // set up collisions for the player
        player.addCollisionListener(player); // player reacts to pickups
        player.addCollisionListener(new PlayerEnemyCollision(player)); // player reacts to enemies

        // frame setup
        final JFrame frame = new JFrame("City Game");
        frame.add(view); // add game-view to window
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationByPlatform(true); // let OS position window
        frame.setResizable(false); // lock window size
        frame.pack();
        frame.setVisible(true);

        // key controls setup
        view.addKeyListener(new KeyHandler(player)); // handle player movement keys

        // add additional key listener to handle global keys (e.g., ESC to exit)
        view.addKeyListener(new KeyListener() {

            /**
             * Handle key press events.
             * @param e The key event.
             */
            @Override
            public void keyPressed(KeyEvent e) {
                int keyCode = e.getKeyCode();
                if (keyCode == KeyEvent.VK_ESCAPE) {
                    System.exit(0); // exit game on ESC
                }
            }

            /**
             * Handle key release events.
             * (Not used here)
             * @param e The key event.
             */
            @Override
            public void keyReleased(KeyEvent e) {}

            /**
             * Handle key typed events.
             * (Not used here)
             * @param e The key event.
             */
            @Override
            public void keyTyped(KeyEvent e) {}
        });

        // set focus to view so it can receive key inputs
        view.setFocusable(true);
        view.requestFocusInWindow();

        // show start button overlay before gameplay begins
        view.showStartButton(() -> {
            view.requestFocusInWindow(); // regain focus after button click
            currentLevel.start(); // start level when button pressed
        });

        // check periodically if player has completed the level
        Timer timer = new Timer(100, e -> {
            if (currentLevel.isComplete()) {
                if (levelManager.hasNextLevel()) {
                    // progress to next level
                    levelManager.goToNextLevel();
                    currentLevel = levelManager.getCurrentLevel();
                    player = currentLevel.getPlayer();

                    // remove old key listeners (avoid duplicate controls)
                    for (KeyListener kl : view.getKeyListeners()) {
                        view.removeKeyListener(kl);
                    }

                    // add new key listeners for new player object
                    view.addKeyListener(new KeyHandler(player));
                    view.addKeyListener(new KeyListener() {
                        /**
                         * Handle key press events for next level.
                         * @param e The key event.
                         */
                        @Override
                        public void keyPressed(KeyEvent e) {
                            int keyCode = e.getKeyCode();
                            if (keyCode == KeyEvent.VK_ESCAPE) {
                                System.exit(0); // exit game on ESC
                            }
                        }

                        /**
                         * Handle key release events.
                         * (Not used here)
                         * @param e The key event.
                         */
                        @Override
                        public void keyReleased(KeyEvent e) {}

                        /**
                         * Handle key typed events.
                         * (Not used here)
                         * @param e The key event.
                         */
                        @Override
                        public void keyTyped(KeyEvent e) {}
                    });

                    // update view to display the new level
                    view.setWorld(currentLevel);
                    player.setGameView(view);
                    player.setCoinCounter(coinCounter);
                    player.addCollisionListener(player);
                    player.addCollisionListener(new PlayerEnemyCollision(player));

                    view.requestFocusInWindow();
                    currentLevel.start();

                } else {
                    // game completed
                    System.out.println("Game Complete!");
                    view.showCongratulations(); // show congratulatory overlay
                }
            }
        });
        timer.start(); // start the timer loop
    }

    /**
     * Main entry point.
     * @param args Command-line arguments.
     */
    public static void main(String[] args) {
        new Game(); // start the game
    }
}


