package chess.view;

import chess.database.PlayerProfile;
import chess.model.Board;
import chess.model.Color;
import chess.model.Move;
import chess.model.Position;
import chess.pieces.Piece;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.ArrayList;

/**
 * Swing Graphical User Interface for the Chess Game.
 * Follows MVC (View layer) and uses CardLayout for navigation.
 */
public class GUIDisplay extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel containerPanel;

    // --- Dashboard Panel Components ---
    private JComboBox<String> whitePlayerCombo;
    private JComboBox<String> blackPlayerCombo;
    private JTextField newPlayerField;
    private JButton registerPlayerBtn;
    private JButton startGameBtn;
    private JTable leaderboardTable;
    private DefaultTableModel leaderboardModel;
    private JList<String> savedGamesList;
    private DefaultListModel<String> savedGamesListModel;
    private JButton loadGameBtn;
    private JButton deleteGameBtn;

    // --- Game Panel Components ---
    private final JButton[][] boardButtons = new JButton[8][8];
    private JLabel matchTitleLabel;
    private JLabel turnIndicatorLabel;
    private JLabel checkStatusLabel;
    private JTextArea moveHistoryArea;
    private JButton saveGameBtn;
    private JButton resignBtn;
    private JButton exitBtn;

    // --- Tile Colors ---
    private static final java.awt.Color COLOR_LIGHT = new java.awt.Color(240, 217, 181);
    private static final java.awt.Color COLOR_DARK = new java.awt.Color(181, 136, 99);
    private static final java.awt.Color COLOR_SELECTED = new java.awt.Color(247, 236, 121);
    private static final java.awt.Color COLOR_HIGHLIGHT = new java.awt.Color(130, 200, 130);

    public GUIDisplay() {
        super("Premium Chess Engine");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        containerPanel = new JPanel(cardLayout);

        // Build Panels
        JPanel dashboardPanel = createDashboardPanel();
        JPanel gamePanel = createGamePanel();

        containerPanel.add(dashboardPanel, "DASHBOARD");
        containerPanel.add(gamePanel, "GAME");

        add(containerPanel);
        cardLayout.show(containerPanel, "DASHBOARD");
    }

    // ------------------------------------------------------------- Layout Setup

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));
        panel.setBackground(new java.awt.Color(45, 52, 54));

        // Header Title
        JLabel titleLabel = new JLabel("CHESS WORLD CHAMPIONSHIP", JLabel.CENTER);
        titleLabel.setFont(new Font("Georgia", Font.BOLD, 32));
        titleLabel.setForeground(new java.awt.Color(253, 203, 110));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Center Area Split into Left (Setup) and Right (Stats/Loads)
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 25, 25));
        centerPanel.setOpaque(false);

        // Left Panel: Match Setup
        JPanel leftPanel = new JPanel(new BorderLayout(15, 15));
        leftPanel.setOpaque(false);

        // Registration Sub-panel
        JPanel regPanel = new JPanel(new BorderLayout(10, 10));
        regPanel.setOpaque(false);
        regPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new java.awt.Color(223, 230, 233), 1),
                " Register New Competitor ",
                0, 0,
                new Font("SansSerif", Font.BOLD, 14),
                new java.awt.Color(223, 230, 233)
        ));
        newPlayerField = new JTextField();
        newPlayerField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        registerPlayerBtn = new JButton("Register");
        registerPlayerBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        regPanel.add(newPlayerField, BorderLayout.CENTER);
        regPanel.add(registerPlayerBtn, BorderLayout.EAST);

        // Selection Sub-panel
        JPanel selectPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        selectPanel.setOpaque(false);
        selectPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new java.awt.Color(223, 230, 233), 1),
                " Select Players ",
                0, 0,
                new Font("SansSerif", Font.BOLD, 14),
                new java.awt.Color(223, 230, 233)
        ));

        JLabel whiteLabel = new JLabel("White Player: ", JLabel.RIGHT);
        whiteLabel.setForeground(java.awt.Color.WHITE);
        whiteLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        whitePlayerCombo = new JComboBox<>();
        whitePlayerCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JLabel blackLabel = new JLabel("Black Player: ", JLabel.RIGHT);
        blackLabel.setForeground(java.awt.Color.WHITE);
        blackLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        blackPlayerCombo = new JComboBox<>();
        blackPlayerCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));

        selectPanel.add(whiteLabel);
        selectPanel.add(whitePlayerCombo);
        selectPanel.add(blackLabel);
        selectPanel.add(blackPlayerCombo);

        JPanel leftCenterPanel = new JPanel(new BorderLayout(15, 15));
        leftCenterPanel.setOpaque(false);
        leftCenterPanel.add(regPanel, BorderLayout.NORTH);
        leftCenterPanel.add(selectPanel, BorderLayout.CENTER);

        startGameBtn = new JButton("⚔ START MATCH ⚔");
        startGameBtn.setFont(new Font("Georgia", Font.BOLD, 22));
        startGameBtn.setBackground(new java.awt.Color(9, 132, 227));
        startGameBtn.setForeground(java.awt.Color.WHITE);
        startGameBtn.setFocusPainted(false);
        leftPanel.add(leftCenterPanel, BorderLayout.CENTER);
        leftPanel.add(startGameBtn, BorderLayout.SOUTH);

        centerPanel.add(leftPanel);

        // Right Panel: Stats & Load Match
        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 15, 15));
        rightPanel.setOpaque(false);

        // Leaderboard
        JPanel leaderPanel = new JPanel(new BorderLayout(5, 5));
        leaderPanel.setOpaque(false);
        leaderPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new java.awt.Color(223, 230, 233), 1),
                " Leaderboard (Top Players) ",
                0, 0,
                new Font("SansSerif", Font.BOLD, 14),
                new java.awt.Color(223, 230, 233)
        ));
        leaderboardModel = new DefaultTableModel(new Object[]{"Player", "Wins", "Losses", "Draws"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        leaderboardTable = new JTable(leaderboardModel);
        leaderboardTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        leaderboardTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        JScrollPane leaderScroll = new JScrollPane(leaderboardTable);
        leaderPanel.add(leaderScroll, BorderLayout.CENTER);

        // Load Games
        JPanel loadPanel = new JPanel(new BorderLayout(10, 10));
        loadPanel.setOpaque(false);
        loadPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new java.awt.Color(223, 230, 233), 1),
                " Saved Game Sessions ",
                0, 0,
                new Font("SansSerif", Font.BOLD, 14),
                new java.awt.Color(223, 230, 233)
        ));
        savedGamesListModel = new DefaultListModel<>();
        savedGamesList = new JList<>(savedGamesListModel);
        savedGamesList.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane loadScroll = new JScrollPane(savedGamesList);

        JPanel loadButtonsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        loadButtonsPanel.setOpaque(false);
        loadGameBtn = new JButton("Load Game");
        loadGameBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        deleteGameBtn = new JButton("Delete");
        deleteGameBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        loadButtonsPanel.add(loadGameBtn);
        loadButtonsPanel.add(deleteGameBtn);

        loadPanel.add(loadScroll, BorderLayout.CENTER);
        loadPanel.add(loadButtonsPanel, BorderLayout.SOUTH);

        rightPanel.add(leaderPanel);
        rightPanel.add(loadPanel);

        centerPanel.add(rightPanel);
        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createGamePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(new java.awt.Color(53, 59, 72));

        // Header Panel: Match Status
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setOpaque(false);

        matchTitleLabel = new JLabel("Match: White vs Black", JLabel.CENTER);
        matchTitleLabel.setFont(new Font("Georgia", Font.BOLD, 22));
        matchTitleLabel.setForeground(new java.awt.Color(245, 246, 250));

        JPanel statusSubPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        statusSubPanel.setOpaque(false);

        turnIndicatorLabel = new JLabel("Turn: WHITE", JLabel.CENTER);
        turnIndicatorLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        turnIndicatorLabel.setForeground(new java.awt.Color(253, 203, 110));

        checkStatusLabel = new JLabel("", JLabel.CENTER);
        checkStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        checkStatusLabel.setForeground(new java.awt.Color(235, 77, 75));

        statusSubPanel.add(turnIndicatorLabel);
        statusSubPanel.add(checkStatusLabel);

        headerPanel.add(matchTitleLabel, BorderLayout.NORTH);
        headerPanel.add(statusSubPanel, BorderLayout.SOUTH);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Center Panel: Chess Board (8x8 Grid Layout)
        JPanel boardWrapper = new JPanel(new GridBagLayout());
        boardWrapper.setOpaque(false);

        JPanel gridPanel = new JPanel(new GridLayout(8, 8));
        gridPanel.setPreferredSize(new Dimension(500, 500));
        gridPanel.setBorder(BorderFactory.createLineBorder(new java.awt.Color(47, 54, 64), 4));

        // Create buttons
        // In Chess, row 7 is white's back rank visually at the bottom, so we render starting from row 7 down to 0
        for (int r = 7; r >= 0; r--) {
            for (int c = 0; c < 8; c++) {
                JButton btn = new JButton();
                btn.setFocusPainted(false);
                btn.setFont(new Font("SansSerif", Font.PLAIN, 42));
                btn.setOpaque(true);
                btn.setBorderPainted(false);
                // Assign alternating color
                java.awt.Color bg = ((r + c) % 2 == 1) ? COLOR_LIGHT : COLOR_DARK;
                btn.setBackground(bg);
                boardButtons[r][c] = btn;
                gridPanel.add(btn);
            }
        }
        boardWrapper.add(gridPanel);
        panel.add(boardWrapper, BorderLayout.CENTER);

        // Right Panel: Moves & Database Operations
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setPreferredSize(new Dimension(280, 0));
        rightPanel.setOpaque(false);

        // Move History Panel
        JPanel histPanel = new JPanel(new BorderLayout(5, 5));
        histPanel.setOpaque(false);
        histPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new java.awt.Color(223, 230, 233), 1),
                " Move History ",
                0, 0,
                new Font("SansSerif", Font.BOLD, 14),
                new java.awt.Color(223, 230, 233)
        ));
        moveHistoryArea = new JTextArea();
        moveHistoryArea.setEditable(false);
        moveHistoryArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        moveHistoryArea.setBackground(new java.awt.Color(47, 54, 64));
        moveHistoryArea.setForeground(java.awt.Color.WHITE);
        JScrollPane histScroll = new JScrollPane(moveHistoryArea);
        histPanel.add(histScroll, BorderLayout.CENTER);

        // Control buttons
        JPanel ctrlBtnPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        ctrlBtnPanel.setOpaque(false);

        saveGameBtn = new JButton("💾 Save Game Session");
        saveGameBtn.setFont(new Font("SansSerif", Font.BOLD, 14));

        resignBtn = new JButton("🏳 Resign Game");
        resignBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        resignBtn.setBackground(new java.awt.Color(235, 77, 75));
        resignBtn.setForeground(java.awt.Color.WHITE);
        resignBtn.setFocusPainted(false);

        exitBtn = new JButton("🚪 Exit to Main Menu");
        exitBtn.setFont(new Font("SansSerif", Font.BOLD, 14));

        ctrlBtnPanel.add(saveGameBtn);
        ctrlBtnPanel.add(resignBtn);
        ctrlBtnPanel.add(exitBtn);

        rightPanel.add(histPanel, BorderLayout.CENTER);
        rightPanel.add(ctrlBtnPanel, BorderLayout.SOUTH);

        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    // ------------------------------------------------------------- View Updates

    public void showDashboard() {
        cardLayout.show(containerPanel, "DASHBOARD");
    }

    public void showGameScreen() {
        cardLayout.show(containerPanel, "GAME");
    }

    public void updateLeaderboard(List<PlayerProfile> profiles) {
        leaderboardModel.setRowCount(0);
        for (PlayerProfile p : profiles) {
            leaderboardModel.addRow(new Object[]{p.getUsername(), p.getWins(), p.getLosses(), p.getDraws()});
        }
    }

    public void updateSavedGames(List<String> gameNames) {
        savedGamesListModel.clear();
        for (String name : gameNames) {
            savedGamesListModel.addElement(name);
        }
    }

    public String getSelectedSavedGame() {
        return savedGamesList.getSelectedValue();
    }

    public String getWhitePlayerSelection() {
        Object item = whitePlayerCombo.getSelectedItem();
        return item != null ? item.toString() : null;
    }

    public String getBlackPlayerSelection() {
        Object item = blackPlayerCombo.getSelectedItem();
        return item != null ? item.toString() : null;
    }

    public String getNewPlayerName() {
        return newPlayerField.getText().trim();
    }

    public void clearNewPlayerField() {
        newPlayerField.setText("");
    }

    public void populatePlayerCombos(List<PlayerProfile> profiles) {
        whitePlayerCombo.removeAllItems();
        blackPlayerCombo.removeAllItems();
        for (PlayerProfile p : profiles) {
            whitePlayerCombo.addItem(p.getUsername());
            blackPlayerCombo.addItem(p.getUsername());
        }
        // Set defaults if possible
        if (profiles.size() >= 2) {
            blackPlayerCombo.setSelectedIndex(1);
        }
    }

    public void setMatchDetails(String white, String black) {
        matchTitleLabel.setText("Match: " + white + " (White) vs " + black + " (Black)");
    }

    public void setTurnIndicator(Color color) {
        turnIndicatorLabel.setText("Turn: " + color.toString());
    }

    public void setCheckStatus(String status) {
        checkStatusLabel.setText(status);
    }

    public void updateBoard(Board board) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                JButton btn = boardButtons[r][c];
                // Reset background to default grid color
                java.awt.Color bg = ((r + c) % 2 == 1) ? COLOR_LIGHT : COLOR_DARK;
                btn.setBackground(bg);

                Piece piece = board.getPiece(new Position(r, c));
                if (piece != null) {
                    btn.setText(getPieceSymbol(piece));
                    // Highlight colors slightly to make readable on both tile backgrounds
                    if (piece.getColor() == Color.WHITE) {
                        btn.setForeground(new java.awt.Color(255, 255, 255));
                        // Add shadow to make white text visible on light tiles
                        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
                            @Override
                            protected void paintText(Graphics g, AbstractButton b, Rectangle textRect, String text) {
                                Graphics2D g2d = (Graphics2D) g;
                                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                                g2d.setColor(java.awt.Color.BLACK);
                                g2d.drawString(text, textRect.x + 1, textRect.y + g2d.getFontMetrics().getAscent() + 1);
                                g2d.setColor(java.awt.Color.WHITE);
                                g2d.drawString(text, textRect.x, textRect.y + g2d.getFontMetrics().getAscent());
                            }
                        });
                    } else {
                        btn.setForeground(new java.awt.Color(33, 33, 33));
                        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
                    }
                } else {
                    btn.setText("");
                }
            }
        }
    }

    public void highlightSquare(Position pos, boolean selected) {
        if (pos.isValid()) {
            boardButtons[pos.getRow()][pos.getCol()].setBackground(selected ? COLOR_SELECTED : COLOR_HIGHLIGHT);
        }
    }

    public void updateMoveHistory(List<Move> history) {
        StringBuilder sb = new StringBuilder();
        int count = 1;
        for (int i = 0; i < history.size(); i += 2) {
            sb.append(count).append(". ").append(history.get(i).toAlgebraic());
            if (i + 1 < history.size()) {
                sb.append("   ").append(history.get(i + 1).toAlgebraic());
            }
            sb.append("\n");
            count++;
        }
        moveHistoryArea.setText(sb.toString());
    }

    public String showSaveGameDialog() {
        return JOptionPane.showInputDialog(this, "Enter a name for this save file:", "Save Game", JOptionPane.QUESTION_MESSAGE);
    }

    public int showConfirm(String title, String message) {
        return JOptionPane.showConfirmDialog(this, message, title, JOptionPane.YES_NO_OPTION);
    }

    public void showMessage(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public String showPromotionDialog() {
        Object[] options = {"Queen (Q)", "Rook (R)", "Bishop (B)", "Knight (N)"};
        int val = JOptionPane.showOptionDialog(this,
                "Pawn reached the end. Select piece to promote to:",
                "Pawn Promotion",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);
        switch (val) {
            case 1:  return "R";
            case 2:  return "B";
            case 3:  return "N";
            default: return "Q";
        }
    }

    private String getPieceSymbol(Piece p) {
        if (p == null) return "";
        boolean isWhite = p.getColor() == Color.WHITE;
        String type = p.getType();
        switch (type) {
            case "King":   return isWhite ? "\u2654" : "\u265A";
            case "Queen":  return isWhite ? "\u2655" : "\u265B";
            case "Rook":   return isWhite ? "\u2656" : "\u265C";
            case "Bishop": return isWhite ? "\u2657" : "\u265D";
            case "Knight": return isWhite ? "\u2658" : "\u265E";
            case "Pawn":   return isWhite ? "\u2659" : "\u265F";
            default:       return "";
        }
    }

    // ----------------------------------------------------------- Event Listeners

    public void addBoardButtonListener(int r, int c, ActionListener listener) {
        boardButtons[r][c].addActionListener(listener);
    }

    public void addRegisterBtnListener(ActionListener listener) {
        registerPlayerBtn.addActionListener(listener);
    }

    public void addStartMatchListener(ActionListener listener) {
        startGameBtn.addActionListener(listener);
    }

    public void addLoadGameListener(ActionListener listener) {
        loadGameBtn.addActionListener(listener);
    }

    public void addDeleteGameListener(ActionListener listener) {
        deleteGameBtn.addActionListener(listener);
    }

    public void addSaveGameListener(ActionListener listener) {
        saveGameBtn.addActionListener(listener);
    }

    public void addResignListener(ActionListener listener) {
        resignBtn.addActionListener(listener);
    }

    public void addExitListener(ActionListener listener) {
        exitBtn.addActionListener(listener);
    }
}
