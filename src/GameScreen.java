import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GameScreen extends JPanel {
    private static final int BOARD_PX = GameConfig.BOARD_SIZE * GameConfig.CELL_SIZE;
    private static final int PLAYER_X = 70;
    private static final int ENEMY_X = 830;
    private static final int BOARD_Y = 85;

    private final GameController controller = new GameController(GameConfig.BOARD_SIZE);
    private final BoardPanel playerBoard = new BoardPanel(controller.getPlayerBoard(), true);
    private final BoardPanel enemyBoard = new BoardPanel(controller.getEnemyBoard(), false);
    private final TakeBox takeBox = new TakeBox();

    private final JLabel statusLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel selectedLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel fleetStatusLabel = new JLabel("", SwingConstants.CENTER);
    private final JTextField coordInput = new JTextField();

    private final JButton rotateBtn = new JButton("Rotate (R)");
    private final JButton randomBtn = new JButton("Random");
    private final JButton undoBtn = new JButton("Undo");
    private final JButton readyBtn = new JButton("Ready");
    private final JButton attackBtn = new JButton("Attack");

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
        setBackground(new Color(0, 25, 70));

        // Computer turn delay timer so AI attacks visibly one shot at a time
        computerTimer = new Timer(550, e -> executeComputerStep());
        computerTimer.setRepeats(false);

        setupLabels();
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
        coordInput.setText("");
        refreshUI();
    }

    private void setupLabels() {
        statusLabel.setBounds(70, 12, 1160, 36);
        statusLabel.setFont(new Font("Times New Roman", Font.BOLD, 24));
        statusLabel.setForeground(new Color(255, 220, 110));
        add(statusLabel);

        JLabel playerTitle = new JLabel("YOUR FLEET", SwingConstants.CENTER);
        playerTitle.setBounds(PLAYER_X, 50, BOARD_PX, 28);
        playerTitle.setFont(new Font("Times New Roman", Font.BOLD, 20));
        playerTitle.setForeground(Color.WHITE);
        add(playerTitle);

        JLabel enemyTitle = new JLabel("ENEMY BOARD", SwingConstants.CENTER);
        enemyTitle.setBounds(ENEMY_X, 50, BOARD_PX, 28);
        enemyTitle.setFont(new Font("Times New Roman", Font.BOLD, 20));
        enemyTitle.setForeground(Color.WHITE);
        add(enemyTitle);

        addGridCoordinates(PLAYER_X, BOARD_Y);
        addGridCoordinates(ENEMY_X, BOARD_Y);

        selectedLabel.setBounds(70, 500, 390, 28);
        selectedLabel.setFont(new Font("Times New Roman", Font.PLAIN, 18));
        selectedLabel.setForeground(new Color(200, 230, 255));
        add(selectedLabel);

        fleetStatusLabel.setBounds(490, 440, 320, 40);
        fleetStatusLabel.setFont(new Font("Times New Roman", Font.BOLD, 16));
        fleetStatusLabel.setForeground(Color.WHITE);
        add(fleetStatusLabel);

        JLabel vsLogo = new JLabel(new ImageIcon(
                UI.image("vs.png").getScaledInstance(113, 200, Image.SCALE_SMOOTH)));
        vsLogo.setBounds(470, 85, 360, 340);
        add(vsLogo);
    }

    private void addGridCoordinates(int boardX, int boardY) {
        int size = GameConfig.CELL_SIZE;
        Font f = new Font("Monospaced", Font.BOLD, 13);
        for (int i = 0; i < GameConfig.BOARD_SIZE; i++) {
            JLabel colLabel = new JLabel(String.valueOf((char) ('A' + i)), SwingConstants.CENTER);
            colLabel.setForeground(new Color(200, 225, 255));
            colLabel.setFont(f);
            colLabel.setBounds(boardX + i * size, boardY - 18, size, 16);
            add(colLabel);

            JLabel rowLabel = new JLabel(String.valueOf(i + 1), SwingConstants.RIGHT);
            rowLabel.setForeground(new Color(200, 225, 255));
            rowLabel.setFont(f);
            rowLabel.setBounds(boardX - 24, boardY + i * size, 20, size);
            add(rowLabel);
        }
    }

    private void setupBoards() {
        playerBoard.setBounds(PLAYER_X, BOARD_Y, BOARD_PX, BOARD_PX);
        enemyBoard.setBounds(ENEMY_X, BOARD_Y, BOARD_PX, BOARD_PX);
        takeBox.setBounds(490, 505, 320, 120);

        add(playerBoard);
        add(enemyBoard);
        add(takeBox);

        // Select a ship from the dock (TakeBox)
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

        // Preview & place selected ship on playerBoard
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
                if (controller.getState() != GameState.PLACING_SHIP || selectedShipType == null) return;
                Coordinate cell = playerBoard.cellAt(e.getX(), e.getY());
                if (cell == null) return;

                Ship ship = Ship.at(selectedShipType, cell, currentOrientation);
                if (controller.placePlayerShip(ship)) {
                    takeBox.remove(selectedShipType);
                    selectedShipType = null;
                    playerBoard.clearPreview();
                    statusLabel.setText("Placed " + ship.getType() + "! Place remaining ships or click Ready.");
                    refreshUI();
                } else {
                    statusLabel.setText("Invalid placement! Ships must stay inside the board and not overlap.");
                }
            }
        };
        playerBoard.addMouseListener(playerMouse);
        playerBoard.addMouseMotionListener(playerMouse);

        // Attack enemyBoard with Mouse click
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
        Font btnFont = new Font("Times New Roman", Font.BOLD, 18);

        rotateBtn.setBounds(70, 540, 120, 44);
        rotateBtn.setFont(btnFont);
        rotateBtn.setBackground(new Color(220, 235, 255));
        rotateBtn.addActionListener(e -> toggleOrientation());

        randomBtn.setBounds(205, 540, 120, 44);
        randomBtn.setFont(btnFont);
        randomBtn.setBackground(new Color(220, 235, 255));
        randomBtn.addActionListener(e -> {
            if (controller.getState() != GameState.PLACING_SHIP) return;
            controller.randomizePlayerFleet();
            takeBox.clearAll();
            selectedShipType = null;
            playerBoard.clearPreview();
            statusLabel.setText("Fleet randomized! Click Ready to start battle.");
            refreshUI();
        });

        undoBtn.setBounds(340, 540, 120, 44);
        undoBtn.setFont(btnFont);
        undoBtn.setBackground(new Color(255, 210, 160));
        undoBtn.addActionListener(e -> {
            Ship removed = controller.undoLastPlacement();
            if (removed != null) {
                takeBox.putBack(removed.getType());
                selectedShipType = removed.getType();
                currentOrientation = removed.getOrientation();
                statusLabel.setText("Undid placement of " + removed.getType() + " (Stack pop).");
                refreshUI();
            }
        });

        readyBtn.setBounds(1030, 520, 200, 55);
        readyBtn.setFont(new Font("Times New Roman", Font.BOLD, 26));
        readyBtn.setBackground(Color.ORANGE);
        readyBtn.addActionListener(e -> {
            if (controller.startGame()) {
                selectedShipType = null;
                playerBoard.clearPreview();
                statusLabel.setText("Battle started! YOUR TURN — click Enemy Board or type coordinate (e.g. A5).");
                refreshUI();
            } else {
                statusLabel.setText("Place all 5 ships first before clicking Ready!");
            }
        });

        // Keyboard attack input (shares the exact same handlePlayerAttack logic as mouse)
        JLabel inputPrompt = new JLabel("Target (e.g. A5):");
        inputPrompt.setBounds(830, 595, 140, 32);
        inputPrompt.setFont(new Font("Times New Roman", Font.BOLD, 16));
        inputPrompt.setForeground(Color.WHITE);
        add(inputPrompt);

        coordInput.setBounds(970, 595, 110, 32);
        coordInput.setFont(new Font("Monospaced", Font.BOLD, 16));
        coordInput.addActionListener(e -> handleKeyboardAttack());

        attackBtn.setBounds(1090, 595, 140, 32);
        attackBtn.setFont(new Font("Times New Roman", Font.BOLD, 18));
        attackBtn.setBackground(new Color(255, 130, 100));
        attackBtn.addActionListener(e -> handleKeyboardAttack());

        add(rotateBtn);
        add(randomBtn);
        add(undoBtn);
        add(readyBtn);
        add(coordInput);
        add(attackBtn);
    }

    private void setupKeyBindings() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();
        im.put(KeyStroke.getKeyStroke('r'), "rotateShip");
        im.put(KeyStroke.getKeyStroke('R'), "rotateShip");
        am.put("rotateShip", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Do not steal R keystrokes while typing into the coordinate text field
                if (coordInput.isFocusOwner()) return;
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

    private void handleKeyboardAttack() {
        if (controller.getState() != GameState.PLAYING || !controller.isPlayerTurn()) return;
        Coordinate target = parseCoordinate(coordInput.getText());
        if (target == null) {
            statusLabel.setText("Invalid coordinate! Use format like A5 (A-J, 1-10) or 0,4.");
            return;
        }
        coordInput.setText("");
        handlePlayerAttack(target);
    }

    /** Unified attack handler used by both Mouse clicks and Keyboard input. */
    private void handlePlayerAttack(Coordinate target) {
        AttackResult result = controller.playerAttack(target);
        if (result == AttackResult.ALREADY_ATTACKED) {
            statusLabel.setText("Cell " + formatCoord(target) + " was already attacked! Choose another cell.");
            return;
        }

        if (controller.getState() == GameState.GAME_OVER) {
            finishGame();
            return;
        }

        if (result == AttackResult.HIT) {
            statusLabel.setText("HIT at " + formatCoord(target) + "! Shoot again!");
        } else if (result == AttackResult.SUNK) {
            statusLabel.setText("SUNK enemy ship at " + formatCoord(target) + "! Computer's turn.");
            computerTimer.restart();
        } else {
            statusLabel.setText("MISS at " + formatCoord(target) + ". Computer's turn.");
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
            statusLabel.setText("CPU HIT at " + formatCoord(move.target) + "! CPU attacks again...");
            computerTimer.restart();
        } else if (move.result == AttackResult.SUNK) {
            statusLabel.setText("CPU SUNK your ship at " + formatCoord(move.target) + "! YOUR TURN.");
        } else {
            statusLabel.setText("CPU MISSED at " + formatCoord(move.target) + ". YOUR TURN.");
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

    private void refreshUI() {
        boolean placing = controller.getState() == GameState.PLACING_SHIP;
        boolean playing = controller.getState() == GameState.PLAYING;

        rotateBtn.setEnabled(placing);
        randomBtn.setEnabled(placing);
        undoBtn.setEnabled(controller.canUndoPlacement());
        readyBtn.setVisible(placing);
        readyBtn.setEnabled(placing && controller.getPlayerBoard().getFleet().isAllShipsPlaced());

        coordInput.setEnabled(playing && controller.isPlayerTurn());
        attackBtn.setEnabled(playing && controller.isPlayerTurn());

        if (placing) {
            if (statusLabel.getText().isEmpty()) {
                statusLabel.setText("Click a ship in the dock, press R to rotate, then click your board (or click Random).");
            }
            String shipText = selectedShipType == null ? "None" : selectedShipType + " (" + selectedShipType.getSize() + ")";
            selectedLabel.setText("Selected: " + shipText + " | Dir: " + currentOrientation);
        } else {
            selectedLabel.setText(controller.isPlayerTurn() ? "Turn: PLAYER" : "Turn: COMPUTER");
        }

        int pSunk = controller.getPlayerBoard().getFleet().countSunkShips();
        int eSunk = controller.getEnemyBoard().getFleet().countSunkShips();
        int total = ShipType.values().length;
        fleetStatusLabel.setText("Sunk — You: " + pSunk + "/" + total + " | CPU: " + eSunk + "/" + total);

        playerBoard.repaint();
        enemyBoard.repaint();
        takeBox.repaint();
    }

    private Coordinate parseCoordinate(String raw) {
        if (raw == null) return null;
        String s = raw.trim().toUpperCase();
        if (s.isEmpty()) return null;

        // Support "row,col" numeric format (0-based)
        if (s.contains(",")) {
            String[] parts = s.split(",");
            if (parts.length != 2) return null;
            try {
                int r = Integer.parseInt(parts[0].trim());
                int c = Integer.parseInt(parts[1].trim());
                Coordinate coord = new Coordinate(r, c);
                return controller.getEnemyBoard().getFleet().isInBounds(coord) ? coord : null;
            } catch (NumberFormatException ex) {
                return null;
            }
        }

        // Support standard "A5" .. "J10" format
        char colChar = s.charAt(0);
        if (colChar < 'A' || colChar > 'J') return null;
        try {
            int row = Integer.parseInt(s.substring(1).trim()) - 1;
            int col = colChar - 'A';
            Coordinate coord = new Coordinate(row, col);
            return controller.getEnemyBoard().getFleet().isInBounds(coord) ? coord : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String formatCoord(Coordinate c) {
        return "" + (char) ('A' + c.getColumn()) + (c.getRow() + 1);
    }
}
