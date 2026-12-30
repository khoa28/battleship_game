import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

/** Draws a Board (Fleet + attack marks) on a 10x10 grid. Holds no game state of its own. */
public class BoardPanel extends GridPanel {
    private static final Color VALID = new Color(0, 200, 0, 110);
    private static final Color INVALID = new Color(220, 0, 0, 110);
    private static final Color HIT_COLOR = new Color(220, 30, 30, 185);
    private static final Color SUNK_OUTLINE = new Color(255, 215, 0, 220);
    private static final Color MISS_COLOR = new Color(220, 240, 255, 210);

    private final Board board;
    private final boolean showShips;                 // false for the enemy board (except sunk ships)
    private final Map<ShipType, ShipSprite> sprites = new EnumMap<>(ShipType.class);

    private Ship preview;                            // ship being placed, not yet in the fleet
    private boolean previewValid;

    public BoardPanel(Board board, boolean showShips) {
        super(board.getSize(), board.getSize());
        this.board = board;
        this.showShips = showShips;
        for (ShipType type : ShipType.values()) {
            sprites.put(type, new ShipSprite(type));
        }
    }

    public void setPreview(Ship ship, boolean valid) {
        this.preview = ship;
        this.previewValid = valid;
        repaint();
    }

    public void clearPreview() {
        this.preview = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawBackground(g2);

        // Draw own ships, or reveal enemy ships once they are sunk
        for (Ship ship : board.getFleet().getShips()) {
            if (showShips || ship.isSunk()) {
                drawShip(g2, ship);
            }
        }

        if (preview != null) {
            drawPreview(g2);
        }

        drawLines(g2);
        drawAttackMarks(g2);

        // Highlight sunk ships with a gold border
        for (Ship ship : board.getFleet().getShips()) {
            if (ship.isSunk()) {
                drawSunkOutline(g2, ship);
            }
        }
    }

    private void drawShip(Graphics2D g, Ship ship) {
        Coordinate origin = ship.getOrigin();
        int size = GameConfig.CELL_SIZE;
        sprites.get(ship.getType()).draw(g, ship.getOrientation(), size,
                origin.getColumn() * size, origin.getRow() * size);
    }

    private void drawPreview(Graphics2D g) {
        Graphics2D copy = (Graphics2D) g.create();
        copy.setComposite(AlphaComposite.SrcOver.derive(0.6f));
        drawShip(copy, preview);

        int size = GameConfig.CELL_SIZE;
        copy.setComposite(AlphaComposite.SrcOver);
        copy.setColor(previewValid ? VALID : INVALID);
        for (Coordinate c : preview.getCoordinates()) {
            if (c.getRow() >= 0 && c.getRow() < rows && c.getColumn() >= 0 && c.getColumn() < cols) {
                copy.fillRect(c.getColumn() * size, c.getRow() * size, size, size);
            }
        }
        copy.dispose();
    }

    private void drawAttackMarks(Graphics2D g) {
        int size = GameConfig.CELL_SIZE;

        // Miss marks: white/ice dot
        g.setColor(MISS_COLOR);
        for (Coordinate c : board.getMissCells()) {
            int x = c.getColumn() * size;
            int y = c.getRow() * size;
            int r = 12;
            g.fillOval(x + (size - r) / 2, y + (size - r) / 2, r, r);
        }

        // Hit marks: red fill + white X (per specification: HIT cell displays red)
        for (Coordinate c : board.getHitCells()) {
            int x = c.getColumn() * size;
            int y = c.getRow() * size;
            g.setColor(HIT_COLOR);
            g.fillRect(x + 2, y + 2, size - 4, size - 4);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(3));
            g.drawLine(x + 9, y + 9, x + size - 9, y + size - 9);
            g.drawLine(x + size - 9, y + 9, x + 9, y + size - 9);
        }
    }

    private void drawSunkOutline(Graphics2D g, Ship ship) {
        int size = GameConfig.CELL_SIZE;
        Coordinate origin = ship.getOrigin();
        int x = origin.getColumn() * size;
        int y = origin.getRow() * size;
        int w = ship.getOrientation() == Orientation.HORIZONTAL ? ship.getType().getSize() * size : size;
        int h = ship.getOrientation() == Orientation.VERTICAL ? ship.getType().getSize() * size : size;
        g.setColor(SUNK_OUTLINE);
        g.setStroke(new BasicStroke(3));
        g.drawRect(x + 1, y + 1, w - 2, h - 2);
    }
}
