// PlayerBullet.java
// Zach Bai

import java.awt.*;
public class PlayerBullet {
    // Fields
    private int x, y;
    private int speed = 25;
    private int width = 5, height = 20;
    private boolean visible; // Tracks if bullet is visible

    // Constructor
    public PlayerBullet(int x, int y) {
        this.x = x;
        this.y = y;
        this.visible = true; // Bullet is visible default
    }

    public void move() {
        y -= speed; // Update position
        if (y < 0) {
            visible = false; // Set to invisble when it goes off the screen
        }
    }

    // Method to draw the bullet
    public void draw(Graphics g) {
        if (visible) {
            g.setColor(Color.WHITE);
            g.fillRect(x, y, width, height);
        }
    }

    // Method to check if bullet is visible or not
    public boolean isVisible() {
        return visible;
    }

    // Method to get the rectangle for collisions
    public Rectangle getRect() {
        return new Rectangle(x, y, width, height);
    }
}