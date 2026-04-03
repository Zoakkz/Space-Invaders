// Enemy.java
// Zach Bai

import java.awt.*;

public class Enemy {
    // Fields
    private int x, y, width, height;
    private int speed = 10;
    private Image[] images;
    private int currentVariant; // Index to track current image variant (for animation)

    // Constructor
    public Enemy(int x, int y, Image[] images, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.images = images;
    }

    // Methods to move the enemies right, left, and down
    public void moveRight() {
        x += speed;
    }

    public void moveLeft() {
        x -= speed;
    }

    public void moveDown() {
        y += 50;
    }

    // Method to draw the enemy on screen using the current image variant
    public void draw(Graphics g) {
        g.drawImage(images[currentVariant], x, y, null);
        //g.drawRect(x,y,width,height);
    }

    // Getter methods for the x, y, width, height, and rectangle (for collision detection)
    public Rectangle getRect() {
        return new Rectangle(x, y, width, height);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    // Method to alternate the enemy's image
    public void alternateImage() {
        // Toggle between image variants
        currentVariant = (currentVariant == 0) ? 1 : 0;
    }
}
