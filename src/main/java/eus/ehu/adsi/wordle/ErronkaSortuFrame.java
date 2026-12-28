package eus.ehu.adsi.wordle;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class ErronkaSortuFrame extends JFrame {

    private static final Color BG_COLOR = Color.WHITE;
    private static final Color GREEN_TILE = new Color(122, 162, 92);
    private static final Color YELLOW_TILE = new Color(224, 214, 92);
    private static final Color FIELD_BG = new Color(205, 207, 205);
    private static final Color INK_BLACK = new Color(15, 15, 15);

    private static final String PH_HITZA = "Asmatu behar den hitza idatzi";
    private static final String PH_SAIAKERAK = "Sartu hemen saiakera kopuru maximoa";
    private static final String PH_EPEMUGA = "Epemuga (uuuu-hh-ee oo:mm, adib. 2026-12-31 23:59)";
    private static final String PH_HARTZAILEAK = "Hartzaileen emaila(k) edo izena(k), komaz bereizita";

    private final JTextField hitzaField;
    private final JTextField saiakeraField;
    private final JTextField epemugaField;
    private final JTextField hartzaileakField;
    private final Runnable onBack;

    public ErronkaSortuFrame(Runnable onBack) {
        this.onBack = onBack;

        setTitle("Wordle - Erronka sortu");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_COLOR);
        root.setBorder(BorderFactory.createEmptyBorder(20, 28, 32, 28));

        // Cabecera: logo centrado + "← Atzera" a la derecha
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

        // Centro: formulario
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JPanel formBox = new JPanel();
        formBox.setOpaque(false);
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Erronka sortu");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        title.setForeground(INK_BLACK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        int w = 420;
        int h = 40;
        hitzaField = createEditableField(PH_HITZA, w, h);
        saiakeraField = createEditableField(PH_SAIAKERAK, w, h);
        epemugaField = createEditableField(PH_EPEMUGA, w, h);
        hartzaileakField = createEditableField(PH_HARTZAILEAK, w, h);

        for (JTextField f : new JTextField[]{hitzaField, saiakeraField, epemugaField, hartzaileakField}) {
            f.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        JButton createBtn = new JButton("Sortu erronka");
        createBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension btnSize = new Dimension(w, 46);
        createBtn.setPreferredSize(btnSize);
        createBtn.setMaximumSize(btnSize);
        createBtn.setMinimumSize(btnSize);
        createBtn.setBackground(GREEN_TILE);
        createBtn.setForeground(Color.WHITE);
        createBtn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        createBtn.setBorder(new LineBorder(INK_BLACK, 2));
        createBtn.setFocusPainted(false);
        createBtn.setContentAreaFilled(true);
        createBtn.setOpaque(true);
        createBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createBtn.addActionListener(e -> onSubmit());

        formBox.add(title);
        formBox.add(Box.createVerticalStrut(16));
        formBox.add(hitzaField);
        formBox.add(Box.createVerticalStrut(12));
        formBox.add(saiakeraField);
        formBox.add(Box.createVerticalStrut(12));
        formBox.add(epemugaField);
        formBox.add(Box.createVerticalStrut(12));
        formBox.add(hartzaileakField);
        formBox.add(Box.createVerticalStrut(24));
        formBox.add(createBtn);

        center.add(Box.createVerticalStrut(20));
        center.add(formBox);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(680, 520));
        setLocationRelativeTo(null);
    }

    private void onSubmit() {
        String emailSortzaile = Sistema.getInstance().getUnekoEmaila();
        if (emailSortzaile == null || emailSortzaile.isBlank()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Erronka sortzeko saioa hasita izan behar duzu.",
                    "Errorea",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String hitza = readField(hitzaField, PH_HITZA);
        String saiakeraText = readField(saiakeraField, PH_SAIAKERAK);
        String epemugaText = readField(epemugaField, PH_EPEMUGA);
        String hartzaileakText = readField(hartzaileakField, PH_HARTZAILEAK);

        Integer saiakeraKop = null;
        if (!saiakeraText.isEmpty()) {
            try {
                saiakeraKop = Integer.parseInt(saiakeraText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Saiakera kopuruak zenbaki oso positiboa izan behar du.",
                        "Datu okerra",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

        Date epemuga = null;
        if (!epemugaText.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            sdf.setLenient(false);
            try {
                epemuga = sdf.parse(epemugaText);
            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Epemugaren formatua okerra da. Erabili: uuuu-hh-ee oo:mm (adib. 2026-12-31 23:59).",
                        "Data okerra",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

        List<String> hartzaileak = hartzaileakText.isEmpty()
                ? List.of()
                : Arrays.stream(hartzaileakText.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        try {
            Sistema.getInstance().erronkaSortu(emailSortzaile, hartzaileak, hitza, saiakeraKop, epemuga);
            JOptionPane.showMessageDialog(
                    this,
                    "Erronka behar bezala sortu eta bidali da!",
                    "Wordle",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
            if (onBack != null) {
                onBack.run();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            // El diálogo permite seguir editando los campos sin borrarlos (pruebas 4.1a - 4.1n)
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Errorea", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String readField(JTextField field, String placeholder) {
        String text = field.getText() == null ? "" : field.getText().trim();
        return text.equals(placeholder) ? "" : text;
    }

    private JTextField createEditableField(String placeholder, int width, int height) {
        JTextField field = new JTextField(placeholder);
        field.setBackground(FIELD_BG);
        field.setForeground(INK_BLACK);
        field.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(INK_BLACK, 2),
                BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));
        Dimension d = new Dimension(width, height);
        field.setPreferredSize(d);
        field.setMaximumSize(d);
        field.setMinimumSize(d);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (placeholder.equals(field.getText())) {
                    field.setText("");
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    field.setText(placeholder);
                }
            }
        });
        return field;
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
