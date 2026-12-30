import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Ship {
    private final ShipType type;
    private final Set<Coordinate> coordinates;
    private final Orientation orientation;
    private final Set<Coordinate> hits = new HashSet<>();

    private Ship(ShipType type, Set<Coordinate> coordinates, Orientation orientation) {
        this.type = type;
        this.coordinates = coordinates;
        this.orientation = orientation;
    }

    /** The only way to create a ship: coordinates are always a straight line that matches the orientation. */
    public static Ship at(ShipType type, Coordinate origin, Orientation orientation) {
        Set<Coordinate> cells = new HashSet<>();
        for (int i = 0; i < type.getSize(); i++) {
            cells.add(orientation == Orientation.HORIZONTAL
                    ? new Coordinate(origin.getRow(), origin.getColumn() + i)
                    : new Coordinate(origin.getRow() + i, origin.getColumn()));
        }
        return new Ship(type, Set.copyOf(cells), orientation);
    }

    public ShipType getType() {return type;}
    public Orientation getOrientation() {return orientation;}
    public Set<Coordinate> getCoordinates() {return coordinates;}
    public Set<Coordinate> getHits() {return Collections.unmodifiableSet(hits);}

    public ShipStatus getStatus() {
        if (hits.isEmpty()) return ShipStatus.ALIVE;
        if (hits.size() >= coordinates.size()) return ShipStatus.SUNK;
        return ShipStatus.PARTIALLY_HIT;
    }

    /** Top-left cell of the ship (smallest row, smallest column). */
    public Coordinate getOrigin() {
        int minRow = Integer.MAX_VALUE;
        int minColumn = Integer.MAX_VALUE;
        for (Coordinate c : coordinates) {
            minRow = Math.min(minRow, c.getRow());
            minColumn = Math.min(minColumn, c.getColumn());
        }
        return new Coordinate(minRow, minColumn);
    }

    public boolean isOccupied(Coordinate c) {
        return coordinates.contains(c);
    }

    public boolean registerHit(Coordinate c) {
        if (!isOccupied(c)) return false;
        return hits.add(c);          // add() trả false nếu đã bắn rồi
    }

    public boolean isSunk() {
        return hits.size() == coordinates.size();
    }
}