package chess.view;

import chess.database.PlayerProfile;
import chess.model.Board;
import chess.model.Color;
import chess.model.Move;
import chess.model.Position;
import chess.pieces.Piece;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Swing GUI for the two-player local Chess Game.
 * View layer of MVC — no game logic here.
 */
public class GUIDisplay extends JFrame {

    // ----------------------------------------------------------------- Layout
    private final CardLayout cardLayout;
    private final JPanel containerPanel;

    // ----------------------------------------------------------------- Menu
    private JTextField whiteNameField;
    private JTextField blackNameField;
    private JButton startGameBtn;
    private JList<String> savedGamesList;
    private DefaultListModel<String> savedGamesListModel;
    private JButton loadGameBtn;
    private JButton deleteGameBtn;

    // ----------------------------------------------------------------- Game
    private final JButton[][] boardButtons = new JButton[8][8];
    private JLabel matchTitleLabel;
    private JLabel turnIndicatorLabel;
    private JLabel checkStatusLabel;
    private JTextArea moveHistoryArea;
    private JButton saveGameBtn;
    private JButton resignBtn;
    private JButton backMenuBtn;

    // ----------------------------------------------------------------- Colors
    private static final Color BOARD_LIGHT   = new Color(240, 217, 181);
    private static final Color BOARD_DARK    = new Color(181, 136, 99);
    private static final Color SEL_COLOR     = new Color(247, 236, 121);
    private static final Color HINT_COLOR    = new Color(106, 176, 76, 180);
    private static final Color BG_DARK       = new Color(30, 30, 30);
    private static final Color BG_PANEL      = new Color(45, 45, 45);
    private static final Color TEXT_LIGHT    = new Color(230, 230, 230);
    private static final Color ACCENT        = new Color(101, 67, 33);   // chess brown

    public GUIDisplay() {
        super("Chess");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        cardLayout      = new CardLayout();
        containerPanel  = new JPanel(cardLayout);
        containerPanel.add(createMenuPanel(), "MENU");
        containerPanel.add(createGamePanel(), "GAME");

        add(containerPanel);
        cardLayout.show(containerPanel, "MENU");
    }

    // =========================================================== MENU PANEL ==

    private JPanel createMenuPanel() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BG_DARK);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_PANEL);
        card.setBorder(new EmptyBorder(30, 40, 30, 40));
        card.setMaximumSize(new Dimension(480, 600));

        // Title
        JLabel title = new JLabel("Chess", JLabel.CENTER);
        title.setFont(new Font("Georgia", Font.BOLD, 42));
        title.setForeground(new Color(205, 170, 100));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(6));

        JLabel subtitle = new JLabel("Two-Player Local Game", JLabel.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(150, 150, 150));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(28));

        // ---- New Game section ----
        card.add(sectionLabel("NEW GAME"));
        card.add(Box.createVerticalStrut(10));
        card.add(fieldRow("White Player Name:", whiteNameField = nameField("White")));
        card.add(Box.createVerticalStrut(8));
        card.add(fieldRow("Black Player Name:", blackNameField = nameField("Black")));
        card.add(Box.createVerticalStrut(16));

        startGameBtn = accentButton("Start Game");
        card.add(startGameBtn);
        card.add(Box.createVerticalStrut(24));

        // ---- Saved Games section ----
        card.add(sectionLabel("SAVED GAMES"));
        card.add(Box.createVerticalStrut(8));

        savedGamesListModel = new DefaultListModel<>();
        savedGamesList      = new JList<>(savedGamesListModel);
        savedGamesList.setFont(new Font("SansSerif", Font.PLAIN, 13));
        savedGamesList.setBackground(new Color(55, 55, 55));
        savedGamesList.setForeground(TEXT_LIGHT);
        savedGamesList.setSelectionBackground(ACCENT);
        savedGamesList.setSelectionForeground(Color.WHITE);
        savedGamesList.setFixedCellHeight(26);

        JScrollPane scroll = new JScrollPane(savedGamesList);
        scroll.setPreferredSize(new Dimension(380, 100));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setBorder(new LineBorder(new Color(80, 80, 80)));
        card.add(scroll);
        card.add(Box.createVerticalStrut(8));

        JPanel loadBtns = new JPanel(new GridLayout(1, 2, 8, 0));
        loadBtns.setOpaque(false);
        loadBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        loadGameBtn   = plainButton("Load Selected");
        deleteGameBtn = plainButton("Delete Selected");
        loadBtns.add(loadGameBtn);
        loadBtns.add(deleteGameBtn);
        card.add(loadBtns);

        root.add(card);
        return root;
    }

    // =========================================================== GAME PANEL ==

    private JPanel createGamePanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        // ---- Top bar ----
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        matchTitleLabel = new JLabel("Chess", JLabel.LEFT);
        matchTitleLabel.setFont(new Font("Georgia", Font.BOLD, 20));
        matchTitleLabel.setForeground(new Color(205, 170, 100));

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        statusPanel.setOpaque(false);

        turnIndicatorLabel = new JLabel("White's Turn");
        turnIndicatorLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        turnIndicatorLabel.setForeground(TEXT_LIGHT);

        checkStatusLabel = new JLabel("");
        checkStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        checkStatusLabel.setForeground(new Color(230, 76, 60));

        statusPanel.add(turnIndicatorLabel);
        statusPanel.add(checkStatusLabel);
        topBar.add(matchTitleLabel, BorderLayout.WEST);
        topBar.add(statusPanel, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // ---- Board ----
        JPanel boardWrapper = new JPanel(new GridBagLayout());
        boardWrapper.setOpaque(false);

        JPanel boardPanel = new JPanel(new GridLayout(8, 8));
        boardPanel.setPreferredSize(new Dimension(480, 480));
        boardPanel.setBorder(new LineBorder(ACCENT, 4));

        // Build 64 buttons — row 7 at top visually = rank 8
        for (int r = 7; r >= 0; r--) {
            for (int c = 0; c < 8; c++) {
                JButton btn = new JButton();
                btn.setFont(new Font("SansSerif", Font.BOLD, 17));
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setOpaque(true);
                btn.setBackground(((r + c) % 2 == 1) ? BOARD_LIGHT : BOARD_DARK);
                boardButtons[r][c] = btn;
                boardPanel.add(btn);
            }
        }
        boardWrapper.add(boardPanel);
        root.add(boardWrapper, BorderLayout.CENTER);

        // ---- Right sidebar ----
        JPanel sidebar = new JPanel(new BorderLayout(0, 12));
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(220, 0));

        // Move history
        JPanel histBox = new JPanel(new BorderLayout());
        histBox.setBackground(BG_PANEL);
        histBox.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(new Color(80,80,80)), "Move History",
            0, 0, new Font("SansSerif", Font.BOLD, 12), TEXT_LIGHT));

        moveHistoryArea = new JTextArea();
        moveHistoryArea.setEditable(false);
        moveHistoryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        moveHistoryArea.setBackground(new Color(38, 38, 38));
        moveHistoryArea.setForeground(TEXT_LIGHT);
        moveHistoryArea.setBorder(new EmptyBorder(4,6,4,6));
        JScrollPane histScroll = new JScrollPane(moveHistoryArea);
        histScroll.setBorder(null);
        histBox.add(histScroll, BorderLayout.CENTER);
        sidebar.add(histBox, BorderLayout.CENTER);

        // Buttons
        JPanel btnBox = new JPanel(new GridLayout(3, 1, 0, 8));
        btnBox.setOpaque(false);

        saveGameBtn = plainButton("Save Game");
        resignBtn   = plainButton("Resign");
        resignBtn.setBackground(new Color(180, 50, 40));
        resignBtn.setForeground(Color.WHITE);
        backMenuBtn = plainButton("Main Menu");

        btnBox.add(saveGameBtn);
        btnBox.add(resignBtn);
        btnBox.add(backMenuBtn);
        sidebar.add(btnBox, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.EAST);
        return root;
    }

    // ========================================================= HELPER BUILDERS

    private JTextField nameField(String placeholder) {
        JTextField f = new JTextField(placeholder, 16);
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        f.setBackground(new Color(60, 60, 60));
        f.setForeground(TEXT_LIGHT);
        f.setCaretColor(TEXT_LIGHT);
        f.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(90,90,90)),
            new EmptyBorder(4, 8, 4, 8)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        return f;
    }

    private JPanel fieldRow(String labelText, JTextField field) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(TEXT_LIGHT);
        lbl.setPreferredSize(new Dimension(140, 34));
        row.add(lbl, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setForeground(new Color(140, 140, 140));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton accentButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return btn;
    }

    private JButton plainButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setBackground(new Color(65, 65, 65));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        return btn;
    }

    // ============================================================ VIEW UPDATES

    public void showMenu()       { cardLayout.show(containerPanel, "MENU"); }
    public void showGameScreen() { cardLayout.show(containerPanel, "GAME"); }

    public String getWhiteNameInput() { return whiteNameField.getText().trim(); }
    public String getBlackNameInput()  { return blackNameField.getText().trim(); }

    public String getSelectedSavedGame() { return savedGamesList.getSelectedValue(); }

    public void updateSavedGames(List<String> names) {
        savedGamesListModel.clear();
        for (String n : names) savedGamesListModel.addElement(n);
    }

    public void setMatchTitle(String white, String black) {
        matchTitleLabel.setText(white + " (White)  vs  " + black + " (Black)");
    }

    public void setTurnIndicator(Color color, String playerName) {
        String side = (color == Color.WHITE) ? "White" : "Black";
        turnIndicatorLabel.setText(playerName + "'s turn  (" + side + ")");
    }

    public void setCheckStatus(String msg) {
        checkStatusLabel.setText(msg);
    }

    /** Render the board. White pieces = white text on dark bg pill, Black pieces = black text on light bg. */
    public void updateBoard(Board board) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                JButton btn = boardButtons[r][c];
                Color tileBg = ((r + c) % 2 == 1) ? BOARD_LIGHT : BOARD_DARK;
                btn.setBackground(tileBg);

                Piece p = board.getPiece(new Position(r, c));
                if (p != null) {
                    btn.setText(pieceLabel(p));
                    // White pieces: dark navy text (visible on both light/dark tiles)
                    // Black pieces: very dark charcoal text, bold — visually distinct from white pieces
                    if (p.getColor() == Color.WHITE) {
                        btn.setForeground(new Color(255, 255, 255));
                        // White tile with white piece needs a shadow bg
                        if ((r + c) % 2 == 1) {
                            // light tile — invert button bg to dark so white text readable
                            btn.setBackground(new Color(100, 80, 60));
                        }
                    } else {
                        btn.setForeground(new Color(15, 15, 15));
                    }
                } else {
                    btn.setText("");
                    btn.setForeground(Color.BLACK);
                }
            }
        }
    }

    public void highlightSquare(Position pos, boolean selected) {
        if (pos != null && pos.isValid()) {
            boardButtons[pos.getRow()][pos.getCol()]
                .setBackground(selected ? SEL_COLOR : HINT_COLOR);
        }
    }

    public void updateMoveHistory(List<Move> history) {
        StringBuilder sb = new StringBuilder();
        int n = 1;
        for (int i = 0; i < history.size(); i += 2) {
            sb.append(String.format("%-4d", n))
              .append(history.get(i).toString());
            if (i + 1 < history.size()) {
                sb.append("   ").append(history.get(i + 1).toString());
            }
            sb.append("\n");
            n++;
        }
        moveHistoryArea.setText(sb.toString());
        moveHistoryArea.setCaretPosition(moveHistoryArea.getDocument().getLength());
    }

    // ----------------------------------------------------------- Piece Labels

    /** Returns piece letter. White = UPPERCASE, Black = lowercase. */
    private String pieceLabel(Piece p) {
        String t = p.getType();
        String letter;
        switch (t) {
            case "King":   letter = "K"; break;
            case "Queen":  letter = "Q"; break;
            case "Rook":   letter = "R"; break;
            case "Bishop": letter = "B"; break;
            case "Knight": letter = "N"; break;
            case "Pawn":   letter = "P"; break;
            default:       return "";
        }
        return (p.getColor() == Color.WHITE) ? letter : letter.toLowerCase();
    }

    // ----------------------------------------------------------- Dialogs

    public String showSaveDialog() {
        return JOptionPane.showInputDialog(this, "Save name:", "Save Game", JOptionPane.PLAIN_MESSAGE);
    }

    public boolean showConfirm(String title, String msg) {
        return JOptionPane.showConfirmDialog(this, msg, title, JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public void showMessage(String title, String msg) {
        JOptionPane.showMessageDialog(this, msg, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public String showPromotionDialog() {
        Object[] opts = {"Queen", "Rook", "Bishop", "Knight"};
        int v = JOptionPane.showOptionDialog(this,
            "Promote pawn to:", "Pawn Promotion",
            JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, opts, opts[0]);
        switch (v) { case 1: return "R"; case 2: return "B"; case 3: return "N"; default: return "Q"; }
    }

    // ----------------------------------------------------------- Listeners

    public void addStartMatchListener(ActionListener l)  { startGameBtn.addActionListener(l); }
    public void addLoadGameListener(ActionListener l)    { loadGameBtn.addActionListener(l); }
    public void addDeleteGameListener(ActionListener l)  { deleteGameBtn.addActionListener(l); }
    public void addSaveGameListener(ActionListener l)    { saveGameBtn.addActionListener(l); }
    public void addResignListener(ActionListener l)      { resignBtn.addActionListener(l); }
    public void addBackMenuListener(ActionListener l)    { backMenuBtn.addActionListener(l); }

    public void addBoardButtonListener(int r, int c, ActionListener l) {
        boardButtons[r][c].addActionListener(l);
    }

    // ---- Kept for leaderboard/player combo compatibility (no-op if not used) ----
    public void updateLeaderboard(List<PlayerProfile> profiles) { /* not shown in simplified menu */ }
    public void populatePlayerCombos(List<PlayerProfile> profiles) { /* replaced by name text fields */ }
    public void clearNewPlayerField() { /* no longer used */ }
    public String getNewPlayerName()  { return ""; }
    public void addRegisterBtnListener(ActionListener l) { /* removed */ }
}
