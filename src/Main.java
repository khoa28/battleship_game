import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("BATTLESHIPS GAME");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setIconImage(UI.image("logo.png"));

            CardLayout cards = new CardLayout();
            JPanel root = new JPanel(cards);
            root.setPreferredSize(new Dimension(1300, 720));

            GameScreen gameScreen = new GameScreen(cards, root);
            EndGame endGame = new EndGame(cards, root, gameScreen::resetGame);
            gameScreen.setEndGame(endGame);

            root.add(new StartMenu(cards, root), "MENU");
            root.add(gameScreen, "GAME");
            root.add(new GuideScreen(cards, root), "GUIDE");
            root.add(endGame, "END");

            frame.setContentPane(root);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);
            frame.setVisible(true);
            cards.show(root, "MENU");
        });
    }
}
