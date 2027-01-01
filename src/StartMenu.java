import javax.swing.*;
import java.awt.*;

public class StartMenu extends JPanel {
    private static final int PANEL_W = 1300;
    private static final int PANEL_H = 720;

    private final Image background = UI.image("background.png");

    public StartMenu(CardLayout cards, JPanel root) {
        setLayout(null);
        setPreferredSize(new Dimension(PANEL_W, PANEL_H));

        JLabel name = new JLabel(new ImageIcon(UI.image("battle.png")));
        name.setBounds(250, 100, 1100, 263);

        JButton start = UI.primaryButton("START", 490, 395, 320, 74, 30);
        start.addActionListener(e -> cards.show(root, "GAME"));

        JButton guides = UI.secondaryButton("GUIDES", 490, 495, 320, 74, 30);
        guides.addActionListener(e -> cards.show(root, "GUIDE"));

        add(start);
        add(guides);
        add(name);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // 1. Background image
        UI.drawCover(g2, background, this);

        // 2. Dark navy overlay to tone down bright sky & clouds
        g2.setColor(new Color(4, 14, 34, 120));
        g2.fillRect(0, 0, w, h);

        // 3. Soft vertical vignette (darker top/bottom edges)
        GradientPaint topVignette = new GradientPaint(
                0, 0, new Color(2, 10, 26, 130),
                0, h * 0.45f, new Color(2, 10, 26, 0)
        );
        g2.setPaint(topVignette);
        g2.fillRect(0, 0, w, (int) (h * 0.45f));

        GradientPaint bottomVignette = new GradientPaint(
                0, h * 0.55f, new Color(2, 10, 26, 0),
                0, h, new Color(2, 10, 26, 140)
        );
        g2.setPaint(bottomVignette);
        g2.fillRect(0, (int) (h * 0.55f), w, (int) (h * 0.45f));

        // 4. Radial dark spotlight behind the logo & buttons so foreground pops
        float[] dist = {0.0f, 0.55f, 1.0f};
        Color[] glowColors = {
                new Color(4, 18, 44, 155),
                new Color(6, 22, 52, 70),
                new Color(6, 22, 52, 0)
        };
        RadialGradientPaint centerHalo = new RadialGradientPaint(
                w / 2f, h * 0.34f, w * 0.42f, dist, glowColors
        );
        g2.setPaint(centerHalo);
        g2.fillOval((int) (w * 0.08f), (int) (h * -0.08f), (int) (w * 0.84f), (int) (h * 0.84f));

        g2.dispose();
    }
}
