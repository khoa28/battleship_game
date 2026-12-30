import javax.swing.*;
import java.awt.*;

/** Base class for every grid-shaped panel: only knows about cells, never about ships. */
public abstract class GridPanel extends JPanel {
    static final Color WATER = new Color(45, 125, 190);

    protected final int rows;
    protected final int cols;

    protected GridPanel(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        setPreferredSize(new Dimension(cols * GameConfig.CELL_SIZE, rows * GameConfig.CELL_SIZE));
    }

    /** Pixel inside the panel -> cell, or null when the pixel is outside the grid. */
    public Coordinate cellAt(int px, int py) {
        if (px < 0 || py < 0) return null;
        int row = py / GameConfig.CELL_SIZE;
        int column = px / GameConfig.CELL_SIZE;
        if (row >= rows || column >= cols) return null;
        return new Coordinate(row, column);
    }

    protected void drawBackground(Graphics g) {
        g.setColor(WATER);
        g.fillRect(0, 0, cols * GameConfig.CELL_SIZE, rows * GameConfig.CELL_SIZE);
    }

    protected void drawLines(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int size = GameConfig.CELL_SIZE;
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        for (int r = 0; r <= rows; r++)
            g2.drawLine(0, r * size, cols * size, r * size);
        for (int c = 0; c <= cols; c++)
            g2.drawLine(c * size, 0, c * size, rows * size);
    }
}