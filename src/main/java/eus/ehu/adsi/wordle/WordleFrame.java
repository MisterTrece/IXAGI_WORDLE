package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Date;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class WordleFrame extends JFrame {

    private static final Color BG_COLOR = Color.WHITE;
    private static final Color GREEN_COLOR = new Color(122, 162, 92);
    private static final Color ORANGE_COLOR = new Color(230, 145, 45);
    private static final Color ABSENT_COLOR = new Color(95, 99, 102);
    private static final Color EMPTY_CELL_BG = new Color(15, 15, 15);
    private static final Color ACTIVE_BORDER = new Color(124, 77, 255);
    private static final Color KEY_DEFAULT_BG = new Color(204, 210, 216);
    private static final Color INK_BLACK = new Color(15, 15, 15);

    private static final Dimension CELL_SIZE = new Dimension(44, 44);

    private static final String[][] KEYBOARD_ROWS = {
            {"Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"},
            {"A", "S", "D", "F", "G", "H", "J", "K", "L"},
            {"ENTER", "Z", "X", "C", "V", "B", "N", "M", "DELETE"}
    };

    private final Game game;
    private final JokuModu jokuModu;
    private final ErronkaInfo erronka;
    private final int wordLength;
    private final int maxAttempts;
    private final Dimension cellSize;
    private final Runnable onBack;
    private final PartidaEgoera partidaEgoera;

    private final TileLabel[][] cells;
    private final Map<String, JButton> keyButtons = new HashMap<>();
    private final Map<String, LetterResult> keyStates = new HashMap<>();
    private final EnumMap<LetterResult, Integer> priority = new EnumMap<>(LetterResult.class);

    private final StringBuilder currentGuess = new StringBuilder();
    /*private JButton newGameButton;*/
    private JLabel message;
    private JPanel timerBox;
    private StopwatchPanel stopwatchPanel;
    private JLabel timerLabel;
    private Timer countdownTimer;
    private int remainingSeconds;
    private boolean timedOut;
    private boolean emaitzaGordeta = false;
    private KeyEventDispatcher keyDispatcher;

    public WordleFrame(Game game) {
        this(game, null, null, null, null);
    }

    public WordleFrame(Game game, Runnable onBack) {
        this(game, null, null, null, onBack);
    }

    public WordleFrame(Game game, JokuModu jokuModu, Runnable onBack) {
        this(game, jokuModu, null, null, onBack);
    }

    public WordleFrame(Game game, ErronkaInfo erronka, Runnable onBack) {this(game, null, null, erronka, onBack);}

    public WordleFrame(Game game, JokuModu jokuModu, PartidaEgoera partidaEgoera, ErronkaInfo erronka, Runnable onBack) {
        this.game = game;
        this.jokuModu = jokuModu;
        this.partidaEgoera = partidaEgoera;
        this.erronka = erronka;
        this.wordLength = game.getWordLength();
        this.maxAttempts = (jokuModu != null && jokuModu.getSaiakera() > 0)
                ? jokuModu.getSaiakera()
                : game.getMaxAttempts();
        int side = wordLength > 8 ? 36 : (wordLength > 6 ? 40 : 44);
        this.cellSize = new Dimension(side, side);
        this.onBack = onBack;
        this.cells = new TileLabel[maxAttempts][game.getWordLength()];

        priority.put(LetterResult.ABSENT, 1);
        priority.put(LetterResult.PRESENT, 2);
        priority.put(LetterResult.CORRECT, 3);

        setTitle("Wordle - " + modeTitle());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel content = new JPanel(new BorderLayout(6, 6));
        content.setBackground(BG_COLOR);
        content.setBorder(BorderFactory.createEmptyBorder(10, 16, 12, 16));

        content.add(createHeader(), BorderLayout.NORTH);
        content.add(createBoard(), BorderLayout.CENTER);
        content.add(createBottomArea(), BorderLayout.SOUTH);

        setContentPane(content);
     // Aurreko saiakerak taulan erakusten ditu.
        berreskuratuSaiakerak();
        highlightActiveCell();
        installPhysicalKeyboardListener();
        installCleanupOnClose();
        initTimerIfNeeded();

        pack();
        setMinimumSize(new Dimension(560, 620));
        setLocationRelativeTo(null);
    }

    private String modeTitle() {
        if (jokuModu == null) {
            return "Eguneko Hitza";
        }
        return switch (jokuModu.getIdModua()) {
            case 1 -> "Eguneko Hitza";
            case 2 -> "Lasterketa Modua";
            case 3 -> "Praktika Modua";
            default -> "Modua " + jokuModu.getIdModua();
        };
    }

    /*Aurreko saiakerak berreskuratzen ditu eta taulan erakusten ditu.*/
    private void berreskuratuSaiakerak() {

        // Gordetako saiakera guztiak taulan berriro margotzen ditu.
        for (int i = 0; i < game.getAttempts().size(); i++) {

            Attempt attempt = game.getAttempts().get(i);

            paintAttempt(i, attempt);
        }
    }
    private JComponent createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel(modeTitle().toUpperCase(), SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        title.setForeground(INK_BLACK);

        stopwatchPanel = new StopwatchPanel();
        timerLabel = new JLabel("", SwingConstants.CENTER);
        timerLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        timerLabel.setForeground(INK_BLACK);

        timerBox = new JPanel();
        timerBox.setOpaque(false);
        timerBox.setLayout(new BoxLayout(timerBox, BoxLayout.Y_AXIS));
        stopwatchPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        timerBox.add(stopwatchPanel);
        timerBox.add(timerLabel);
        timerBox.setVisible(false);

        JButton backBtn = new JButton("← Atzera");
        backBtn.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        backBtn.setForeground(INK_BLACK);
        backBtn.setBackground(BG_COLOR);
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            gordeGeratzenDenbora();
            stopTimer();
            dispose();
            if (onBack != null) {
                onBack.run();
            }
        });

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        rightBox.setOpaque(false);
        rightBox.add(backBtn);

        Dimension sideSize = new Dimension(105, 76);
        timerBox.setPreferredSize(sideSize);
        rightBox.setPreferredSize(sideSize);

        header.add(timerBox, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        header.add(rightBox, BorderLayout.EAST);

        return header;
    }

    private JPanel createBoard() {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        wrapper.setOpaque(false);

        JPanel board = new JPanel(new GridLayout(maxAttempts, game.getWordLength(), 6, 6));
        board.setOpaque(false);

        Font font = new Font(Font.SANS_SERIF, Font.BOLD, 20);

        for (int row = 0; row < maxAttempts; row++) {
            for (int col = 0; col < game.getWordLength(); col++) {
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
/** ESTE BOTON NO TIENE MUCHO SENTIDO
        newGameButton = new JButton("Nueva partida");
        newGameButton.setEnabled(false);
        newGameButton.addActionListener(e -> resetGame());
        
     // Lasterketa moduan ezkutatu egiten du.
        if (jokuModu != null && jokuModu.getIdModua() == 2) {
            newGameButton.setVisible(false);
        }
       statusRow.add(newGameButton);
*/
        statusRow.add(message);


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

    /*Tenporizadorea hasieratzen du eta aurreko saiotik geratutako denbora berreskuratzen du.*/
    private void initTimerIfNeeded() {

        stopTimer();
        timedOut = false;

        float denbora = (jokuModu != null) ? jokuModu.getDenbora() : 0f;

        if (denbora <= 0f) {
            if (timerBox != null) {
                timerBox.setVisible(false);
            }
            return;
        }

        if (timerBox != null) {
            timerBox.setVisible(true);
        }

        // Aurreko saiotik geratutako denbora berreskuratzen du.
        if (partidaEgoera != null) {
            if (partidaEgoera.getGeratzenDenbora() <= 0) {
                remainingSeconds = Math.round(denbora);
                partidaEgoera.setGeratzenDenbora(remainingSeconds);
            } else {
                remainingSeconds = partidaEgoera.getGeratzenDenbora();
            }
        } else {
            remainingSeconds = Math.round(denbora);
        }

        updateTimerLabel();

        // Segundo bakoitzean geratzen den denbora eguneratzen du.
        countdownTimer = new Timer(1000, e -> {

            remainingSeconds--;

            if (partidaEgoera != null) {
                partidaEgoera.setGeratzenDenbora(remainingSeconds);
            }

            if (remainingSeconds <= 0) {
                remainingSeconds = 0;
                timedOut = true;
                if (partidaEgoera != null) {
                    partidaEgoera.setAmaituta(true);
                }
                updateTimerLabel();
                stopTimer();
                clearActiveCell();
               /* newGameButton.setEnabled(true);*/
             // Denbora agortzean porrota erakusten du.
                message.setText("DENBORA AMAITU DA! Partida galdu duzu.");
                notifyResult(false);

            } 
            else {
                updateTimerLabel();
            }
        });

        countdownTimer.start();
    }


    private void updateTimerLabel() {
        int mins = remainingSeconds / 60;
        int secs = remainingSeconds % 60;
        timerLabel.setText(String.format("%d:%02d", mins, secs));
    }

    private void stopTimer() {

        if (countdownTimer != null) {
            countdownTimer.stop();
            countdownTimer = null;
        }
    }
    
    /*Lasterketa moduan geratzen den denbora gordetzen du.*/
    private void gordeGeratzenDenbora() {

        if (jokuModu != null && jokuModu.getIdModua() == 2 && partidaEgoera != null) {

            partidaEgoera.setGeratzenDenbora(remainingSeconds);
        }
    }

    private boolean isInputLocked() {
        return game.isFinished() || timedOut;
    }

    private void clearActiveCell() {
        for (int r = 0; r < maxAttempts; r++) {
            for (int c = 0; c < game.getWordLength(); c++) {
                cells[r][c].setActive(false);
            }
        }
    }

    private void highlightActiveCell() {
        clearActiveCell();
        if (isInputLocked()) {
            return;
        }
        int row = game.getAttempts().size();
        int col = Math.min(currentGuess.length(), game.getWordLength() - 1);
        if (row < maxAttempts) {
            cells[row][col].setActive(true);
        }
    }

    private void installPhysicalKeyboardListener() {
        keyDispatcher = event -> {
            if (event.getID() != KeyEvent.KEY_PRESSED || !isActive() || isInputLocked()) {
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
                stopTimer();
                if (keyDispatcher != null) {
                    KeyboardFocusManager.getCurrentKeyboardFocusManager()
                            .removeKeyEventDispatcher(keyDispatcher);
                    keyDispatcher = null;
                }
            }
        });
    }

    private void onVirtualKeyPressed(String key) {
        if (isInputLocked()) {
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
        if (currentGuess.length() >= game.getWordLength() || game.getAttempts().size() >= maxAttempts) {
            return;
        }
        int row = game.getAttempts().size();
        int col = currentGuess.length();
        currentGuess.append(letter);
        cells[row][col].setText(letter);
        cells[row][col].setTileColor(Color.WHITE, INK_BLACK);
        highlightActiveCell();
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
        highlightActiveCell();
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
                highlightActiveCell();
                message.setText(game.getRemainingAttempts() + " saiakera geratzen zaizkizu");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            message.setText(e.getMessage());
        }
    }

    private void paintAttempt(int row, Attempt attempt) {
        for (int col = 0; col < game.getWordLength(); col++) {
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

    /*Partida amaitzen du eta jokalariari emaitza erakusten dio. Praktika moduan beste partida bat hasi nahi duen galdetzen du.*/
    private void finishGame() {

        stopTimer();
        clearActiveCell();

        // Lasterketa moduan partida amaitutzat markatzen du.
        if (jokuModu != null && jokuModu.getIdModua() == 2 && partidaEgoera != null) {
            partidaEgoera.setAmaituta(true);
        }
        // Emaitza erakusten du.
        if (game.hasWon()) {
            message.setText( "Zorionak! Hitza asmatu duzu " + game.getAttempts().size() + " saiakeratan!");

        } 
        else {

            if (jokuModu != null && jokuModu.getIdModua() == 2) {
                message.setText("PARTIDA GALDU DUZU! 6 saiakerak agortu dituzu. Hitza: " + game.getTargetWord());
            } 
            else {
                message.setText("Hitza zen: " + game.getTargetWord());
            }
        }

        // Emaitza gordetzen du.
        notifyResult(game.hasWon());

        // Praktika moduan beste partida bat hasteko aukera ematen du.
        if (jokuModu != null && jokuModu.getIdModua() == 3) {
           /* newGameButton.setEnabled(true);*/
            int aukera = JOptionPane.showConfirmDialog(this, "Beste partida bat hasi nahi duzu?", "Praktika modua", JOptionPane.YES_NO_OPTION);

            if (aukera == JOptionPane.YES_OPTION) {
                resetGame();
            } 
            else {
                dispose();
                if (onBack != null) {
                    onBack.run();
                }
            }
        }
    }

    /**
     * Partidaren emaitza datu-basean gordetzen du.
     * Erabiltzailearen emaila, saiakera kopurua eta
     * asmatutako hitz kopurua bidaltzen ditu.
     */
    private void notifyResult(boolean won) {

        if (jokuModu == null || emaitzaGordeta) {
            return;
        }

        // Uneko erabiltzailearen emaila lortzen du.
        String emaila = Sistema.getInstance().getUnekoEmaila();

        if (emaila == null || emaila.isBlank()) {
            System.out.println("Errorea: erabiltzailea ez dago identifikatuta.");
            return;
        }

        int saiakerak = game.getAttempts().size();
        int asmatutakoak = won ? 1 : 0;

        // Partidan erabilitako denbora kalkulatzen du.
        int erabilitakoDenbora = 0;
        if (jokuModu.getIdModua() == 2) {
            erabilitakoDenbora = Math.round(jokuModu.getDenbora()) - remainingSeconds;
        }

        String json3 = String.format("{\"irabazi\":%b," + "\"egindakoSaiakeraKopuru\":%d," + "\"asmatutakoHitzKopurua\":%d," + "\"denboraSeg\":%d}", won, saiakerak, asmatutakoak, erabilitakoDenbora);
        Sistema.getInstance().gordeDatuak(json3, emaila, jokuModu.getIdModua(), new Date());
        emaitzaGordeta = true;
    }

    private void resetGame() {
    	// Lasterketa moduan ezin da beste partida bat hasi.
    	if (jokuModu != null && jokuModu.getIdModua() == 2) {
    	    return;
    	}
        game.startNewGame();
     // Praktika moduan denbora mugagabea da.
        if (partidaEgoera != null) {
            partidaEgoera.setGeratzenDenbora(0);
        }
        currentGuess.setLength(0);
        keyStates.clear();

        for (int row = 0; row < maxAttempts; row++) {
            for (int col = 0; col < game.getWordLength(); col++) {
                cells[row][col].setText("");
                cells[row][col].setTileColor(EMPTY_CELL_BG, Color.WHITE);
            }
        }

        for (JButton btn : keyButtons.values()) {
            btn.setBackground(KEY_DEFAULT_BG);
            btn.setForeground(INK_BLACK);
        }

        highlightActiveCell();
        initTimerIfNeeded();
      /*  newGameButton.setEnabled(false); */
        message.setText(initialMessage());
    }

    private String initialMessage() {
        return "Hitzak idatzi (" + game.getWordLength() + " letrak, máx. "
                + maxAttempts + " saiakerak) eta ENTER sakatu.";
    }

    private static class StopwatchPanel extends JPanel {
        StopwatchPanel() {
            setOpaque(false);
            Dimension d = new Dimension(48, 48);
            setPreferredSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(INK_BLACK);

            int cx = getWidth() / 2;
            int cy = getHeight() / 2 + 3;
            int r = 16;

            g2.setStroke(new BasicStroke(2.5f));
            g2.drawLine(cx - 5, cy - r - 6, cx + 5, cy - r - 6);
            g2.drawLine(cx, cy - r - 6, cx, cy - r);
            g2.drawLine(cx + r - 2, cy - r + 2, cx + r + 5, cy - r - 4);

            g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new Ellipse2D.Double(cx - r + 4, cy - r + 4, (r - 4) * 2, (r - 4) * 2));

            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx, cy, cx, cy - r + 7);
            g2.drawLine(cx, cy, cx + 6, cy + 2);

            g2.dispose();
        }
    }

    private static class TileLabel extends JLabel {
        private Color fillColor = EMPTY_CELL_BG;
        private boolean active;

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

        void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));

            if (active) {
                g2.setColor(ACTIVE_BORDER);
                g2.setStroke(new BasicStroke(3f));
                g2.draw(new RoundRectangle2D.Double(1.5, 1.5, getWidth() - 3, getHeight() - 3, 10, 10));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}