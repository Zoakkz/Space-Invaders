// Shield.java
// Zach Bai

import java.awt.*;
import java.util.ArrayList;

public class Shield {

    // Fields
    public int[][] drawshield;
    private int x, y;
    private int blockSize = 7; // Size of each block

    // Constructor
    public Shield(int x, int y) {
        this.x = x;
        this.y = y;
        this.drawshield = new int[][]{ // 1 is a block, 0 is nothing
                {0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0},
                {0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0},
                {0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0},
                {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
                {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
                {1, 1, 1, 1, 1, 1, 1, 0, 0, 1, 1, 1, 1, 1, 1, 1},
                {1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1},
                {1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1},
                {1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1},
                {1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1},
                {1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1}
        };
    }

    // Method to draw the shield
    public void draw(Graphics g) {
        // Loop through the 2d array of the shield
        for (int row = 0; row < drawshield.length; row++) {
            for (int col = 0; col < drawshield[row].length; col++) {
                // If there is a block at this position, draw it
                if (drawshield[row][col] == 1) {
                    g.setColor(Color.GREEN); // Color of the shield blocks
                    g.fillRect(x + col * blockSize, y + row * blockSize, blockSize, blockSize);
                }
            }
        }
    }

    // Method to get the rectangle for a specific block, for collisions
    public Rectangle getRect(int row, int col) {
        if (drawshield[row][col] == 1) {
            return new Rectangle(x + col * blockSize, y + row * blockSize, blockSize, blockSize);
        }
        return null; // Returns null if there is no block there
    }

    // Method to remove blocks
    public void hitBlock(int row, int col) {
        if (drawshield[row][col] == 1) {
            drawshield[row][col] = 0; // Remove the initial block

            int surrounding = 2; // Number of surrounding blocks to remove
            int[][] directions = {
                    {-1, 0}, {1, 0}, {0, -1}, {0, 1}, // Up, Down, Left, Right
                    {-1, -1}, {-1, 1}, {1, -1}, {1, 1} // Diagonal directions
            };

            ArrayList<int[]> availableBlocks = new ArrayList<>(); // Arraylist to store surrounding blocks to remove

            // Check each direction for valid blocks that can also be removed
            for (int[] direction : directions) {
                int newRow = row + direction[0];
                int newCol = col + direction[1];
                // Make sure the new position is within bounds and contains a block
                if (newRow >= 0 && newRow < drawshield.length &&
                        newCol >= 0 && newCol < drawshield[0].length &&
                        drawshield[newRow][newCol] == 1) {
                    availableBlocks.add(new int[]{newRow, newCol}); // Add it
                }
            }

            // Randomly remove surrounding blocks
            for (int i = 0; i < surrounding && !availableBlocks.isEmpty(); i++) {
                int index = (int) (Math.random() * availableBlocks.size());
                int[] toRemove = availableBlocks.remove(index);

                int removeRow = toRemove[0];
                int removeCol = toRemove[1];

                // Check if the position is still valid and contains a block before removing
                if (drawshield[removeRow][removeCol] == 1) {
                    drawshield[removeRow][removeCol] = 0; // Remove the block
                }
            }
        }
    }
}