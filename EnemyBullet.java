// EnemyBullet.java
// Zach Bai

import java.awt.*;

public class EnemyBullet {
    // Fields
    private int x, y;
    private int speed = 10;
    private int width = 5, height = 10;
    private boolean visible; // Keeps track if the bullet is visible

    // Constructor
    public EnemyBullet(int x, int y) {
        this.x = x;
        this.y = y;
        this.visible = true;
    }

    // Method to move the bullet and check if its off the screen
    public void move() {
        y += speed;
        if (y > 896) {
            visible = false;
        }
    }

    // Draw the bullet on the screen if its visible
    public void draw(Graphics g) {
        if (visible) {
            g.setColor(Color.YELLOW);
            g.fillRect(x, y, width, height);
        }
    }

    // Method to check if a bullet is visible
    public boolean isVisible() {
        return visible;
    }

    // Method to get the bullet's rectangle for collisions
    public Rectangle getRect() {
        return new Rectangle(x, y, width, height);
    }
}