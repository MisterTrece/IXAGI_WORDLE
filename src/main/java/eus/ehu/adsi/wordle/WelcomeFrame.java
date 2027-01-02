package eus.ehu.adsi.wordle;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

public class WelcomeFrame extends JFrame {

    private static final Color BG_COLOR = Color.WHITE;
    private static final Color GREEN_TILE = new Color(122, 162, 92);
    private static final Color YELLOW_TILE = new Color(224, 214, 92);
    private static final Color INK_BLACK = new Color(15, 15, 15);

    private final Runnable onRegister;
    private final Runnable onLogin;

    public WelcomeFrame(Runnable onRegister, Runnable onLogin) {
        this.onRegister = onRegister != null ? onRegister : () -> showPlaceholder("Erregistratu");
        this.onLogin = onLogin != null ? onLogin : () -> showPlaceholder("Identifikatu");

        setTitle("Wordle - Ongi etorri");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel();
        root.setBackground(BG_COLOR);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(36, 48, 44, 48));

        AvatarPanel avatar = new AvatarPanel();
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        WordleLogoPanel logo = new WordleLogoPanel();
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton registerButton = createActionButton("Erregistratu");
        registerButton.addActionListener(e -> {
            this.dispose();
            this.onRegister.run();
        });

        JButton loginButton = createActionButton("Identifikatu");
        loginButton.addActionListener(e -> {
            this.dispose();
            this.onLogin.run();
        });

        root.add(avatar);
        root.add(Box.createVerticalStrut(26));
        root.add(logo);
        root.add(Box.createVerticalStrut(38));
        root.add(registerButton);
        root.add(Box.createVerticalStrut(22));
        root.add(loginButton);

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(640, 480));
        setLocationRelativeTo(null);
    }

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setPreferredSize(new Dimension(340, 44));
        button.setMaximumSize(new Dimension(340, 44));
        button.setMinimumSize(new Dimension(340, 44));
        button.setBackground(GREEN_TILE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setBorder(new LineBorder(INK_BLACK, 2));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        return button;
    }

    private void showPlaceholder(String action) {
        JOptionPane.showMessageDialog(
                this,
                action + " pantaila oraindik ez dago inplementatuta.",
                "Wordle",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private static class AvatarPanel extends JPanel {

        AvatarPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(140, 140));
            setMaximumSize(new Dimension(140, 140));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 8;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            // Aro exterior
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(x, y, size, size));
            g2.setColor(INK_BLACK);
            g2.setStroke(new BasicStroke(5f));
            g2.draw(new Ellipse2D.Double(x, y, size, size));

            // Recorte interior para que los hombros no se salgan del círculo
            Shape oldClip = g2.getClip();
            g2.setClip(new Ellipse2D.Double(x + 3, y + 3, size - 6, size - 6));

            // Cabeza
            double headR = size * 0.31;
            double headX = x + (size - headR) / 2.0;
            double headY = y + size * 0.17;
            g2.fill(new Ellipse2D.Double(headX, headY, headR, headR));

            // Hombros / torso
            double bodyW = size * 0.78;
            double bodyH = size * 0.56;
            double bodyX = x + (size - bodyW) / 2.0;
            double bodyY = y + size * 0.66;
            g2.fill(new Ellipse2D.Double(bodyX, bodyY, bodyW, bodyH));

            g2.setClip(oldClip);
            g2.dispose();
        }
    }

    private static class WordleLogoPanel extends JPanel {

        private static final String LETTERS = "WORDLE";

        WordleLogoPanel() {
            setOpaque(false);
            int tileW = 76;
            int gap = 14;
            int totalW = LETTERS.length() * tileW + (LETTERS.length() - 1) * gap + 12;
            setPreferredSize(new Dimension(totalW, 92));
            setMaximumSize(new Dimension(totalW, 92));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int tileW = 76;
            int tileH = 82;
            int gap = 14;
            int startX = (getWidth() - (LETTERS.length() * tileW + (LETTERS.length() - 1) * gap)) / 2;
            int startY = (getHeight() - tileH) / 2;

            Font font = new Font(Font.SANS_SERIF, Font.BOLD, 34);
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics();

            for (int i = 0; i < LETTERS.length(); i++) {
                int x = startX + i * (tileW + gap);
                Color bg = (i % 2 == 0) ? GREEN_TILE : YELLOW_TILE;

                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(x, startY, tileW, tileH, 16, 16));

                String ch = String.valueOf(LETTERS.charAt(i));
                // Pequeña variación horizontal como en tu boceto
                int offsetX = (i % 2 == 1) ? -4 : 0;
                int textX = x + (tileW - fm.stringWidth(ch)) / 2 + offsetX;
                int textY = startY + ((tileH - fm.getHeight()) / 2) + fm.getAscent();

                g2.setColor(INK_BLACK);
                g2.drawString(ch, textX, textY);
            }

            g2.dispose();
        }
    }
}
