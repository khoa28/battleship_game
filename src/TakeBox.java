import java.awt.*;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** The dock that shows ships not placed on the board yet. Pure UI: it only remembers which types are still in it. */
public class TakeBox extends GridPanel {
    private static final int ROWS = 3;
    private static final int COLS = 8;

    // Top-left cell of each ship's slot (all ships lie horizontally in the dock)
    private static final Map<ShipType, Coordinate> SLOTS = new EnumMap<>(ShipType.class);

    static {
        SLOTS.put(ShipType.DESTROYER, new Coordinate(0, 0));
        SLOTS.put(ShipType.CRUISER, new Coordinate(0, 3));
        SLOTS.put(ShipType.SUBMARINE, new Coordinate(1, 0));
        SLOTS.put(ShipType.BATTLESHIP, new Coordinate(1, 4));
        SLOTS.put(ShipType.CARRIER, new Coordinate(2, 0));
    }

    private final Set<ShipType> available = EnumSet.allOf(ShipType.class);
    private final Map<ShipType, ShipSprite> sprites = new EnumMap<>(ShipType.class);

    public TakeBox() {
        super(ROWS, COLS);
        for (ShipType type : ShipType.values()) {
            sprites.put(type, new ShipSprite(type));
        }
    }

    public boolean contains(ShipType type) {
        return available.contains(type);
    }

    public void remove(ShipType type) {
        available.remove(type);
        repaint();
    }

    public void putBack(ShipType type) {
        available.add(type);
        repaint();
    }

    public void clearAll() {
        available.clear();
        repaint();
    }

    public void resetAll() {
        available.clear();
        available.addAll(EnumSet.allOf(ShipType.class));
        repaint();
    }

    /** Which ship is under this pixel? Null when none (use it to pick a ship up). */
    public ShipType typeAt(int px, int py) {
        Coordinate cell = cellAt(px, py);
        if (cell == null) return null;
        for (ShipType type : available) {
            Coordinate slot = SLOTS.get(type);
            boolean sameRow = cell.getRow() == slot.getRow();
            boolean inside = cell.getColumn() >= slot.getColumn()
                    && cell.getColumn() < slot.getColumn() + type.getSize();
            if (sameRow && inside) return type;
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        drawBackground(g2);

        int size = GameConfig.CELL_SIZE;
        for (ShipType type : available) {
            Coordinate slot = SLOTS.get(type);
            sprites.get(type).draw(g2, Orientation.HORIZONTAL, size,
                    slot.getColumn() * size, slot.getRow() * size);
        }
        drawLines(g2);
    }
}