import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Coordinates game rules, turns, placement undo stack, random placement, and Computer AI.
 * Keeps game logic independent from Swing UI and input methods (mouse / keyboard).
 */
public class GameController {
    private final Board playerBoard;
    private final Board enemyBoard;
    private final Random random = new Random();
    private final ComputerAI computerAI;

    // DSA: Stack (LIFO via ArrayDeque) to undo ship placements during PLACING_SHIP phase
    private final Deque<Ship> placementUndoStack = new ArrayDeque<>();

    // DSA: Deque to keep recent attack log entries
    private final Deque<String> moveHistory = new ArrayDeque<>();

    private GameState state = GameState.PLACING_SHIP;
    private boolean playerTurn = true;
    private boolean playerWon = false;

    public GameController(int boardSize) {
        this.playerBoard = new Board(boardSize);
        this.enemyBoard = new Board(boardSize);
        this.computerAI = new ComputerAI(boardSize, random);
    }

    public Board getPlayerBoard() {
        return playerBoard;
    }

    public Board getEnemyBoard() {
        return enemyBoard;
    }

    public GameState getState() {
        return state;
    }

    public boolean isPlayerTurn() {
        return playerTurn;
    }

    public boolean isPlayerWon() {
        return playerWon;
    }

    public boolean canUndoPlacement() {
        return state == GameState.PLACING_SHIP && !placementUndoStack.isEmpty();
    }

    public List<String> getRecentHistory(int limit) {
        List<String> result = new ArrayList<>();
        int count = 0;
        for (String entry : moveHistory) {
            if (count++ >= limit) break;
            result.add(entry);
        }
        return result;
    }

    // --- Placement phase ---

    public boolean placePlayerShip(Ship ship) {
        if (state != GameState.PLACING_SHIP || ship == null) return false;
        if (!playerBoard.getFleet().addShip(ship)) return false;
        placementUndoStack.push(ship);
        return true;
    }

    /** Pops the most recently placed ship from the undo Stack and removes it from the player's Fleet. */
    public Ship undoLastPlacement() {
        if (!canUndoPlacement()) return null;
        Ship last = placementUndoStack.pop();
        playerBoard.getFleet().removeShip(last);
        return last;
    }

    /** Randomly places all 5 ships on the player's board and updates the undo Stack. */
    public void randomizePlayerFleet() {
        if (state != GameState.PLACING_SHIP) return;
        placementUndoStack.clear();
        playerBoard.getFleet().placeRandomly(random);
        for (Ship s : playerBoard.getFleet().getShips()) {
            placementUndoStack.push(s);
        }
    }

    /** Starts the battle if all 5 player ships are placed. */
    public boolean startGame() {
        if (state != GameState.PLACING_SHIP) return false;
        if (!playerBoard.getFleet().isAllShipsPlaced()) return false;

        enemyBoard.reset();
        enemyBoard.getFleet().placeRandomly(random);
        computerAI.reset();
        moveHistory.clear();
        state = GameState.PLAYING;
        playerTurn = true;
        playerWon = false;
        return true;
    }

    // --- Playing phase (shared by both Mouse and Keyboard input) ---

    public AttackResult playerAttack(Coordinate target) {
        if (state != GameState.PLAYING || !playerTurn) {
            return AttackResult.ALREADY_ATTACKED;
        }
        AttackResult result = enemyBoard.attack(target);
        if (result == AttackResult.ALREADY_ATTACKED) {
            return result;
        }

        recordHistory("Player", target, result);

        if (enemyBoard.getFleet().isAllShipsSunk()) {
            state = GameState.GAME_OVER;
            playerWon = true;
            return result;
        }

        // Spec rule: MISS or SUNK changes turn; HIT (ship alive) keeps turn
        if (result == AttackResult.MISS || result == AttackResult.SUNK) {
            playerTurn = false;
        }
        return result;
    }

    /** Executes one AI shot and returns the outcome + target coordinate. */
    public ComputerMove computerAttackStep() {
        if (state != GameState.PLAYING || playerTurn) {
            return null;
        }
        Coordinate target = computerAI.chooseTarget();
        if (target == null) {
            playerTurn = true;
            return null;
        }

        AttackResult result = playerBoard.attack(target);
        computerAI.recordResult(target, result);
        recordHistory("CPU", target, result);

        if (playerBoard.getFleet().isAllShipsSunk()) {
            state = GameState.GAME_OVER;
            playerWon = false;
            return new ComputerMove(target, result);
        }

        // Spec rule: MISS or SUNK changes turn; HIT (ship alive) keeps turn
        if (result == AttackResult.MISS || result == AttackResult.SUNK) {
            playerTurn = true;
        }
        return new ComputerMove(target, result);
    }

    public void resetGame() {
        playerBoard.reset();
        enemyBoard.reset();
        computerAI.reset();
        placementUndoStack.clear();
        moveHistory.clear();
        state = GameState.PLACING_SHIP;
        playerTurn = true;
        playerWon = false;
    }

    private void recordHistory(String actor, Coordinate c, AttackResult result) {
        char colLetter = (char) ('A' + c.getColumn());
        int rowNumber = c.getRow() + 1;
        moveHistory.addFirst(actor + " -> " + colLetter + rowNumber + ": " + result);
    }

    public static final class ComputerMove {
        public final Coordinate target;
        public final AttackResult result;

        public ComputerMove(Coordinate target, AttackResult result) {
            this.target = target;
            this.result = result;
        }
    }
}
