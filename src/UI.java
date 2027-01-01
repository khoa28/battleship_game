import javax.swing.*;
import javax.swing.border.EtchedBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.Map;

public class UI {
    private static final Map<String, Image> CACHE = new HashMap<>();

    public static Image image(String name) {
        return CACHE.computeIfAbsent(name, n -> {
            var url = UI.class.getResource("/images/" + n);
            if (url == null) throw new IllegalStateException("Missing image: /images/" + n);
            return new ImageIcon(url).getImage();
        });
    }

    public static JButton button(String text, int x, int y, Color bg) {
        JButton b = new JButton(text);
        b.setBounds(x, y, 300, 80);
        b.setFont(new Font("Times New Roman", Font.BOLD, 30));
        b.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.RAISED));
        b.setForeground(Color.BLACK);
        if (bg == null) b.setContentAreaFilled(false);
        else b.setBackground(bg);
        return b;
    }

    /** Primary gold gradient button matching the Start Menu style. */
    public static JButton primaryButton(String text, int x, int y, int w, int h, int fontSize) {
        return styledButton(
                text, x, y, w, h, fontSize,
                new Color(255, 214, 70),
                new Color(240, 150, 20),
                new Color(12, 24, 48),
                new Color(255, 240, 150),
                new Color(255, 232, 110),
                new Color(255, 175, 40)
        );
    }

    /** Secondary midnight-navy button with gold border matching the Start Menu style. */
    public static JButton secondaryButton(String text, int x, int y, int w, int h, int fontSize) {
        return styledButton(
                text, x, y, w, h, fontSize,
                new Color(14, 34, 72, 225),
                new Color(6, 18, 42, 235),
                Color.WHITE,
                new Color(255, 205, 65),
                new Color(26, 58, 112, 235),
                new Color(12, 32, 68, 240)
        );
    }

    /** Accent coral-red button in the same rounded style. */
    public static JButton dangerButton(String text, int x, int y, int w, int h, int fontSize) {
        return styledButton(
                text, x, y, w, h, fontSize,
                new Color(245, 95, 75),
                new Color(195, 45, 35),
                Color.WHITE,
                new Color(255, 200, 180),
                new Color(255, 120, 95),
                new Color(215, 60, 48)
        );
    }

    public static JButton styledButton(
            String text,
            int x, int y, int w, int h,
            int fontSize,
            Color topColor, Color bottomColor,
            Color textColor, Color borderColor,
            Color hoverTop, Color hoverBottom
    ) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            private boolean pressed = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        pressed = false;
                        repaint();
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        pressed = true;
                        repaint();
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        pressed = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                boolean enabled = isEnabled();
                int offsetY = (enabled && pressed) ? 2 : 0;
                int shadowOffset = (enabled && pressed) ? 2 : 5;
                int btnW = getWidth() - 6;
                int btnH = getHeight() - 6;
                int arc = Math.min(20, Math.max(12, btnH / 2));

                if (!enabled) {
                    g2.setComposite(AlphaComposite.SrcOver.derive(0.42f));
                }

                // Soft drop shadow
                g2.setColor(new Color(0, 0, 0, 140));
                g2.fill(new RoundRectangle2D.Double(3, shadowOffset, btnW, btnH, arc, arc));

                // Button gradient fill
                Color c1 = (enabled && hovered) ? hoverTop : topColor;
                Color c2 = (enabled && hovered) ? hoverBottom : bottomColor;
                GradientPaint gp = new GradientPaint(0, offsetY, c1, 0, offsetY + btnH, c2);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Double(3, offsetY, btnW, btnH, arc, arc));

                // Subtle top highlight sheen
                g2.setColor(new Color(255, 255, 255, (enabled && hovered) ? 75 : 45));
                g2.fill(new RoundRectangle2D.Double(5, offsetY + 2, btnW - 4, btnH * 0.42, arc - 4, arc - 4));

                // Crisp outer border
                g2.setColor((enabled && hovered) ? Color.WHITE : borderColor);
                g2.setStroke(new BasicStroke(2.5f));
                g2.draw(new RoundRectangle2D.Double(3, offsetY, btnW, btnH, arc, arc));

                // Centered text with slight shadow
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int tx = 3 + (btnW - fm.stringWidth(getText())) / 2;
                int ty = offsetY + (btnH - fm.getHeight()) / 2 + fm.getAscent();

                g2.setColor(new Color(0, 0, 0, 90));
                g2.drawString(getText(), tx + 1, ty + 2);
                g2.setColor(textColor);
                g2.drawString(getText(), tx, ty);

                g2.dispose();
            }
        };

        btn.setBounds(x, y, w, h);
        btn.setFont(new Font("Times New Roman", Font.BOLD, fontSize));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void drawCover(Graphics g, Image img, Component c) {
        int iw = img.getWidth(null), ih = img.getHeight(null);
        if (iw <= 0 || ih <= 0) return;
        double scale = Math.max((double) c.getWidth() / iw, (double) c.getHeight() / ih);
        int w = (int) (iw * scale), h = (int) (ih * scale);
        g.drawImage(img, (c.getWidth() - w) / 2, (c.getHeight() - h) / 2, w, h, c);
    }
}
