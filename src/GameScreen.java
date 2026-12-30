import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GameScreen extends JPanel {
    private static final int WINDOW_W = 1300;
    private static final int CELL = GameConfig.CELL_SIZE;
    private static final int BOARD_PX = GameConfig.BOARD_SIZE * CELL;
    private static final int TAKE_COLS = 8;
    private static final int TAKE_ROWS = 3;
    private static final int TAKE_W = TAKE_COLS * CELL;
    private static final int TAKE_H = TAKE_ROWS * CELL;

    private static final int GAP = 2 * CELL;
    private static final int PLAYER_X = (WINDOW_W - (BOARD_PX * 2 + GAP)) / 2;
    private static final int ENEMY_X = PLAYER_X + BOARD_PX + GAP;
    private static final int TAKE_X = (WINDOW_W - TAKE_W) / 2;

    private static final int PLACE_BOARD_Y = 72;
    private static final int PLAY_BOARD_Y = 112;
    private static final int TAKE_Y = 562;

    private static final int CARD_LEFT = 32;
    private static final int CARD_RIGHT = 14;
    private static final int CARD_TOP = 56;
    private static final int CARD_BOTTOM = 12;

    private final GameController controller = new GameController(GameConfig.BOARD_SIZE);
    private final BoardPanel playerBoard = new BoardPanel(controller.getPlayerBoard(), true);
    private final BoardPanel enemyBoard = new BoardPanel(controller.getEnemyBoard(), false);
    private final TakeBox takeBox = new TakeBox();

    private JPanel playerCard;
    private JPanel enemyCard;

    private final JButton randomBtn = new JButton("Random");
    private final JButton undoBtn = new JButton("Undo");
    private final JButton readyBtn = new JButton("Ready");
    private final JLabel turnBadge = new JLabel("", SwingConstants.CENTER);

    private final CardLayout cards;
    private final JPanel root;
    private EndGame endGame;

    private ShipType selectedShipType = null;
    private Orientation currentOrientation = Orientation.HORIZONTAL;
    private Coordinate hoverCell = null;

    private final Timer computerTimer;

    public GameScreen(CardLayout cards, JPanel root) {
        this.cards = cards;
        this.root = root;

        setLayout(null);
        setBackground(new Color(0, 25, 80));

        // Delay AI shots so each move is visible
        computerTimer = new Timer(550, e -> executeComputerStep());
        computerTimer.setRepeats(false);

        setupBoards();
        setupControls();
        setupKeyBindings();
        refreshUI();
    }

    public void setEndGame(EndGame endGame) {
        this.endGame = endGame;
    }

    public void resetGame() {
        computerTimer.stop();
        controller.resetGame();
        takeBox.resetAll();
        selectedShipType = null;
        currentOrientation = Orientation.HORIZONTAL;
        hoverCell = null;
        playerBoard.clearPreview();
        enemyBoard.clearPreview();
        refreshUI();
    }

    // Transparent wrapper so title, coordinates, and board move together
    private JPanel createBoardGroup(String title, BoardPanel board) {
        JPanel group = new JPanel(null);
        group.setOpaque(false);
        group.setSize(CARD_LEFT + BOARD_PX + CARD_RIGHT, CARD_TOP + BOARD_PX + CARD_BOTTOM);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setBounds(CARD_LEFT, 8, BOARD_PX, 28);
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        group.add(titleLabel);

        Font coordFont = new Font("Monospaced", Font.BOLD, 13);
        Color coordColor = new Color(200, 225, 255);
        for (int i = 0; i < GameConfig.BOARD_SIZE; i++) {
            JLabel colLabel = new JLabel(String.valueOf((char) ('A' + i)), SwingConstants.CENTER);
            colLabel.setForeground(coordColor);
            colLabel.setFont(coordFont);
            colLabel.setBounds(CARD_LEFT + i * CELL, CARD_TOP - 20, CELL, 18);
            group.add(colLabel);

            JLabel rowLabel = new JLabel(String.valueOf(i + 1), SwingConstants.RIGHT);
            rowLabel.setForeground(coordColor);
            rowLabel.setFont(coordFont);
            rowLabel.setBounds(4, CARD_TOP + i * CELL, 22, CELL);
            group.add(rowLabel);
        }

        board.setBounds(CARD_LEFT, CARD_TOP, BOARD_PX, BOARD_PX);
        group.add(board);
        return group;
    }

    private void setupBoards() {
        playerCard = createBoardGroup("YOUR FLEET", playerBoard);
        enemyCard = createBoardGroup("ENEMY BOARD", enemyBoard);
        takeBox.setBounds(TAKE_X, TAKE_Y, TAKE_W, TAKE_H);

        add(playerCard);
        add(enemyCard);
        add(takeBox);

        takeBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (controller.getState() != GameState.PLACING_SHIP) return;
                ShipType picked = takeBox.typeAt(e.getX(), e.getY());
                if (picked != null) {
                    selectedShipType = picked;
                    refreshUI();
                }
            }
        });

        MouseAdapter playerMouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (controller.getState() != GameState.PLACING_SHIP || selectedShipType == null) {
                    hoverCell = null;
                    playerBoard.clearPreview();
                    return;
                }
                hoverCell = playerBoard.cellAt(e.getX(), e.getY());
                updatePreview();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverCell = null;
                playerBoard.clearPreview();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (controller.getState() != GameState.PLACING_SHIP) return;

                if (SwingUtilities.isRightMouseButton(e)) {
                    toggleOrientation();
                    return;
                }

                if (selectedShipType == null) return;
                Coordinate cell = playerBoard.cellAt(e.getX(), e.getY());
                if (cell == null) return;

                Ship ship = Ship.at(selectedShipType, cell, currentOrientation);
                if (controller.placePlayerShip(ship)) {
                    takeBox.remove(selectedShipType);
                    selectedShipType = null;
                    playerBoard.clearPreview();
                    refreshUI();
                }
            }
        };
        playerBoard.addMouseListener(playerMouse);
        playerBoard.addMouseMotionListener(playerMouse);

        enemyBoard.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (controller.getState() != GameState.PLAYING || !controller.isPlayerTurn()) return;
                Coordinate cell = enemyBoard.cellAt(e.getX(), e.getY());
                if (cell != null) {
                    handlePlayerAttack(cell);
                }
            }
        });
    }

    private void setupControls() {
        Font btnFont = new Font("Times New Roman", Font.BOLD, 19);

        // Random & Undo centered on the left of TakeBox
        int leftSpace = TAKE_X - PLAYER_X;
        int btnW = 140;
        int btnH = 48;
        int btnGap = 16;
        int leftStart = PLAYER_X + (leftSpace - (btnW * 2 + btnGap)) / 2;
        int btnY = TAKE_Y + (TAKE_H - btnH) / 2;

        randomBtn.setBounds(leftStart, btnY, btnW, btnH);
        randomBtn.setFont(btnFont);
        randomBtn.setBackground(new Color(220, 235, 255));
        randomBtn.setFocusPainted(false);
        randomBtn.addActionListener(e -> {
            if (controller.getState() != GameState.PLACING_SHIP) return;
            controller.randomizePlayerFleet();
            takeBox.clearAll();
            selectedShipType = null;
            playerBoard.clearPreview();
            refreshUI();
        });

        undoBtn.setBounds(leftStart + btnW + btnGap, btnY, btnW, btnH);
        undoBtn.setFont(btnFont);
        undoBtn.setBackground(new Color(255, 210, 160));
        undoBtn.setFocusPainted(false);
        undoBtn.addActionListener(e -> {
            Ship removed = controller.undoLastPlacement();
            if (removed != null) {
                takeBox.putBack(removed.getType());
                selectedShipType = removed.getType();
                currentOrientation = removed.getOrientation();
                refreshUI();
            }
        });

        // Ready centered on the right of TakeBox
        int rightStart = TAKE_X + TAKE_W;
        int rightSpace = (ENEMY_X + BOARD_PX) - rightStart;
        int readyW = 200;
        int readyH = 56;
        readyBtn.setBounds(
                rightStart + (rightSpace - readyW) / 2,
                TAKE_Y + (TAKE_H - readyH) / 2,
                readyW,
                readyH
        );
        readyBtn.setFont(new Font("Times New Roman", Font.BOLD, 26));
        readyBtn.setBackground(Color.ORANGE);
        readyBtn.setFocusPainted(false);
        readyBtn.addActionListener(e -> {
            if (controller.startGame()) {
                selectedShipType = null;
                playerBoard.clearPreview();
                refreshUI();
            }
        });

        turnBadge.setBounds((WINDOW_W - 260) / 2, 610, 260, 48);
        turnBadge.setFont(new Font("Times New Roman", Font.BOLD, 22));
        turnBadge.setOpaque(true);
        turnBadge.setVisible(false);

        add(randomBtn);
        add(undoBtn);
        add(readyBtn);
        add(turnBadge);
    }

    private void setupKeyBindings() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();
        im.put(KeyStroke.getKeyStroke('r'), "rotateShip");
        im.put(KeyStroke.getKeyStroke('R'), "rotateShip");
        am.put("rotateShip", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleOrientation();
            }
        });
    }

    private void toggleOrientation() {
        if (controller.getState() != GameState.PLACING_SHIP) return;
        currentOrientation = (currentOrientation == Orientation.HORIZONTAL)
                ? Orientation.VERTICAL
                : Orientation.HORIZONTAL;
        updatePreview();
        refreshUI();
    }

    private void updatePreview() {
        if (controller.getState() != GameState.PLACING_SHIP || selectedShipType == null || hoverCell == null) {
            playerBoard.clearPreview();
            return;
        }
        Ship candidate = Ship.at(selectedShipType, hoverCell, currentOrientation);
        boolean valid = controller.getPlayerBoard().getFleet().isValidPlacement(candidate);
        playerBoard.setPreview(candidate, valid);
    }

    private void handlePlayerAttack(Coordinate target) {
        AttackResult result = controller.playerAttack(target);
        if (result == AttackResult.ALREADY_ATTACKED) {
            return;
        }

        if (controller.getState() == GameState.GAME_OVER) {
            finishGame();
            return;
        }

        if (result == AttackResult.SUNK || result == AttackResult.MISS) {
            computerTimer.restart();
        }
        refreshUI();
    }

    private void executeComputerStep() {
        GameController.ComputerMove move = controller.computerAttackStep();
        if (move == null) {
            refreshUI();
            return;
        }

        if (controller.getState() == GameState.GAME_OVER) {
            finishGame();
            return;
        }

        if (move.result == AttackResult.HIT) {
            computerTimer.restart();
        }
        refreshUI();
    }

    private void finishGame() {
        computerTimer.stop();
        refreshUI();
        if (endGame != null) {
            endGame.setResult(controller.isPlayerWon());
        }
        cards.show(root, "END");
    }

    // Reposition boards and toggle bottom controls between placement and battle phases
    private void layoutForPhase(boolean playing) {
        int boardY = playing ? PLAY_BOARD_Y : PLACE_BOARD_Y;
        playerCard.setLocation(PLAYER_X - CARD_LEFT, boardY - CARD_TOP);
        enemyCard.setLocation(ENEMY_X - CARD_LEFT, boardY - CARD_TOP);

        takeBox.setVisible(!playing);
        randomBtn.setVisible(!playing);
        undoBtn.setVisible(!playing);
        readyBtn.setVisible(!playing);
        turnBadge.setVisible(playing);
    }

    private void refreshUI() {
        boolean placing = controller.getState() == GameState.PLACING_SHIP;
        boolean playing = controller.getState() == GameState.PLAYING;

        layoutForPhase(playing);

        randomBtn.setEnabled(placing);
        undoBtn.setEnabled(placing && controller.canUndoPlacement());
        readyBtn.setEnabled(placing && controller.getPlayerBoard().getFleet().isAllShipsPlaced());

        if (playing) {
            if (controller.isPlayerTurn()) {
                turnBadge.setText("YOUR TURN");
                turnBadge.setBackground(new Color(45, 165, 155));
                turnBadge.setForeground(Color.WHITE);
            } else {
                turnBadge.setText("ENEMY TURN");
                turnBadge.setBackground(new Color(220, 115, 70));
                turnBadge.setForeground(Color.WHITE);
            }
        }

        playerBoard.repaint();
        enemyBoard.repaint();
        takeBox.repaint();
    }
}