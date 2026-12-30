import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents one player's 10x10 board: owns a Fleet and tracks attacked cells using HashSets
 * for O(1) duplicate-attack checking and rendering.
 */
public class Board {
    private final int size;
    private final Fleet fleet;

    // DSA: dùng HashSet cho attacked, hit, and missed cells - O(1)
    private final Set<Coordinate> attackedCells = new HashSet<>();
    private final Set<Coordinate> hitCells = new HashSet<>();
    private final Set<Coordinate> missCells = new HashSet<>();

    public Board(int size) {
        this.size = size;
        this.fleet = new Fleet(size);
    }

    public int getSize() {
        return size;
    }

    public Fleet getFleet() {
        return fleet;
    }

    /**
     * Applies an attack to cell c.
     * Prevents attacking out-of-bounds or previously attacked cells.
     */
    public AttackResult attack(Coordinate c) {
        if (c == null || !fleet.isInBounds(c)) {
            return AttackResult.ALREADY_ATTACKED;
        }
        // HashSet.add returns false if the cell was already attacked (O(1))
        if (!attackedCells.add(c)) {
            return AttackResult.ALREADY_ATTACKED;
        }

        // HashMap lookup in Fleet (O(1))
        Ship target = fleet.getShipAt(c);
        if (target == null) {
            missCells.add(c);
            return AttackResult.MISS;
        }

        target.registerHit(c);
        hitCells.add(c);
        return target.isSunk() ? AttackResult.SUNK : AttackResult.HIT;
    }

    public boolean isAttacked(Coordinate c) {
        return attackedCells.contains(c);
    }

    public boolean isHit(Coordinate c) {
        return hitCells.contains(c);
    }

    public boolean isMiss(Coordinate c) {
        return missCells.contains(c);
    }

    public Set<Coordinate> getHitCells() {
        return Collections.unmodifiableSet(hitCells);
    }

    public Set<Coordinate> getMissCells() {
        return Collections.unmodifiableSet(missCells);
    }

    public Set<Coordinate> getAttackedCells() {
        return Collections.unmodifiableSet(attackedCells);
    }

    public void reset() {
        fleet.clear();
        attackedCells.clear();
        hitCells.clear();
        missCells.clear();
    }
}
