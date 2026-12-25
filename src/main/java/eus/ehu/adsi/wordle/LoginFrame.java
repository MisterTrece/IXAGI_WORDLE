package eus.ehu.adsi.wordle;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {

    private static final Color BG_COLOR = Color.WHITE;
    private static final Color GREEN_TILE = new Color(122, 162, 92);
    private static final Color YELLOW_TILE = new Color(224, 214, 92);
    private static final Color FIELD_BG = new Color(205, 207, 205);
    private static final Color INK_BLACK = new Color(15, 15, 15);
    private static final Color LINK_BLUE = new Color(96, 86, 224);

    private final JTextField usernameField;
    private final JTextField emailField;
    private final JTextField passwordField;

    public LoginFrame(Runnable onBack, Runnable onSuccess, Runnable onForgotPassword) {
        setTitle("Wordle - Identifikazioa");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_COLOR);
        root.setBorder(BorderFactory.createEmptyBorder(20, 28, 36, 28));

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
            if (onBack != null) {
                onBack.run();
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

        // Centro: avatar + formulario
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JPanel avatar = createAvatarPanel(118);
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel formBox = new JPanel();
        formBox.setOpaque(false);
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Identifikazioa");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        title.setForeground(INK_BLACK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        int w = 360;
        int h = 38;
        usernameField = createEditableField("Erabiltzaile izena sartu hemen", w, h);
        emailField = createEditableField("Sartu hemen zure email kontua", w, h);
        passwordField = createEditableField("Zure pasahitza idatzi hemen", w, h);

        for (JTextField f : new JTextField[]{usernameField, emailField, passwordField}) {
            f.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        JButton loginBtn = new JButton("Identifikatu");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension btnSize = new Dimension(w, 44);
        loginBtn.setPreferredSize(btnSize);
        loginBtn.setMaximumSize(btnSize);
        loginBtn.setMinimumSize(btnSize);
        loginBtn.setBackground(GREEN_TILE);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        loginBtn.setBorder(new LineBorder(INK_BLACK, 2));
        loginBtn.setFocusPainted(false);
        loginBtn.setContentAreaFilled(true);
        loginBtn.setOpaque(true);
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginBtn.addActionListener(e -> {
            // Delega en Sistema sin exigir campos obligatorios por ahora
            Sistema.getInstance().identifikatu(emailField.getText(), passwordField.getText());
            dispose();
            if (onSuccess != null) {
                onSuccess.run();
            }
        });

        JPanel recoveryRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        recoveryRow.setOpaque(false);
        recoveryRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        recoveryRow.setMaximumSize(new Dimension(w, 30));

        JLabel infoLbl = new JLabel("Pasahitza gogoratzen ez baduzu");
        infoLbl.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        infoLbl.setForeground(INK_BLACK);

        JButton linkBtn = new JButton("<html><u>sakatu hemen</u></html>");
        linkBtn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        linkBtn.setForeground(LINK_BLUE);
        linkBtn.setBorderPainted(false);
        linkBtn.setContentAreaFilled(false);
        linkBtn.setFocusPainted(false);
        linkBtn.setMargin(new Insets(0, 0, 0, 0));
        linkBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        linkBtn.addActionListener(e -> {
            if (onForgotPassword != null) {
                onForgotPassword.run();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Pasahitza berreskuratzeko pantaila geroago gehituko da.",
                        "Wordle",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        recoveryRow.add(infoLbl);
        recoveryRow.add(linkBtn);

        formBox.add(title);
        formBox.add(Box.createVerticalStrut(10));
        formBox.add(usernameField);
        formBox.add(Box.createVerticalStrut(10));
        formBox.add(emailField);
        formBox.add(Box.createVerticalStrut(10));
        formBox.add(passwordField);
        formBox.add(Box.createVerticalStrut(24));
        formBox.add(loginBtn);
        formBox.add(Box.createVerticalStrut(18));
        formBox.add(recoveryRow);

        center.add(avatar);
        center.add(Box.createVerticalStrut(16));
        center.add(formBox);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(680, 560));
        setLocationRelativeTo(null);
    }

    private JTextField createEditableField(String placeholder, int width, int height) {
        JTextField field = new JTextField(placeholder) {
            private boolean showingPlaceholder = true;

            {
                setBackground(FIELD_BG);
                setForeground(INK_BLACK);
                setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
                setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(INK_BLACK, 2),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));
                Dimension d = new Dimension(width, height);
                setPreferredSize(d);
                setMaximumSize(d);
                setMinimumSize(d);

                addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        if (showingPlaceholder) {
                            setText("");
                            showingPlaceholder = false;
                        }
                    }

                    @Override
                    public void focusLost(FocusEvent e) {
                        if (getText().isEmpty()) {
                            setText(placeholder);
                            showingPlaceholder = true;
                        }
                    }
                });
            }
        };
        return field;
    }

    private JPanel createAvatarPanel(int size) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int pad = 4;
                int d = Math.min(getWidth(), getHeight()) - pad * 2;
                int x = (getWidth() - d) / 2;
                int y = (getHeight() - d) / 2;

                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(x, y, d, d));
                g2.setColor(INK_BLACK);
                g2.setStroke(new BasicStroke(Math.max(2.5f, d * 0.04f)));
                g2.draw(new Ellipse2D.Double(x, y, d, d));

                Shape oldClip = g2.getClip();
                g2.setClip(new Ellipse2D.Double(x + 2, y + 2, d - 4, d - 4));

                double headR = d * 0.31;
                g2.fill(new Ellipse2D.Double(x + (d - headR) / 2.0, y + d * 0.17, headR, headR));

                double bodyW = d * 0.78;
                double bodyH = d * 0.56;
                g2.fill(new Ellipse2D.Double(x + (d - bodyW) / 2.0, y + d * 0.66, bodyW, bodyH));

                g2.setClip(oldClip);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        Dimension d = new Dimension(size, size);
        panel.setPreferredSize(d);
        panel.setMaximumSize(d);
        return panel;
    }

    private JPanel createWordleLogo() {
        String letters = "WORDLE";
        int tileW = 56;
        int tileH = 60;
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
