import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.AffineTransform;
import java.util.EnumMap;
import java.util.Map;

/**
 * UI-only class: draws one kind of ship. Knows nothing about hits, sunk or placement rules.
 * Depends on the model (ShipType, Orientation), never the other way around.
 */
public class ShipSprite {

    private static final Map<ShipType, String> FILES = new EnumMap<>(ShipType.class);

    static {
        FILES.put(ShipType.DESTROYER, "ship2.png");
        FILES.put(ShipType.CRUISER, "ship3.png");
        FILES.put(ShipType.SUBMARINE, "ship3.1.png");
        FILES.put(ShipType.BATTLESHIP, "ship4.png");
        FILES.put(ShipType.CARRIER, "ship5.png");
    }

    private final ShipType type;
    private final Image image;

    public ShipSprite(ShipType type) {
        this.type = type;
        this.image = UI.image(FILES.get(type));   // UI.image caches and throws if the file is missing
    }

    /**
     * Draws the ship inside the box whose top-left pixel is (x, y).
     * Horizontal box: size*cellSize wide, cellSize tall. Vertical box: the opposite.
     */
    public void draw(Graphics2D g, Orientation orientation, int cellSize, int x, int y) {
        int length = type.getSize() * cellSize;

        if (orientation == Orientation.HORIZONTAL) {
            g.drawImage(image, x, y, length, cellSize, null);
            return;
        }

        // Vertical: rotate the horizontal image 90 degrees clockwise around the box corner
        AffineTransform saved = g.getTransform();
        g.translate(x + cellSize, y);
        g.rotate(Math.PI / 2);
        g.drawImage(image, 0, 0, length, cellSize, null);
        g.setTransform(saved);
    }
}