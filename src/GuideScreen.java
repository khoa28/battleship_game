import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class GuideScreen extends JPanel {
        private Image backgroundImage;
        private JLabel text;
        private JButton back;

        public GuideScreen(CardLayout cards, JPanel root) {
            URL imageURL = getClass().getResource("/images/GuideScreenBackground.png");

            if (imageURL != null) {
                backgroundImage = new ImageIcon(imageURL).getImage();
            } else {
                System.out.println("Background image not found!");
            }
            setLayout(null);

        text = new JLabel("<html><div style= 'text-align:center;'>"

                + "<h1>HOW TO PLAY</h1>"

                + "<b>1. Place Your Ships:</b><br>"
                + "Arrange all 5 ships on your board and choose their positions wisely.<br><br>"

                + "<b>2. Get Ready:</b><br>"
                + "Click the \"READY\" button once all your ships are placed.<br><br>"

                + "<b>3. Attack Your Opponent:</b><br>"
                + "Take turns selecting positions on your opponent's board to fire.<br><br>"

                + "<b>4. Track Your Shots:</b><br>"
                + "Remember previous hits and misses to improve your next attacks.<br><br>"

                + "<b>5. Win the Game:</b><br>"
                + "Sink all of your opponent's ships to claim victory!"

                + "</div></html>");

        text.setForeground(Color.WHITE);
        text.setHorizontalAlignment(SwingConstants.CENTER);
        text.setFont(new Font("Times New Roman", Font.PLAIN, 21));

        back = UI.primaryButton("BACK", 500, 590, 300, 74, 30);
        back.addActionListener(e -> cards.show(root, "MENU"));

        add(text);
        add(back);
    }

    @Override
    public void doLayout() {
        super.doLayout();

        int panelWidth = 780;
        int panelX = (getWidth() - panelWidth) / 2;

    // Center the instruction text inside the panel
        text.setBounds(panelX + 20, 35, panelWidth - 40, 450);

        back.setBounds((getWidth() - 300) / 2, 590, 300, 80);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        if (backgroundImage != null) {
            g2.drawImage(
                backgroundImage,
                0, 0,
                getWidth(),
                getHeight(),
                this
            );
        }

        g2.setColor(new Color(0, 0, 0, 190));

        int panelWidth = 780;
        int panelHeight = 490;

        int x = (getWidth() - panelWidth) / 2;
        int y = 10;

        g2.fillRect(x, y, panelWidth, panelHeight);

        g2.dispose();
    }
}