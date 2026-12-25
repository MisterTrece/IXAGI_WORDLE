package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class WordleFrame extends JFrame {

    private static final Color BG_COLOR = Color.WHITE;
    private static final Color GREEN_COLOR = new Color(122, 162, 92);
    private static final Color ORANGE_COLOR = new Color(230, 145, 45);
    private static final Color ABSENT_COLOR = new Color(95, 99, 102);
    private static final Color EMPTY_CELL_BG = new Color(25, 25, 25);
    private static final Color KEY_DEFAULT_BG = new Color(204, 210, 216);
    private static final Color INK_BLACK = new Color(15, 15, 15);

    private static final Dimension CELL_SIZE = new Dimension(44, 44);

    private static final String[][] KEYBOARD_ROWS = {
            {"Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"},
            {"A", "S", "D", "F", "G", "H", "J", "K", "L"},
            {"ENTER", "Z", "X", "C", "V", "B", "N", "M", "DELETE"}
    };

    private final Game game;
    private final Runnable onBack;

    private final TileLabel[][] cells;
    private final Map<String, JButton> keyButtons = new HashMap<>();
    private final Map<String, LetterResult> keyStates = new HashMap<>();
    private final EnumMap<LetterResult, Integer> priority = new EnumMap<>(LetterResult.class);

    private final StringBuilder currentGuess = new StringBuilder();
    private JButton newGameButton;
    private JLabel message;
    private KeyEventDispatcher keyDispatcher;

    public WordleFrame(Game game) {
        this(game, null);
    }

    public WordleFrame(Game game, Runnable onBack) {
        this.game = game;
        this.onBack = onBack;
        this.cells = new TileLabel[Game.MAX_ATTEMPTS][Game.WORD_LENGTH];

        priority.put(LetterResult.ABSENT, 1);
        priority.put(LetterResult.PRESENT, 2);
        priority.put(LetterResult.CORRECT, 3);

        setTitle("Wordle - Eguneko Hitza");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel content = new JPanel(new BorderLayout(6, 6));
        content.setBackground(BG_COLOR);
        content.setBorder(BorderFactory.createEmptyBorder(10, 16, 12, 16));

        content.add(createHeader(), BorderLayout.NORTH);
        content.add(createBoard(), BorderLayout.CENTER);
        content.add(createBottomArea(), BorderLayout.SOUTH);

        setContentPane(content);
        installPhysicalKeyboardListener();
        installCleanupOnClose();

        pack();
        setMinimumSize(new Dimension(540, 600));
        setLocationRelativeTo(null);
    }

    private JComponent createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("EGUNEKO HITZA", SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        title.setForeground(INK_BLACK);

        JButton backBtn = new JButton("← Atzera");
        backBtn.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        backBtn.setForeground(INK_BLACK);
        backBtn.setBackground(BG_COLOR);
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            dispose();
            if (onBack != null) {
                onBack.run();
            }
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        right.setOpaque(false);
        right.add(backBtn);

        JPanel leftSpacer = new JPanel();
        leftSpacer.setOpaque(false);
        leftSpacer.setPreferredSize(right.getPreferredSize());

        header.add(leftSpacer, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    private JPanel createBoard() {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        wrapper.setOpaque(false);

        JPanel board = new JPanel(new GridLayout(Game.MAX_ATTEMPTS, Game.WORD_LENGTH, 5, 5));
        board.setOpaque(false);

        Font font = new Font(Font.SANS_SERIF, Font.BOLD, 20);

        for (int row = 0; row < Game.MAX_ATTEMPTS; row++) {
            for (int col = 0; col < Game.WORD_LENGTH; col++) {
                TileLabel cell = new TileLabel();
                cell.setPreferredSize(CELL_SIZE);
                cell.setMinimumSize(CELL_SIZE);
                cell.setMaximumSize(CELL_SIZE);
                cell.setFont(font);
                cell.setTileColor(EMPTY_CELL_BG, Color.WHITE);
                cells[row][col] = cell;
                board.add(cell);
            }
        }

        wrapper.add(board);
        return wrapper;
    }

    private JPanel createBottomArea() {
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        bottom.add(createKeyboard());
        bottom.add(Box.createVerticalStrut(6));

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        statusRow.setOpaque(false);

        message = new JLabel(initialMessage());
        message.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        message.setForeground(INK_BLACK);

        newGameButton = new JButton("Nueva partida");
        newGameButton.setEnabled(false);
        newGameButton.addActionListener(e -> resetGame());

        statusRow.add(message);
        statusRow.add(newGameButton);

        bottom.add(statusRow);
        return bottom;
    }

    private JPanel createKeyboard() {
        JPanel kb = new JPanel();
        kb.setOpaque(false);
        kb.setLayout(new BoxLayout(kb, BoxLayout.Y_AXIS));

        for (String[] rowKeys : KEYBOARD_ROWS) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 3));
            rowPanel.setOpaque(false);

            for (String key : rowKeys) {
                JButton btn = new JButton(key);
                btn.setMargin(new Insets(0, 0, 0, 0));
                boolean wide = "ENTER".equals(key) || "DELETE".equals(key);
                Dimension size = wide ? new Dimension(72, 42) : new Dimension(42, 42);

                btn.setPreferredSize(size);
                btn.setMinimumSize(size);
                btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, wide ? 11 : 14));
                btn.setBackground(KEY_DEFAULT_BG);
                btn.setForeground(INK_BLACK);
                btn.setBorderPainted(false);
                btn.setFocusPainted(false);
                btn.setContentAreaFilled(true);
                btn.setOpaque(true);
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                btn.addActionListener(e -> onVirtualKeyPressed(key));

                if (!wide) {
                    keyButtons.put(key, btn);
                }
                rowPanel.add(btn);
            }
            kb.add(rowPanel);
        }

        return kb;
    }

    private void installPhysicalKeyboardListener() {
        keyDispatcher = event -> {
            if (event.getID() != KeyEvent.KEY_PRESSED || !isActive() || game.isFinished()) {
                return false;
            }
            int code = event.getKeyCode();
            if (code == KeyEvent.VK_ENTER) {
                submitWord();
                return true;
            }
            if (code == KeyEvent.VK_BACK_SPACE || code == KeyEvent.VK_DELETE) {
                deleteLetter();
                return true;
            }
            char ch = Character.toUpperCase(event.getKeyChar());
            if ((ch >= 'A' && ch <= 'Z') || ch == 'Ñ') {
                addLetter(String.valueOf(ch));
                return true;
            }
            return false;
        };
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(keyDispatcher);
    }

    private void installCleanupOnClose() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (keyDispatcher != null) {
                    KeyboardFocusManager.getCurrentKeyboardFocusManager()
                            .removeKeyEventDispatcher(keyDispatcher);
                    keyDispatcher = null;
                }
            }
        });
    }

    private void onVirtualKeyPressed(String key) {
        if (game.isFinished()) {
            return;
        }
        if ("ENTER".equals(key)) {
            submitWord();
        } else if ("DELETE".equals(key)) {
            deleteLetter();
        } else {
            addLetter(key);
        }
    }

    private void addLetter(String letter) {
        if (currentGuess.length() >= Game.WORD_LENGTH) {
            return;
        }
        int row = game.getAttempts().size();
        int col = currentGuess.length();
        currentGuess.append(letter);
        cells[row][col].setText(letter);
        cells[row][col].setTileColor(Color.WHITE, INK_BLACK);
    }

    private void deleteLetter() {
        if (currentGuess.length() == 0) {
            return;
        }
        int row = game.getAttempts().size();
        int col = currentGuess.length() - 1;
        currentGuess.deleteCharAt(col);
        cells[row][col].setText("");
        cells[row][col].setTileColor(EMPTY_CELL_BG, Color.WHITE);
    }

    private void submitWord() {
        try {
            String guess = currentGuess.toString();
            Attempt attempt = game.tryWord(guess);
            int row = game.getAttempts().size() - 1;
            paintAttempt(row, attempt);
            currentGuess.setLength(0);

            if (game.isFinished()) {
                finishGame();
            } else {
                message.setText("Te quedan " + game.getRemainingAttempts() + " intentos.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            message.setText(e.getMessage());
        }
    }

    private void paintAttempt(int row, Attempt attempt) {
        for (int col = 0; col < Game.WORD_LENGTH; col++) {
            String letter = String.valueOf(attempt.getWord().charAt(col));
            LetterResult result = attempt.getResults().get(col);

            TileLabel cell = cells[row][col];
            cell.setText(letter);

            if (result == LetterResult.CORRECT) {
                cell.setTileColor(GREEN_COLOR, Color.WHITE);
            } else if (result == LetterResult.PRESENT) {
                cell.setTileColor(ORANGE_COLOR, Color.WHITE);
            } else {
                cell.setTileColor(ABSENT_COLOR, Color.WHITE);
            }

            updateKeyboardState(letter, result);
        }
    }

    private void updateKeyboardState(String letter, LetterResult newResult) {
        LetterResult previous = keyStates.get(letter);
        if (previous != null && priority.get(previous) >= priority.get(newResult)) {
            return;
        }
        keyStates.put(letter, newResult);

        JButton btn = keyButtons.get(letter);
        if (btn == null) {
            return;
        }
        if (newResult == LetterResult.CORRECT) {
            btn.setBackground(GREEN_COLOR);
            btn.setForeground(Color.WHITE);
        } else if (newResult == LetterResult.PRESENT) {
            btn.setBackground(ORANGE_COLOR);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(ABSENT_COLOR);
            btn.setForeground(Color.WHITE);
        }
    }

    private void finishGame() {
        newGameButton.setEnabled(true);
        if (game.hasWon()) {
            message.setText("¡Has acertado en " + game.getAttempts().size() + " intentos!");
        } else {
            message.setText("La palabra era: " + game.getTargetWord());
        }
    }

    private void resetGame() {
        game.startNewGame();
        currentGuess.setLength(0);
        keyStates.clear();

        for (int row = 0; row < Game.MAX_ATTEMPTS; row++) {
            for (int col = 0; col < Game.WORD_LENGTH; col++) {
                cells[row][col].setText("");
                cells[row][col].setTileColor(EMPTY_CELL_BG, Color.WHITE);
            }
        }

        for (JButton btn : keyButtons.values()) {
            btn.setBackground(KEY_DEFAULT_BG);
            btn.setForeground(INK_BLACK);
        }

        newGameButton.setEnabled(false);
        message.setText(initialMessage());
    }

    private String initialMessage() {
        return "Escribe o pulsa letras (" + Game.WORD_LENGTH + " letras) y pulsa ENTER.";
    }

    private static class TileLabel extends JLabel {
        private Color fillColor = EMPTY_CELL_BG;

        TileLabel() {
            super("", SwingConstants.CENTER);
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredSize() {
            return CELL_SIZE;
        }

        @Override
        public Dimension getMinimumSize() {
            return CELL_SIZE;
        }

        void setTileColor(Color fill, Color text) {
            this.fillColor = fill;
            setForeground(text);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}