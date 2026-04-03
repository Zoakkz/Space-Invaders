// GamePanel.java
// Zach Bai

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class GamePanel extends JPanel implements KeyListener, ActionListener, MouseListener {
    private static final int INTRO = 0, GAME = 1, END = 2, VICTORY = 3;
    private int screen = INTRO;
    private int currentScore, highScore; // Score keepers
    private int level = 1;
    private int direction;// Direction of enemy movement 1 is right, -1 is left
    private int lives; // Player lives

    private boolean isDead = false; // Tracks if player is dead

    // Counters and limits for various objects that do not follow the main game timer
    private int enemyMoveTickCounter = 0;
    private int enemyMoveTickLimit = 300;
    private int ufoSpawnCounter = 0;
    private static final int ufoSpawnLimit = 1250;
    private int deathAnimationCounter = 0;
    private static final int deathAnimationLimit = 15;
    private int explosionCounter = 0;
    private static final int explosionLimit = 5;

    private int explosionX, explosionY; // Position of enemy explosion
    private boolean explosionVisible = false; // Tracks if explosion should be drawn

    // Sound effects
    private int soundIndex = 0;
    private SoundEffect[] enemyMovementSounds;
    private SoundEffect playershoot = new SoundEffect("shoot.wav");
    private SoundEffect enemydeath = new SoundEffect("invaderkilled.wav");
    private SoundEffect playerdeath = new SoundEffect("explosion.wav");
    private SoundEffect ufoSound1 = new SoundEffect("ufo_lowpitch.wav");
    private SoundEffect ufoSound2 = new SoundEffect("ufo_highpitch.wav");
    private SoundEffect game_over_sound = new SoundEffect("game_over_sound.wav");
    private SoundEffect victory_sound = new SoundEffect("victory_sound.wav");

    // Images for objects in the game
    private Image explosionImage;
    private Image[] deathImages;
    private Image intro;
    private Image introButtonUp, introButtonDown;
    private Image gameOver;
    private Image gameOverButtonUp, gameOverButtonDown;
    private Image victoryscreen;
    private Image victoryButtonUp, victoryButtonDown;

    // Rectangles for the play game and play again buttons
    private Rectangle startButton;
    private Rectangle playAgainButton;

    // Timers
    Timer timer, deathAnimationTimer;
    private boolean[] keys;
    // Player and ufo
    private Player player; // Player
    private UFO ufo;

    // Arraylists for bullets, enemies, and shields
    private ArrayList<PlayerBullet> playerBullets;
    private ArrayList<Enemy> enemies;
    private ArrayList<EnemyBullet> enemyBullets;
    public ArrayList<Shield> shields;

    private Point mouse;  // Mouse
    private Font customFont; // Font


    public GamePanel() {
        keys = new boolean[KeyEvent.KEY_LAST + 1];
        player = new Player(50, 780, KeyEvent.VK_A, KeyEvent.VK_D);
        ufo = new UFO("ufo.png", 1024);
        mouse = new Point(0, 0);

        // Arraylists
        playerBullets = new ArrayList<>();
        enemies = new ArrayList<>();
        enemyBullets = new ArrayList<>();
        shields = new ArrayList<>();

        // Font
        customFont = loadFont("space-invaders-full-version.ttf", 24); // Load custom font

        // Images
        intro = new ImageIcon("Intro_screen.png").getImage();
        gameOver = new ImageIcon("game_over.png").getImage();
        victoryscreen = new ImageIcon("victory_screen.png").getImage();
        explosionImage = new ImageIcon("death.png").getImage(); // Path to your explosion image
        introButtonUp = new ImageIcon("introbutton1.png").getImage(); // Image when button is not clicked
        introButtonDown = new ImageIcon("introbutton2.png").getImage(); // Image when button is clicked
        gameOverButtonUp = new ImageIcon("playagain1.png").getImage();
        gameOverButtonDown = new ImageIcon("playagain2.png").getImage();
        victoryButtonUp = new ImageIcon("playagain1.png").getImage();
        victoryButtonDown = new ImageIcon("playagain2.png").getImage();
        deathImages = new Image[]{
                new ImageIcon("playerdeath1.png").getImage(), // First death image
                new ImageIcon("playerdeath2.png").getImage()  // Second death image
        };

        // Rectangles for buttons
        startButton = new Rectangle(412, 700, 200, 50);
        playAgainButton = new Rectangle(412, 700, 200, 50);

        // Enemy moving sound effects
        enemyMovementSounds = new SoundEffect[] {
                new SoundEffect("fastinvader1.wav"),
                new SoundEffect("fastinvader2.wav"),
                new SoundEffect("fastinvader3.wav"),
                new SoundEffect("fastinvader4.wav")
        };

        resetGame(); // Set initial game state
        loadHighScore(); // Load highscore from file


        setPreferredSize(new Dimension(1024, 896));
        setFocusable(true);
        requestFocus();
        addKeyListener(this);
        addMouseListener(this);
        timer = new Timer(20, this);
        timer.setInitialDelay(500);
        timer.start();
    }


    // Method to load a font from file (Mr. Mckenzie's code)
    public Font loadFont(String name, int size) {
        Font font = null;
        try {
            File fntFile = new File(name);
            font = Font.createFont(Font.TRUETYPE_FONT, fntFile).deriveFont((float) size);
        } catch (IOException ex) {
            System.out.println(ex);
        } catch (FontFormatException ex) {
            System.out.println(ex);
        }
        return font;
    }

    // Method to load a high score (Mr. Mckenzie's code)
    private void loadHighScore() {
        try {
            File file = new File("highscore.txt");
            if (file.exists()) {
                Scanner scanner = new Scanner(file);
                highScore = Integer.parseInt(scanner.nextLine());
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Method to save a high score (Mr. Mckenzie's code)
    private void saveHighScore() {
        try {
            PrintWriter out = new PrintWriter(new File("highscore.txt"));
            out.println(highScore); // Save the high score
            out.close();
        } catch (Exception ex) {
            System.out.println(ex);
        }
    }



    // Method to reset the game
    private void resetGame() {
        stopAllSounds(); // Stop all game sounds
        // Resets lives, score, back to intro and level 1
        lives = 3;
        currentScore = 0;
        screen = INTRO;
        level = 1;

        // Hide UFO and reset counter
        ufo.setVisible(false);
        ufoSpawnCounter = 0;

        // Hide enemy explosions and reset counter
        explosionVisible = false;
        explosionCounter = 0;

        // Clear existing bullets, enemies, and shields
        playerBullets.clear();
        enemyBullets.clear();
        enemies.clear();
        shields.clear();

        // Recreate enemies and shields
        createEnemies();
        createShields();
    }

    // Method to fire a player bullet
    private void firePlayerBullet() {
        // Only fires a bullet if none is on screen
        if (playerBullets.isEmpty() || !playerBullets.get(0).isVisible()) {
            int bulletX = player.getX() + player.getWidth() / 2;
            int bulletY = player.getY();
            playerBullets.add(new PlayerBullet(bulletX, bulletY)); // Create and add bullet
            playershoot.play(); // Play sound effect
        }
    }

    // Method to create 4 shields and add them to arraylist
    private void createShields() {
        shields.add(new Shield(50, 650));
        shields.add(new Shield(300, 650));
        shields.add(new Shield(550, 650));
        shields.add(new Shield(800, 650));
    }


    private void createEnemies() {
        int startX = 50; // Start X
        int startY = 100 + (level - 1) * 50; // Start Y
        int gap = 17; // Gap between enemies

        // Reset tick limit and direction
        enemyMoveTickLimit = 250;
        direction = 1;

        // Load the enemy images
        Image[] alien3Images = {
                new ImageIcon("alien1_variant1.png").getImage(),
                new ImageIcon("alien1_variant2.png").getImage()
        };
        Image[] alien1Images = {
                new ImageIcon("alien2_variant1.png").getImage(),
                new ImageIcon("alien2_variant2.png").getImage()
        };
        Image[] alien2Images = {
                new ImageIcon("alien3_variant1.png").getImage(),
                new ImageIcon("alien3_variant2.png").getImage()
        };

        // Loop to create the enemies in a grid formation
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 11; col++) {
                int x = startX + (col * (40 + gap));
                if (row == 0) {
                    x += 10;  // Shift to top row since images aren't the same size
                }

                int y = startY + (row * (40 + gap));

                Image[] enemyImages;
                int width;
                int height;

                // Pass in images and hitboxes based on row
                if (row == 0) {
                    enemyImages = alien1Images; // First row enemies
                    width = alien1Images[0].getWidth(null);
                    height = alien1Images[0].getHeight(null);
                } else if (row == 1 || row == 2) {
                    enemyImages = alien2Images; // Second and third row enemies
                    width = alien2Images[0].getWidth(null);
                    height = alien2Images[0].getHeight(null);
                } else {
                    enemyImages = alien3Images; // Fourth and fifth row enemies
                    width = alien3Images[0].getWidth(null);
                    height = alien3Images[0].getHeight(null);
                }

                // Create and add each enemy
                enemies.add(new Enemy(x, y, enemyImages, width, height));
            }
        }
    }


    // Method for enemy shooting
    private void enemyShooting() {
        for (Enemy enemy : enemies) {
            // Random chance for each enemy to shoot
            if (Math.random() < 0.0005){
                int bulletX = enemy.getX() + enemy.getWidth() / 2;
                int bulletY = enemy.getY() + enemy.getHeight();
                enemyBullets.add(new EnemyBullet(bulletX, bulletY)); // Create and add enemy bullet
            }
        }
    }
    public void moveEnemies() {
        enemyMoveTickCounter+=10;
        // Only move enemies at certain ticks
        if (enemyMoveTickCounter >= enemyMoveTickLimit) {
            enemyMoveTickCounter = 0; // Reset the counter
            boolean hitEdge = false; // Keeps track if enemies have hit an edge

            // Play the current enemy movement sound
            enemyMovementSounds[soundIndex].play();
            // Update sound index to loop through sounds
            if (soundIndex == enemyMovementSounds.length - 1) {
                soundIndex = 0;  // Reset to the first sound
            } else {
                soundIndex++;  // Otherwise, just increase by 1
            }

            // Check if any enemy hits the edge
            for (Enemy enemy : enemies) {
                if (direction == 1 && enemy.getX() + enemy.getWidth() >=1004) { // Right edge
                    hitEdge = true;
                    direction = -1; // Change direction to left
                } else if (direction == -1 && enemy.getX() <= 20) { // Left edge
                    hitEdge = true;
                    direction = 1; // Change direction to right
                }

                if (enemy.getY() + enemy.getHeight() >= 700) {
                    screen = END; // Set screen to end if enemy reaches the bottom
                    stopAllSounds();
                }
            }

            // Move enemies based on direction and if edge is hit
            if (hitEdge) {
                for (Enemy enemy : enemies) {
                    enemy.moveDown(); // Move down if hit edge
                }
                enemyMoveTickLimit-=10; // Decrease tick limit so the enemies move faster every time they move down
            } else {
                for (Enemy enemy : enemies) {
                    // Move left or right depending on value of direction variable
                    if (direction == 1) {
                        enemy.moveRight();
                    } else {
                        enemy.moveLeft();
                    }
                    enemy.alternateImage(); // Alternate enemy image every tick
                }
            }
        }
    }

    private void startDeathAnimation() {

        deathAnimationCounter = 0; // Reset the counter
        deathAnimationTimer = new Timer(100, new ActionListener() { // Set the timer to switch images every 100 ms
            @Override
            public void actionPerformed(ActionEvent e) {
                deathAnimationCounter++;
                if (deathAnimationCounter >= deathAnimationLimit) {
                    isDead = false; // Reset the death state
                    player.setPosition(50,780);
                    deathAnimationTimer.stop(); // Stop the animation timer
                }
            }
        });
        deathAnimationTimer.start(); // Start the death animation timer
    }

    // Method to check collisions between all game objects
    private void checkCollisions() {
        // Arraylists to track things that need to be removed at once
        ArrayList<PlayerBullet> bulletsToRemove = new ArrayList<>();
        ArrayList<Enemy> enemiesToRemove = new ArrayList<>();
        ArrayList<EnemyBullet> enemyBulletsToRemove = new ArrayList<>();

        // Check collisions between player bullets and enemies
        for (PlayerBullet bullet : playerBullets) {
            for (Enemy enemy : enemies) {
                if (bullet.getRect().intersects(enemy.getRect())) {
                    enemyMoveTickLimit-=3;
                    enemydeath.play();

                    explosionX = enemy.getX(); // Position for enemy explosion image
                    explosionY = enemy.getY();
                    explosionVisible = true; // Make explosion visible

                    // Update currentScore based on enemy row
                    if (enemies.indexOf(enemy) < 11) {
                        currentScore += 40;
                    } else if (enemies.indexOf(enemy) < 33) {
                        currentScore += 20;
                    } else {
                        currentScore += 10;
                    }
                    // Add the bullet and enemy to arraylist to remove all at once
                    bulletsToRemove.add(bullet);
                    enemiesToRemove.add(enemy);
                }
            }
        }

        // Check collisions between player bullets and the UFO
        for (PlayerBullet bullet : playerBullets) {
            if (bullet.getRect().intersects(ufo.getRect()) && ufo.isVisible()) {
                enemydeath.play();
                currentScore += ufo.getRandomScore(); // Update currentScore
                bulletsToRemove.add(bullet); // Add bullet to arraylist
                ufo.setVisible(false); // Set ufo to invisible
                ufoSound1.stop(); // Stop ufo sound effects when hit
                ufoSound2.stop();
            }
        }


        // Check collisions for player bullets with shields
        for (PlayerBullet bullet : playerBullets) {
            for (Shield shield : shields) {
                for (int row = 0; row < shield.drawshield.length; row++) {
                    for (int col = 0; col < shield.drawshield[row].length; col++) {
                        Rectangle tempBlock = shield.getRect(row, col);
                        if (tempBlock != null && bullet.getRect().intersects(tempBlock)) {
                            shield.hitBlock(row, col); // Calls hitBlock() in shield class to remove the blocks
                            bulletsToRemove.add(bullet); // Add to arraylist to be removed
                        }
                    }
                }
            }
        }

        // Check enemy bullets hitting player
        for (EnemyBullet enemyBullet : enemyBullets) {
            if (enemyBullet.getRect().intersects(player.getRect())) {
                playerdeath.play();
                enemyBulletsToRemove.add(enemyBullet); // Add to arraylist to be removed
                lives--; // Decrease lives
                if (lives <= 0) {
                    stopAllSounds(); // Stop all sound effects
                    playerdeath.stop();
                    game_over_sound.play();
                    screen = END; // End the game if lives are 0
                } else {
                    isDead = true; // Set player as dead
                    stopAllSounds(); // Stop all sound effects (other than the player death sound effect)
                    startDeathAnimation(); // Start death animation
                }
            }
        }

        // Check enemy bullets hitting shields
        for (EnemyBullet enemyBullet : enemyBullets) {
            for (Shield shield : shields) {
                for (int row = 0; row < shield.drawshield.length; row++) {
                    for (int col = 0; col < shield.drawshield[row].length; col++) {
                        Rectangle tempBlock = shield.getRect(row, col);
                        if (tempBlock != null && enemyBullet.getRect().intersects(tempBlock)) {
                            shield.hitBlock(row, col); // Calls hitBlock() in shield class to remove the blocks
                            enemyBulletsToRemove.add(enemyBullet); // Add to arraylist to be removed
                        }
                    }
                }
            }
        }

        // Clear all visible bullets when player dies
        if(isDead){
            enemyBullets.clear();
            playerBullets.clear();
        }

        // Stop ufo sound effects if its not visible
        if(!ufo.isVisible()){
            ufoSound1.stop();
            ufoSound2.stop();
        }
        // Remove all bullets and enemies from to be removed arraylists
        enemyBullets.removeAll(enemyBulletsToRemove);
        playerBullets.removeAll(bulletsToRemove);
        enemies.removeAll(enemiesToRemove);
    }

    // Method to stop all sound effects from the game
    private void stopAllSounds() {
        for (SoundEffect sound : enemyMovementSounds) {
            sound.stop();
        }
        ufoSound1.stop();
        ufoSound2.stop();
        playershoot.stop();
        enemydeath.stop();
    }


    // Method to check if a level is completed and if level 2 has been beat
    private void checkLevelComp() {
        if (enemies.isEmpty()) { // Check if all enemies are defeated
            level++; // Move to the next level
            if (level > 2) { // Player has beat the game, go to victory screen
                stopAllSounds(); // Stop all sound effects
                playerdeath.stop();
                victory_sound.play();
                screen = VICTORY;
            } else {
                createEnemies(); // Create enemies for the new level
            }
        }
    }


    // Method to move all game objects
    public void move() {
        if (screen == GAME) {
            if (!isDead) { // Only move if the player is not dead
                player.move(keys);
                checkCollisions();
                checkLevelComp();
                moveEnemies();
                enemyShooting();
                ufo.move();


                // Move player bullets
                for (int i = playerBullets.size() - 1; i >= 0; i--) {
                    PlayerBullet b = playerBullets.get(i);
                    b.move();
                    if (!b.isVisible()) {
                        playerBullets.remove(i); // Remove the bullet if not visible(off the screen)
                    }
                }

                // Move enemy bullets
                for (int i = enemyBullets.size() - 1; i >= 0; i--) {
                    EnemyBullet b = enemyBullets.get(i);
                    b.move();
                    if (!b.isVisible()) {
                        enemyBullets.remove(i); // Remove the bullet if not visible(off the screen)
                    }
                }

                // Check if the ufo is visible
                if (!ufo.isVisible()) {
                    ufoSpawnCounter++;
                    if (ufoSpawnCounter >= ufoSpawnLimit) { // If the time has come to spawn a new ufo, spawn it
                        ufo.spawn();
                        // Reset counter and continuously play ufo sound effect until stopped
                        ufoSpawnCounter = 0;
                        ufoSound1.loop();
                        ufoSound2.loop();
                    }
                }

                // Check if the explosion is visible
                if (explosionVisible) {
                    explosionCounter++;
                    if (explosionCounter >= explosionLimit) {
                        explosionVisible = false; // Hide explosion after the set duration
                        explosionCounter = 0; // Reset the counter
                    }
                }
            }
        }
    }

    // Mr. Mckenzie Code
    public void update() {
        mouse = MouseInfo.getPointerInfo().getLocation();
        Point offset = getLocationOnScreen();
        mouse.translate(-offset.x, -offset.y);
    }



    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        update();

    }

    @Override
    public void keyReleased(KeyEvent ke) {
        int key = ke.getKeyCode();
        keys[key] = false;
    }

    @Override
    public void keyPressed(KeyEvent ke) {
        int key = ke.getKeyCode();
        keys[key] = true;

        if (key == KeyEvent.VK_SPACE) {
            if(!isDead) {
                firePlayerBullet(); // Fire a bullet if space is pressed
            }
        }
    }

    @Override
    public void keyTyped(KeyEvent ke) {
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
        // If play game button is pressed on intro screen, go to game
        if (screen == INTRO && startButton.contains(e.getPoint())) {
            screen = GAME;
        }
        // If play again button is pressed on game over screen, go to intro
        else if (screen == END && playAgainButton.contains(e.getPoint())) {
            stopAllSounds();
            resetGame();
            screen = INTRO;
        }
        // If play again button is pressed on victory screen, go to intro
        else if(screen == VICTORY && playAgainButton.contains(e.getPoint())){
            stopAllSounds();
            resetGame();
            screen = INTRO;

        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    // Method to paint all game objects
    @Override
    public void paint(Graphics g) {
        // Intro screen
        if (screen == INTRO) {
            g.drawImage(intro, 0, 0, null); // Background image
            g.setFont(customFont);
            g.setColor(Color.WHITE);
            g.drawString("High Score: " + highScore, 350, 600); // Displays high score

            // Changes button image depending on if mouse is over it
            if (startButton.contains(mouse)) {
                g.drawImage(introButtonDown, startButton.x, startButton.y, startButton.width, startButton.height, null);
            } else {
                g.drawImage(introButtonUp, startButton.x, startButton.y, startButton.width, startButton.height, null);
            }

        }
        // Game screen
        else if (screen == GAME) {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight()); // Solid background

            // Only draw player if not dead
            if (!isDead) {
                player.draw(g);
            }

            // Draw player bullets
            for (PlayerBullet b : playerBullets) {
                b.draw(g);
            }



            // Draw enemy bullets
            for (EnemyBullet bullet : enemyBullets) {
                bullet.draw(g);
            }

            // Draw shields
            for (Shield shield : shields) {
                shield.draw(g);
            }

            // Draw enemies
            for (Enemy enemy : enemies) {
                enemy.draw(g);
            }

            // Draw lives
            for (int i = 0; i < lives; i++) {
                g.drawImage(player.image, 775 + i * (player.getWidth() + 5), 10, null);
            }

            // Draw UFO if visible
            if (ufo.isVisible()) {
                ufo.draw(g);
            }

            // Draw explosion image if visible
            if (explosionVisible) {
                g.drawImage(explosionImage, explosionX, explosionY, null);
            }

            // Draw currentScore and lives
            g.setFont(customFont);
            g.setColor(Color.WHITE);
            g.drawString("LIVES", 630, 50);
            g.drawString("Score", 10, 50);
            g.drawString("LEVEL: " + level, 300, 50);
            // Draw actual currentScore in green
            g.setColor(Color.GREEN);
            g.drawString("" + currentScore, 150, 50);
            // If player is dead, draw death animation on top
            if (isDead) {
                // Track which image to display
                int totalFrames = deathAnimationLimit / 2;  // Number of frames for each image phase
                int currentFrame = deathAnimationCounter % totalFrames;  // Get the current frame in the cycle

                int imageIndex;
                if (currentFrame < totalFrames / 2) {
                    imageIndex = 0;  // Use the first image
                } else {
                    imageIndex = 1;  // Use the second image
                }

                // Draw the current death image at the player's position
                g.drawImage(deathImages[imageIndex], player.getX(), player.getY(), null);
                ufo.setVisible(false); // Hide ufo
            }
        }

        // Victory Screen
        else if (screen == VICTORY) {
            // Update highscore if currentScore is higher
            if(currentScore > highScore){
                highScore = currentScore;
                saveHighScore();
            }
            g.drawImage(victoryscreen, 0,0,null); // Background
            g.setFont(customFont);
            g.setColor(Color.WHITE);
            g.drawString("Final Score:" + currentScore, 350,600); // Displays the player's final score
            // Changes button image depending on if mouse is over it
            if (playAgainButton.contains(mouse)) {
                g.drawImage(victoryButtonDown, playAgainButton.x, playAgainButton.y, playAgainButton.width, playAgainButton.height, null);
            } else {
                g.drawImage(victoryButtonUp, playAgainButton.x, playAgainButton.y, playAgainButton.width, playAgainButton.height, null);
            }
        }

        // End screen
        else if (screen == END) {
            // Update highscore if currentScore is higher
            if(currentScore > highScore){
                highScore = currentScore;
                saveHighScore();
            }
            g.drawImage(gameOver, 0, 0, null); // Background
            g.setFont(customFont);
            g.setColor(Color.WHITE);
            g.drawString("Final Score:" + currentScore, 350,600); // Displays the player's final score
            // Changes button image depending on if mouse is over its
            if (playAgainButton.contains(mouse)) {
                g.drawImage(gameOverButtonDown, playAgainButton.x, playAgainButton.y, playAgainButton.width, playAgainButton.height, null); // Button image when hovered
            } else {
                g.drawImage(gameOverButtonUp, playAgainButton.x, playAgainButton.y, playAgainButton.width, playAgainButton.height, null); // Default button image
            }
        }
    }

    public static void main(String[] arguments) {
        new Space_Invaders();
    }
}
