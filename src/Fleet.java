import java.util.*;

public class Fleet {
    private final int boardSize;
    private final List<Ship> ships = new ArrayList<>();
    // DSA: HashMap for O(1) coordinate -> Ship lookup (used in placement validation & attack handling)
    private final Map<Coordinate, Ship> occupiedCells = new HashMap<>();
    // DSA: EnumMap (array-backed map) for O(1) ship type uniqueness check
    private final Map<ShipType, Ship> shipsByType = new EnumMap<>(ShipType.class);

    public Fleet(int boardSize) {
        this.boardSize = boardSize;
    }

    public int getBoardSize() {
        return boardSize;
    }

    public boolean isValidPlacement(Ship ship) {
        if (hasShipOfType(ship.getType())) return false;
        for (Coordinate c : ship.getCoordinates()) {
            if (!isInBounds(c)) return false;
            if (isOccupied(c)) return false;
        }
        return true;
    }

    public boolean addShip(Ship ship) {
        if (!isValidPlacement(ship)) return false;
        ships.add(ship);
        shipsByType.put(ship.getType(), ship);
        for (Coordinate c : ship.getCoordinates()) {
            occupiedCells.put(c, ship);
        }
        return true;
    }

    public boolean removeShip(Ship ship) {
        if (!ships.remove(ship)) return false;
        shipsByType.remove(ship.getType());
        for (Coordinate c : ship.getCoordinates()) {
            occupiedCells.remove(c);
        }
        return true;
    }

    /** True if `candidate` can take the place of `old` (same type, in bounds, no overlap with the other ships). */
    public boolean canReplace(Ship old, Ship candidate) {
        if (!ships.contains(old) || old.getType() != candidate.getType()) return false;
        for (Coordinate c : candidate.getCoordinates()) {
            if (!isInBounds(c)) return false;
            Ship occupant = occupiedCells.get(c);
            if (occupant != null && occupant != old) return false;
        }
        return true;
    }

    public boolean replaceShip(Ship old, Ship candidate) {
        if (!canReplace(old, candidate)) return false;
        for (Coordinate c : old.getCoordinates()) {
            occupiedCells.remove(c);
        }
        ships.set(ships.indexOf(old), candidate);
        shipsByType.put(candidate.getType(), candidate);
        for (Coordinate c : candidate.getCoordinates()) {
            occupiedCells.put(c, candidate);
        }
        return true;
    }

    public void clear() {
        ships.clear();
        occupiedCells.clear();
        shipsByType.clear();
    }

    /**
     * Places all ship types randomly using Fisher-Yates shuffle on candidate placements.
     * Guarantees every ship stays in bounds and does not overlap another ship.
     */
    public void placeRandomly(Random random) {
        clear();
        for (ShipType type : ShipType.values()) {
            List<Ship> candidates = new ArrayList<>();
            for (Orientation orientation : Orientation.values()) {
                int maxRow = orientation == Orientation.VERTICAL ? boardSize - type.getSize() : boardSize - 1;
                int maxCol = orientation == Orientation.HORIZONTAL ? boardSize - type.getSize() : boardSize - 1;
                for (int r = 0; r <= maxRow; r++) {
                    for (int c = 0; c <= maxCol; c++) {
                        candidates.add(Ship.at(type, new Coordinate(r, c), orientation));
                    }
                }
            }
            // Fisher-Yates shuffle
            for (int i = candidates.size() - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                Ship tmp = candidates.get(i);
                candidates.set(i, candidates.get(j));
                candidates.set(j, tmp);
            }
            for (Ship candidate : candidates) {
                if (addShip(candidate)) break;
            }
        }
    }

    /** O(1) lookup of the ship occupying cell c, or null if water. */
    public Ship getShipAt(Coordinate c) {
        return occupiedCells.get(c);
    }

    public boolean isInBounds(Coordinate c) {
        return c.getRow() >= 0 && c.getRow() < boardSize && c.getColumn() >= 0 && c.getColumn() < boardSize;
    }

    public boolean isAllShipsPlaced() {
        return ships.size() == ShipType.values().length;
    }

    public boolean isAllShipsSunk() {
        if (ships.isEmpty()) return false;
        for (Ship s : ships) {
            if (!s.isSunk()) return false;
        }
        return true;
    }

    public int countSunkShips() {
        int count = 0;
        for (Ship s : ships) {
            if (s.isSunk()) count++;
        }
        return count;
    }

    public List<Ship> getShips() {
        return Collections.unmodifiableList(ships);
    }

    private boolean isOccupied(Coordinate c) {
        return occupiedCells.containsKey(c);
    }

    private boolean hasShipOfType(ShipType type) {
        return shipsByType.containsKey(type);
    }
}
