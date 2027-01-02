package eus.ehu.adsi.wordle;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Date;

public class RegisterFrame extends JFrame {

    private static final Color BG_COLOR = Color.WHITE;
    private static final Color GREEN_TILE = new Color(122, 162, 92);
    private static final Color YELLOW_TILE = new Color(224, 214, 92);
    private static final Color FIELD_BG = new Color(205, 207, 205);
    private static final Color INK_BLACK = new Color(15, 15, 15);

    private final PlaceholderField usernameField;
    private final PlaceholderField emailField;
    private final PlaceholderField passwordField;
    private final PlaceholderField repeatPasswordField;
    private final PlaceholderField questionField;
    private final PlaceholderField answerField;

    public RegisterFrame(Runnable onBack, Runnable onSuccess) {
        setTitle("Wordle - Erabiltzailea sortu");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_COLOR);
        root.setBorder(BorderFactory.createEmptyBorder(18, 28, 28, 28));

        // Cabecera: logo centrado + "<- Atzera" a la derecha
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

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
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

        JPanel avatar = createAvatarPanel(108);
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel formBox = new JPanel();
        formBox.setOpaque(false);
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Erabiltzailea sortu:");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        title.setForeground(INK_BLACK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        int w = 360;
        int h = 36;
        usernameField = createEditableField("Erabiltzaile izena sartu hemen", w, h);
        emailField = createEditableField("Sartu hemen zure email kontua", w, h);
        passwordField = createEditableField("Zure pasahitza idatzi hemen", w, h);
        repeatPasswordField = createEditableField("Berriro idatzi pasahitza", w, h);
        questionField = createEditableField("Berreskurapen galdera idatzi", w, h);
        answerField = createEditableField("Berreskurapen hitza idatzi", w, h);

        for (JTextField f : new JTextField[]{
                usernameField, emailField, passwordField, repeatPasswordField, questionField, answerField
        }) {
            f.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        JButton createBtn = new JButton("Sortu erabiltzailea");
        createBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension btnSize = new Dimension(w, 42);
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
        
        createBtn.addActionListener(e -> {
        	if (!passwordField.getRealText().equals(repeatPasswordField.getRealText())) {
        	    JOptionPane.showMessageDialog(
        	            this,
        	            "Pasahitzak ez dira berdinak.",
        	            "Errorea",
        	            JOptionPane.ERROR_MESSAGE
        	    );
        	    return;
        	}
        	int kasua = Sistema.getInstance().erabiltzaileSortu(
        	        emailField.getRealText(),
        	        usernameField.getRealText(),
        	        "",
        	        new Date(),
        	        false,
        	        passwordField.getRealText(),
        	        questionField.getRealText(),
        	        answerField.getRealText()
            );
            
            if(kasua == 1){
                JOptionPane.showMessageDialog(
                        this,
                        "Datu guztiak bete behar dira.",
                        "Errorea",
                        JOptionPane.ERROR_MESSAGE
                ); 
            }else if(kasua==2){
            	JOptionPane.showMessageDialog(
                        this,
                        "Email hau dagoeneko existitzen da.",
                        "Errorea",
                        JOptionPane.ERROR_MESSAGE
                );
            }else if(kasua==0) {
            	Sistema.getInstance().setUnekoEmaila(emailField.getRealText());
            	dispose();
            	if (onSuccess != null) {
                    onSuccess.run();
                }
            }         
        });

        formBox.add(title);
        formBox.add(Box.createVerticalStrut(8));
        formBox.add(usernameField);
        formBox.add(Box.createVerticalStrut(8));
        formBox.add(emailField);
        formBox.add(Box.createVerticalStrut(8));
        formBox.add(passwordField);
        formBox.add(Box.createVerticalStrut(8));
        formBox.add(repeatPasswordField);
        formBox.add(Box.createVerticalStrut(8));
        formBox.add(questionField);
        formBox.add(Box.createVerticalStrut(8));
        formBox.add(answerField);
        formBox.add(Box.createVerticalStrut(14));
        formBox.add(createBtn);

        center.add(avatar);
        center.add(Box.createVerticalStrut(12));
        center.add(formBox);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(680, 620));
        setLocationRelativeTo(null);
    }

    private PlaceholderField createEditableField(String placeholder, int width, int height) {

        PlaceholderField field = new PlaceholderField(placeholder);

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
    
    private class PlaceholderField extends JTextField {

        private boolean showingPlaceholder = true;

        public PlaceholderField(String placeholder) {
            super(placeholder);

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
                
                public String getRealText() {
                    return showingPlaceholder ? "" : getText();
                }
            });
        }

        public String getRealText() {
            return showingPlaceholder ? "" : getText();
        }
    }
}

