package game;

/**
 * Class responsible for managing the game's levels.
 * Handles level transitions and player stat persistence.
 */
public class GameLevelManager {
    private int levelNumber = 1; // start from level 1
    private GameLevel currentLevel;

    /**
     * Create a GameLevelManager and load the first level.
     */
    public GameLevelManager() {
        loadLevel();
    }

    /**
     * Get the currently active level.
     * @return the current GameLevel
     */
    public GameLevel getCurrentLevel() {
        return currentLevel;
    }

    /**
     * Get the player in the current level.
     * @return the current Player
     */
    public Player getPlayer() {
        return currentLevel.getPlayer();
    }

    /**
     * Check if there is a next level available.
     * @return true if more levels exist
     */
    public boolean hasNextLevel() {
        return levelNumber < 3; // only 3 levels
    }

    /**
     * Move to the next level, carrying over the player's stats.
     */
    public void goToNextLevel() {
        if (hasNextLevel()) {
            // save stats before switching
            int coins = currentLevel.getPlayer().getCoinsCollected();
            int health = currentLevel.getPlayer().getHealth();

            levelNumber++;
            loadLevel(); // load new level

            // transfer stats to new player
            Player newPlayer = currentLevel.getPlayer();
            newPlayer.setCoinsCollected(coins);
            newPlayer.setHealth(health);

        } else {
            System.out.println("No more levels!");
        }
    }

    /**
     * Load the current level (based on levelNumber).
     */
    private void loadLevel() {
        currentLevel = createLevel(levelNumber);
        currentLevel.populate(); // populate immediately after creation
    }

    /**
     * Create a level object depending on the level number.
     * @param levelNumber the current level index
     * @return the GameLevel object
     */
    private GameLevel createLevel(int levelNumber) {
        switch (levelNumber) {
            case 1:
                return new Level1();
            case 2:
                return new Level2();
            case 3:
                return new Level3();
            default:
                throw new IllegalArgumentException("Invalid level number: " + levelNumber);
        }
    }
}

