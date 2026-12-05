import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

/** Draws a Fleet on a 10x10 grid. Holds no ship state of its own: the Fleet is the single source of truth. */
public class BoardPanel extends GridPanel {
    private static final Color VALID = new Color(0, 200, 0, 110);
    private static final Color INVALID = new Color(220, 0, 0, 110);

    private final Fleet fleet;
    private final boolean showShips;                 // false for the enemy board
    private final Map<ShipType, ShipSprite> sprites = new EnumMap<>(ShipType.class);

    private Ship preview;                            // ship being dragged, not yet in the fleet
    private boolean previewValid;

    public BoardPanel(Fleet fleet, boolean showShips) {
        super(GameConfig.BOARD_SIZE, GameConfig.BOARD_SIZE);
        this.fleet = fleet;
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
        drawBackground(g2);

        if (showShips) {
            for (Ship ship : fleet.getShips()) {
                drawShip(g2, ship);
            }
        }
        if (preview != null) {
            drawPreview(g2);
        }
        drawLines(g2);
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
            copy.fillRect(c.getColumn() * size, c.getRow() * size, size, size);
        }
        copy.dispose();
    }
}