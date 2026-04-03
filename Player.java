// Player.java
// Zach Bai

import javax.swing.*;
import java.awt.*;

public class Player{
    // Fields
    private int x, y, left, right;
    private int speed = 10;
    public Image image;

    // Constructor
    public Player(int x, int y, int left, int right){
        this.x = x;
        this.y = y;
        this.left = left;
        this.right = right;

        image = new ImageIcon("Player.png").getImage();
    }

    // Method to move the player based on pressed keys
    public void move(boolean[]keys){
        if(keys[left] && x > 20){
            x -= speed; // Left
        }
        if(keys[right] && x < 1004 - image.getWidth(null)){
            x += speed; // Right
        }
    }

    // Draw player on screen
    public void draw(Graphics g){
        g.drawImage(image, x,y,null);
        g.setColor(Color.WHITE);
        //g.drawRect(x,y+10,image.getWidth(null),image.getHeight(null)-10);
    }

    // Getter methods for player's x, y, height and rectangle(for collision)
    public int getX(){
        return x;
    }
    public int getY(){
        return y;
    }
    public int getWidth(){
        return image.getWidth(null);
    }
    public Rectangle getRect(){
        return new Rectangle(x,y+10,image.getWidth(null),image.getHeight(null)-10);
    }

    // Setter method to set the player's position
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

}