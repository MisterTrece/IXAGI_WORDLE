package eus.ehu.adsi.wordle;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

public class ErronkakIkusiFrame extends JFrame {

    private static final Color BG_COLOR = Color.WHITE;
    private static final Color GREEN_TILE = new Color(122, 162, 92);
    private static final Color YELLOW_TILE = new Color(224, 214, 92);
    private static final Color CARD_BG = new Color(206, 211, 216);
    private static final Color RED_BTN = new Color(198, 72, 72);
    private static final Color INK_BLACK = new Color(15, 15, 15);

    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    private final Runnable onBack;
    private final Consumer<ErronkaInfo> onAcceptChallenge;
    private final JPanel listPanel;
    private final JButton pendingTabBtn;
    private final JButton resultsTabBtn;
    private boolean showingResults = false;

    public ErronkakIkusiFrame(Runnable onBack, Consumer<ErronkaInfo> onAcceptChallenge) {
        this.onBack = onBack;
        this.onAcceptChallenge = onAcceptChallenge;

        setTitle("Wordle - Erronkak");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBackground(BG_COLOR);
        root.setBorder(BorderFactory.createEmptyBorder(20, 28, 24, 28));

        // Cabecera: logo centrado + "← Atzera"
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JPanel logo = createWordleLogo();
        JButton backBtn = new JButton("← Atzera");
        backBtn.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        backBtn.setForeground(INK_BLACK);
        backBtn.setBackground(BG_COLOR);
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            dispose();
            if (this.onBack != null) {
                this.onBack.run();
            }
        });

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 14));
        rightPanel.setOpaque(false);
        rightPanel.add(backBtn);

        JPanel leftSpacer = new JPanel();
        leftSpacer.setOpaque(false);
        leftSpacer.setPreferredSize(rightPanel.getPreferredSize());

        topPanel.add(leftSpacer, BorderLayout.WEST);
        topPanel.add(logo, BorderLayout.CENTER);
        topPanel.add(rightPanel, BorderLayout.EAST);

        // Barra de título + selector Zain daudenak / Emaitzak
        JPanel subHeader = new JPanel(new BorderLayout(8, 8));
        subHeader.setOpaque(false);

        JLabel titleLbl = new JLabel("VS  Erronkak", SwingConstants.CENTER);
        titleLbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        titleLbl.setForeground(INK_BLACK);

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        tabs.setOpaque(false);
        pendingTabBtn = createTabButton("Zain daudenak");
        resultsTabBtn = createTabButton("Emaitzak");

        pendingTabBtn.addActionListener(e -> {
            showingResults = false;
            refreshView();
        });
        resultsTabBtn.addActionListener(e -> {
            showingResults = true;
            refreshView();
        });

        tabs.add(pendingTabBtn);
        tabs.add(resultsTabBtn);

        subHeader.add(titleLbl, BorderLayout.NORTH);
        subHeader.add(tabs, BorderLayout.SOUTH);

        JPanel northContainer = new JPanel();
        northContainer.setOpaque(false);
        northContainer.setLayout(new BoxLayout(northContainer, BoxLayout.Y_AXIS));
        northContainer.add(topPanel);
        northContainer.add(Box.createVerticalStrut(8));
        northContainer.add(subHeader);

        // Contenedor scrollable para las tarjetas
        listPanel = new JPanel();
        listPanel.setBackground(BG_COLOR);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_COLOR);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        root.add(northContainer, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);

        setContentPane(root);
        refreshView();

        pack();
        setMinimumSize(new Dimension(720, 560));
        setSize(new Dimension(720, 560));
        setLocationRelativeTo(null);
    }

    private void refreshView() {
        updateTabStyles();
        listPanel.removeAll();

        String email = Sistema.getInstance().getUnekoEmaila();
        if (email == null || email.isBlank()) {
            addEmptyMessage("Saioa hasita izan behar duzu erronkak ikusteko.");
            redrawList();
            return;
        }

        if (!showingResults) {
            ErronkaInfo[] zain = Sistema.getInstance().zainDaudenErronkakKontsultatu(email, new Date());
            if (zain == null || zain.length == 0) {
                // Prueba 4.2a
                addEmptyMessage("Ez duzu erronkarik zain momentu honetan.");
            } else {
                for (ErronkaInfo erronka : zain) {
                    listPanel.add(createPendingCard(erronka));
                    listPanel.add(Box.createVerticalStrut(12));
                }
            }
        } else {
            List<ErronkaInfo> guztiak = Sistema.getInstance().lortuErabiltzailearenErronkak(email);
            if (guztiak == null || guztiak.isEmpty()) {
                addEmptyMessage("Oraindik ez dago erronken emaitzarik.");
            } else {
                for (ErronkaInfo erronka : guztiak) {
                    listPanel.add(createResultCard(email, erronka));
                    listPanel.add(Box.createVerticalStrut(10));
                }
            }
        }

        redrawList();
    }

    private JPanel createPendingCard(ErronkaInfo erronka) {
        JPanel card = new JPanel(new BorderLayout(12, 6));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(INK_BLACK, 2),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        card.setMaximumSize(new Dimension(620, 88));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel senderLbl = new JLabel("Sortzailea: " + erronka.getEmailSortzaile());
        senderLbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        senderLbl.setForeground(INK_BLACK);

        String details = String.format(
                "Letra kop: %d  |  Saiakerak: %d  |  Epemuga: %s",
                erronka.getHitza().length(),
                erronka.getSaiakeraKopurua(),
                DATE_FMT.format(erronka.getData())
        );
        JLabel detailsLbl = new JLabel(details);
        detailsLbl.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        detailsLbl.setForeground(INK_BLACK);

        info.add(senderLbl);
        info.add(Box.createVerticalStrut(4));
        info.add(detailsLbl);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        actions.setOpaque(false);

        JButton acceptBtn = new JButton("Onartu");
        acceptBtn.setBackground(GREEN_TILE);
        acceptBtn.setForeground(Color.WHITE);
        acceptBtn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        acceptBtn.setBorder(new LineBorder(INK_BLACK, 2));
        acceptBtn.setPreferredSize(new Dimension(92, 38));
        acceptBtn.setFocusPainted(false);
        acceptBtn.setOpaque(true);
        acceptBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        acceptBtn.addActionListener(e -> onAccept(erronka.getId()));

        JButton rejectBtn = new JButton("X");
        rejectBtn.setBackground(RED_BTN);
        rejectBtn.setForeground(Color.WHITE);
        rejectBtn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        rejectBtn.setBorder(new LineBorder(INK_BLACK, 2));
        rejectBtn.setPreferredSize(new Dimension(42, 38));
        rejectBtn.setFocusPainted(false);
        rejectBtn.setOpaque(true);
        rejectBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rejectBtn.addActionListener(e -> {
            // Pruebas 4.3c y 4.3d (prototipos 2.1.17 -> 2.1.18)
            Sistema.getInstance().erronkaErrefusatu(erronka.getId());
            refreshView();
        });

        actions.add(acceptBtn);
        actions.add(rejectBtn);

        card.add(info, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JPanel createResultCard(String email, ErronkaInfo erronka) {
        JPanel card = new JPanel(new BorderLayout(8, 4));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(INK_BLACK, 2),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        card.setMaximumSize(new Dimension(620, 78));

        String rola = email.equalsIgnoreCase(erronka.getEmailSortzaile()) ? "Bidalitakoa" : "Jasotakoa";
        JLabel headerLbl = new JLabel(
                String.format("#%d (%s)  —  %s → %s",
                        erronka.getId(), rola, erronka.getEmailSortzaile(), erronka.getEmailHartzaile())
        );
        headerLbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        headerLbl.setForeground(INK_BLACK);

        String resultText = Sistema.getInstance().erronkaEmaitzaLortu(email, erronka.getId());
        JLabel resLbl = new JLabel(resultText);
        resLbl.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        resLbl.setForeground(INK_BLACK);

        card.add(headerLbl, BorderLayout.NORTH);
        card.add(resLbl, BorderLayout.CENTER);
        return card;
    }

    private void onAccept(int idErronka) {
        try {
            ErronkaInfo onartua = Sistema.getInstance().erronkaOnartu(idErronka);
            dispose();
            if (onAcceptChallenge != null) {
                onAcceptChallenge.accept(onartua);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            // Pruebas 4.3b (caducado) y 4.3e (ya jugado)
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erronka", JOptionPane.WARNING_MESSAGE);
            refreshView();
        }
    }

    private void addEmptyMessage(String text) {
        JLabel empty = new JLabel(text, SwingConstants.CENTER);
        empty.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        empty.setForeground(INK_BLACK);
        empty.setAlignmentX(Component.CENTER_ALIGNMENT);
        listPanel.add(Box.createVerticalStrut(40));
        listPanel.add(empty);
    }

    private void redrawList() {
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JButton createTabButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(160, 36));
        btn.setBorder(new LineBorder(INK_BLACK, 2));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void updateTabStyles() {
        pendingTabBtn.setBackground(!showingResults ? GREEN_TILE : CARD_BG);
        pendingTabBtn.setForeground(!showingResults ? Color.WHITE : INK_BLACK);
        resultsTabBtn.setBackground(showingResults ? GREEN_TILE : CARD_BG);
        resultsTabBtn.setForeground(showingResults ? Color.WHITE : INK_BLACK);
    }

    private JPanel createWordleLogo() {
        String letters = "WORDLE";
        int tileW = 54;
        int tileH = 58;
        int gap = 10;

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int totalW = letters.length() * tileW + (letters.length() - 1) * gap;
                int startX = (getWidth() - totalW) / 2;
                int startY = (getHeight() - tileH) / 2;

                Font font = new Font(Font.SANS_SERIF, Font.BOLD, 24);
                g2.setFont(font);
                FontMetrics fm = g2.getFontMetrics();

                for (int i = 0; i < letters.length(); i++) {
                    int x = startX + i * (tileW + gap);
                    Color bg = (i % 2 == 0) ? GREEN_TILE : YELLOW_TILE;

                    g2.setColor(bg);
                    g2.fill(new RoundRectangle2D.Double(x, startY, tileW, tileH, 10, 10));

                    String ch = String.valueOf(letters.charAt(i));
                    int offsetX = (i % 2 == 1) ? -3 : 0;
                    int textX = x + (tileW - fm.stringWidth(ch)) / 2 + offsetX;
                    int textY = startY + ((tileH - fm.getHeight()) / 2) + fm.getAscent();

                    g2.setColor(INK_BLACK);
                    g2.drawString(ch, textX, textY);
                }
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        Dimension d = new Dimension(letters.length() * tileW + (letters.length() - 1) * gap + 12, tileH + 10);
        panel.setPreferredSize(d);
        panel.setMaximumSize(d);
        return panel;
    }
}
