import java.util.*;

/**
 * Computer AI using Hunt & Target strategy powered by:
 * - Queue / Deque (ArrayDeque) for BFS neighbor expansion and directional priority
 * - HashSet for O(1) visited/attacked tracking so no cell is ever attacked twice
 * - Checkerboard parity ordering shuffled with Fisher-Yates for faster hunting
 */
public class ComputerAI {
    private static final int[][] ORTHOGONAL_DIRS = {
            {-1, 0}, // up
            {1, 0},  // down
            {0, -1}, // left
            {0, 1}   // right
    };

    private final int boardSize;
    private final Random random;

    // DSA: HashSet of cells already selected or queued
    private final Set<Coordinate> attackedCells = new HashSet<>();
    private final Set<Coordinate> queuedCells = new HashSet<>();

    // DSA: Deque used as a Queue (BFS) when exploring around a hit,
    // and addFirst() to prioritize aligned cells once ship orientation is detected.
    private final Deque<Coordinate> targetQueue = new ArrayDeque<>();

    // Track hits on the current ship to infer horizontal vs vertical axis
    private final List<Coordinate> currentHits = new ArrayList<>();

    // Pre-shuffled hunt queue (checkerboard parity cells first, then the rest)
    private final Queue<Coordinate> huntQueue = new ArrayDeque<>();

    public ComputerAI(int boardSize, Random random) {
        this.boardSize = boardSize;
        this.random = random;
        reset();
    }

    public void reset() {
        attackedCells.clear();
        queuedCells.clear();
        targetQueue.clear();
        currentHits.clear();
        huntQueue.clear();

        List<Coordinate> primary = new ArrayList<>();
        List<Coordinate> secondary = new ArrayList<>();
        for (int r = 0; r < boardSize; r++) {
            for (int c = 0; c < boardSize; c++) {
                Coordinate cell = new Coordinate(r, c);
                // Checkerboard parity: every ship of length >= 2 covers at least one cell with (r + c) % 2 == 0
                if ((r + c) % 2 == 0) {
                    primary.add(cell);
                } else {
                    secondary.add(cell);
                }
            }
        }
        fisherYatesShuffle(primary);
        fisherYatesShuffle(secondary);
        huntQueue.addAll(primary);
        huntQueue.addAll(secondary);
    }

    /** Returns the next unattacked cell to shoot. */
    public Coordinate chooseTarget() {
        // 1. TARGET mode: pop from BFS/directional Deque
        while (!targetQueue.isEmpty()) {
            Coordinate next = targetQueue.pollFirst();
            queuedCells.remove(next);
            if (isValidTarget(next)) {
                return next;
            }
        }

        // 2. HUNT mode: pop from parity-shuffled Queue
        while (!huntQueue.isEmpty()) {
            Coordinate next = huntQueue.poll();
            if (isValidTarget(next)) {
                return next;
            }
        }

        return null;
    }

    /** Feeds the attack outcome back into the AI so it can update its BFS queue. */
    public void recordResult(Coordinate target, AttackResult result) {
        if (target == null || result == AttackResult.ALREADY_ATTACKED) return;
        attackedCells.add(target);

        if (result == AttackResult.HIT) {
            currentHits.add(target);
            expandNeighborsBFS(target);
        } else if (result == AttackResult.SUNK) {
            // Reset current ship orientation tracking after sinking a ship.
            // Remaining queued cells (if another ship sits adjacent) can still be explored naturally.
            currentHits.clear();
        }
    }

    private void expandNeighborsBFS(Coordinate origin) {
        Orientation inferredAxis = inferOrientation();

        if (inferredAxis == null) {
            // Standard BFS enqueue of the 4 orthogonal neighbors
            for (int[] d : ORTHOGONAL_DIRS) {
                Coordinate neighbor = new Coordinate(origin.getRow() + d[0], origin.getColumn() + d[1]);
                if (isValidTarget(neighbor) && queuedCells.add(neighbor)) {
                    targetQueue.addLast(neighbor);
                }
            }
            return;
        }

        // Orientation known: use Deque.addFirst() for neighbors along the same axis,
        // and addLast() for perpendicular neighbors (in case an adjacent ship was hit).
        for (int[] d : ORTHOGONAL_DIRS) {
            Coordinate neighbor = new Coordinate(origin.getRow() + d[0], origin.getColumn() + d[1]);
            if (!isValidTarget(neighbor)) continue;

            boolean aligned = (inferredAxis == Orientation.HORIZONTAL && d[0] == 0)
                    || (inferredAxis == Orientation.VERTICAL && d[1] == 0);
            if (aligned) {
                if (queuedCells.add(neighbor)) {
                    targetQueue.addFirst(neighbor);
                } else {
                    // Promote already-queued aligned cell to the front of the Deque
                    targetQueue.remove(neighbor);
                    targetQueue.addFirst(neighbor);
                }
            } else if (queuedCells.add(neighbor)) {
                targetQueue.addLast(neighbor);
            }
        }
    }

    private Orientation inferOrientation() {
        if (currentHits.size() < 2) return null;
        Coordinate first = currentHits.get(0);
        for (int i = 1; i < currentHits.size(); i++) {
            Coordinate other = currentHits.get(i);
            if (first.getRow() == other.getRow()) return Orientation.HORIZONTAL;
            if (first.getColumn() == other.getColumn()) return Orientation.VERTICAL;
        }
        return null;
    }

    private boolean isValidTarget(Coordinate c) {
        return c != null
                && c.getRow() >= 0 && c.getRow() < boardSize
                && c.getColumn() >= 0 && c.getColumn() < boardSize
                && !attackedCells.contains(c);
    }

    private void fisherYatesShuffle(List<Coordinate> list) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Coordinate tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }
}
