// Space_Invaders.java
// Zach Bai
// This is a recreation of the game "Space Invaders".
import javax.swing.*;

public class Space_Invaders extends JFrame{
    GamePanel game= new GamePanel();

    public Space_Invaders() {
        super("Space Invaders");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        add(game);
        pack();
        setVisible(true);
    }

    public static void main(String[] arguments) {
        new Space_Invaders();
    }
}



