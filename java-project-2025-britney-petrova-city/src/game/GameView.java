package game;

import city.cs.engine.UserView;
import city.cs.engine.World;

import javax.swing.*;
import java.awt.*;

/**
 * Custom view for rendering the game world and overlays (HUD, buttons, etc).
 */
public class GameView extends UserView {
    private Image background; // store background image
    private Player player; // reference player to access health

    private int coins = 0; // track the number of collected coins
    private Image coinIcon; // coin image

    private Image fullHeart, halfHeart, emptyHeart; // store images for different health states

    // transparent panel for GUI overlays
    private JPanel overlay;
    private JButton startButton; // button to start the game
    private JLabel congratsLabel; // label for congratulating the player

    /**
     * Constructor for GameView.
     * @param world the world to render
     * @param width the width of the window
     * @param height the height of the window
     * @param player reference to the player
     */
    public GameView(World world, int width, int height, Player player) {
        // call superclass constructor for view setup
        super(world, width, height);
        this.player = player; // assign the player reference

        // load UI images
        background = new ImageIcon("data/background.png").getImage(); // background image
        fullHeart = new ImageIcon("data/full_heart.png").getImage(); // full heart image
        halfHeart = new ImageIcon("data/half_heart.png").getImage(); // half heart image
        emptyHeart = new ImageIcon("data/empty_heart.png").getImage(); // empty heart image
        coinIcon = new ImageIcon("data/coin.png").getImage(); // coin image
    }

    /**
     * Show a "Start" button overlay to begin the game.
     * @param onStart callback to run when Start is clicked
     */
    public void showStartButton(Runnable onStart) {
        if (overlay == null) {
            overlay = new JPanel(); // create overlay panel if it doesn't exist
            overlay.setOpaque(false); // make it transparent
            overlay.setLayout(null); // allow manual positioning
            overlay.setPreferredSize(new Dimension(getWidth(), getHeight())); // match view size
            this.setLayout(new BorderLayout()); // set layout of view
            this.add(overlay, BorderLayout.CENTER); // add overlay on top
        }

        // dimensions and positions for the start button
        int buttonWidth = 200;
        int buttonHeight = 80;
        int centerX = getWidth() / 2 - buttonWidth / 2;
        int centerY = getHeight() / 2 - buttonHeight / 2;

        startButton = new JButton("START"); // create button
        startButton.setFont(new Font("Arial", Font.BOLD, 36)); // big text
        startButton.setFocusPainted(false); // remove default focus border
        startButton.setBounds(centerX, centerY, buttonWidth, buttonHeight); // center it

        overlay.add(startButton); // add button to overlay
        overlay.repaint(); // refresh

        startButton.addActionListener(e -> {
            overlay.remove(startButton); // remove button once clicked
            overlay.repaint();
            onStart.run(); // callback to actually start the level
        });
    }

    /**
     * Show a congratulations message after completing the game.
     */
    public void showCongratulations() {
        if (overlay == null) {
            overlay = new JPanel(); // create overlay if missing
            overlay.setOpaque(false);
            overlay.setLayout(null);
            overlay.setPreferredSize(new Dimension(getWidth(), getHeight()));
            this.setLayout(new BorderLayout());
            this.add(overlay, BorderLayout.CENTER);
        }

        congratsLabel = new JLabel("Congratulations! You have finished the game!");
        congratsLabel.setFont(new Font("Arial", Font.BOLD, 36));
        congratsLabel.setForeground(Color.YELLOW); // make it stand out
        congratsLabel.setHorizontalAlignment(SwingConstants.CENTER); // center-align
        congratsLabel.setBounds(0, getHeight() / 2 - 50, getWidth(), 100); // center it vertically

        overlay.add(congratsLabel); // add label
        overlay.repaint(); // refresh
    }

    /**
     * Update the internal coin count display.
     * @param coinCount new coin total
     */
    public void updateCoins(int coinCount) {
        this.coins = coinCount; // update internal tracker
    }

    /**
     * Draw the background image, scaled to window size.
     */
    protected void paintBackground(Graphics2D g) {
        // draw background image scaled to fit the window
        g.drawImage(background, 0, 0, getWidth(), getHeight(), null);
    }

    /**
     * Draw the HUD elements such as health, coins, and controls.
     */
    @Override
    protected void paintForeground(Graphics2D g) {
        super.paintForeground(g); // call superclass method to maintain default behavior

        /**
         * Draw the player's health bar as hearts.
         */
        int maxHearts = 5; // maximum number of hearts representing full health (100 health points)
        int heartWidth = 40; // fixed width for each heart image
        int heartHeight = 45; // fixed height for each heart image
        int startX = 20; // x-coordinate for first heart
        int startY = 20; // x-coordinate for heart row

        int health = player.getHealth(); // retrieve player's current health

        // loop through each heart slot and determine which heart image to draw
        for (int i = 0; i < maxHearts; i++) {
            String heartImage; // store the path of the heart image

            if (health >= (i + 1) * 20) {
                heartImage = "data/full_heart.png"; // assign full heart
            } else if (health > i * 20) {
                heartImage = "data/half_heart.png"; // assign half heart
            } else {
                heartImage = "data/empty_heart.png"; // assign empty heart
            }

            // draw heart image at appropriate position
            g.drawImage(new javax.swing.ImageIcon(heartImage).getImage(),
                    startX + (i * heartWidth), startY, heartWidth, heartHeight, null);
        }

        /**
         * Draw the coin icon and collected count.
         */
        int iconSize = 35;
        int margin = 20;

        // draw coin image in top-right corner
        g.drawImage(coinIcon, getWidth() - iconSize - margin, margin, iconSize, iconSize, null);

        // get actual coin count from the player
        if (getWorld() instanceof GameLevel) {
            Player player = ((GameLevel) getWorld()).getPlayer();
            int coinCount = player.getCoinsCollected();

            // draw coin count next to the image
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 22));
            g.drawString("x " + coinCount, getWidth() - iconSize - 60, margin + 25);
        }

        /**
         * Draw the instructional text for completing the level.
         * */
        String instruction = "To pass the level, collect all the coins and defeat the enemies without taking damage!";
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        int textWidth = g.getFontMetrics().stringWidth(instruction);
        g.drawString(instruction, (getWidth() - textWidth) / 2, 90);

        /**
         * Draw the control keys.
         */
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        String[] controls = {
                "← → Move",
                "↑    Jump",
                "SHIFT Run",
                "SPACE Shoot",
                "ESC Quit"
        };

        int controlX = getWidth() - 120; // margin from right
        int controlY = 120; // starting y-position
        for (String line : controls) {
            g.drawString(line, controlX, controlY);
            controlY += 20; // move down for next line
        }
    }

    /**
     * Add a custom overlay component (e.g., a score label or timer).
     * @param comp the Swing component to add
     */
    public void addOverlayComponent(JComponent comp) {
        if (overlay == null) {
            overlay = new JPanel(); // create overlay if missing
            overlay.setOpaque(false);
            overlay.setLayout(null);
            overlay.setPreferredSize(new Dimension(getWidth(), getHeight()));
            this.setLayout(new BorderLayout());
            this.add(overlay, BorderLayout.CENTER);
        }

        comp.setBounds(650, 10, 120, 30); // top-right position
        overlay.add(comp); // add component
        overlay.repaint(); // refresh view
    }

    /**
     * Show a "Game Over" message overlay.
     */
    public void showGameOver() {
        if (overlay == null) {
            overlay = new JPanel(); // create overlay if missing
            overlay.setOpaque(false);
            overlay.setLayout(null);
            overlay.setPreferredSize(new Dimension(getWidth(), getHeight()));
            this.setLayout(new BorderLayout());
            this.add(overlay, BorderLayout.CENTER);
        }

        JLabel gameOverLabel = new JLabel("YOU DIED! GAME OVER!");
        gameOverLabel.setFont(new Font("Arial", Font.BOLD, 60)); // big red text
        gameOverLabel.setForeground(Color.RED);
        gameOverLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gameOverLabel.setBounds(0, getHeight() / 2 - 100, getWidth(), 200); // center it

        overlay.removeAll(); // remove anything previously on overlay
        overlay.add(gameOverLabel); // add game over label
        overlay.repaint(); // refresh
    }
}