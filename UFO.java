// UFO.java
// Zach Bai

import javax.swing.*;
import java.awt.*;

public class UFO {
    // Fields
    private int x, y;
    private int speed = 5;
    private Image ufoImage;
    private boolean visible; // Keeps track of whether the ufo is on the screen or not
    private int screenWidth; // Screen width to determine if ufo goes off the screen

    // Constructor
    public UFO(String imagePath, int screenWidth) {
        this.ufoImage = new ImageIcon(imagePath).getImage(); // Ufo image
        this.y = 50; // Position it is at
        this.screenWidth = screenWidth;
        this.visible = false; // Initially, the ufo is invisible.
    }

    // Method to start the UFO on the left side
    public void spawn() {
        this.x = 0;
        this.visible = true; // Make the ufo visible
    }

    // Method to move the UFO across the screen
    public void move() {
        if (visible) {
            x += speed;
            // If UFO goes off the screen, hide it
            if (x > screenWidth) {
                visible = false;
            }
        }
    }

    // Method to draw the UFO
    public void draw(Graphics g) {
        if (visible) {
            g.drawImage(ufoImage, x, y, null);
        }
    }


    // Method to get the rectangle of the ufo for collisions
    public Rectangle getRect() {
        return new Rectangle(x, y, ufoImage.getWidth(null), ufoImage.getHeight(null));
    }

    // Generate a random score between 100 and 500 when hit
    public int getRandomScore() {
        return (int) (Math.random() * 5 + 1) * 50;
    }

    // Getter method to check if ufo is visible
    public boolean isVisible() {
        return visible;
    }

    // Setter method to set the visibility of the ufo
    public void setVisible(boolean visible) {
        this.visible = visible;
    }
}