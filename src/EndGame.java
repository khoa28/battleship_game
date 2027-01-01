import javax.swing.*;
import java.awt.*;

public class EndGame extends JPanel {
    private final Image LoserBackground = UI.image("Loser.png");
    private final Image WinnerBackground = UI.image("Win.png");
    private final JLabel title = new JLabel("GAME OVER", SwingConstants.CENTER);
    private boolean playerWon = false;

    public EndGame(CardLayout cards, JPanel root, Runnable onPlayAgain) {
        setLayout(null);

        title.setFont(new Font("Times New Roman", Font.BOLD, 72));
        title.setForeground(Color.RED);
        title.setBackground(new Color(0, 0, 0, 190));
        title.setOpaque(true);
        title.setBounds(290, 110, 720, 220);

        JButton again = UI.primaryButton("Play Again", 490, 400, 320, 74, 30);
        again.addActionListener(e -> {
            if (onPlayAgain != null) onPlayAgain.run();
            cards.show(root, "GAME");
        });

        JButton menu = UI.secondaryButton("Back to Menu", 490, 500, 320, 74, 30);
        menu.addActionListener(e -> {
            if (onPlayAgain != null) onPlayAgain.run();
            cards.show(root, "MENU");
        });

        add(title);
        add(again);
        add(menu);
    }

    public void setResult(boolean playerWon) {
        this.playerWon = playerWon;
        if (playerWon) {
            title.setText("YOU WIN!");
            title.setForeground(new Color(255, 215, 0));
        } else {
            title.setText("GAME OVER");
            title.setForeground(new Color(255, 215, 0));
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!playerWon) {
            UI.drawCover(g, LoserBackground, this);
        } else {
            UI.drawCover(g, WinnerBackground, this);
        }
    }
}
