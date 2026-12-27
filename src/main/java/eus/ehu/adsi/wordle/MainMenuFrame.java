package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

public class MainMenuFrame extends JFrame {

    private static final Color BG_COLOR = Color.WHITE;
    private static final Color GREEN_TILE = new Color(122, 162, 92);
    private static final Color YELLOW_TILE = new Color(224, 214, 92);
    private static final Color CARD_BG = new Color(206, 211, 216);
    private static final Color INK_BLACK = new Color(15, 15, 15);

    public MainMenuFrame(
            Runnable onDailyWord,
            Runnable onMode2,
            Runnable onMode3,
            Runnable onViewChallenges,
            Runnable onCreateChallenge,
            Runnable onStats,
            Runnable onProfile
    ) {
        setTitle("Wordle - Jolasteko moduak");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBackground(BG_COLOR);
        root.setBorder(BorderFactory.createEmptyBorder(20, 28, 28, 28));

        // Cabecera superior: estadísticas | logo + títulos | perfil
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel statsBox = createSideAction(
                "Estatistika\nglobalak ikusi",
                createStatsIconPanel(76),
                onStats
        );
        JPanel profileBox = createSideAction(
                "Perfila",
                createAvatarPanel(84),
                onProfile
        );

        JPanel centerHeader = new JPanel();
        centerHeader.setOpaque(false);
        centerHeader.setLayout(new BoxLayout(centerHeader, BoxLayout.Y_AXIS));

        JPanel logo = createWordleLogo();
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("JOLASTEKO MODUAK", SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        title.setForeground(INK_BLACK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Hautatu jokatzeko modu bat", SwingConstants.CENTER);
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        subtitle.setForeground(INK_BLACK);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerHeader.add(logo);
        centerHeader.add(Box.createVerticalStrut(10));
        centerHeader.add(title);
        centerHeader.add(Box.createVerticalStrut(4));
        centerHeader.add(subtitle);

        top.add(statsBox, BorderLayout.WEST);
        top.add(centerHeader, BorderLayout.CENTER);
        top.add(profileBox, BorderLayout.EAST);

        // Tarjetas de modos: fila 1 (3 botones) y fila 2 (2 botones centrados)
        JPanel modesContainer = new JPanel();
        modesContainer.setOpaque(false);
        modesContainer.setLayout(new BoxLayout(modesContainer, BoxLayout.Y_AXIS));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 28, 0));
        row1.setOpaque(false);
        row1.add(createModeButton("EGUNEKO HITZA", 1, onDailyWord));
        row1.add(createModeButton("LASTERKETA", 2, onMode2));
        row1.add(createModeButton("PRAKTIKA", 3, onMode3));

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 28, 0));
        row2.setOpaque(false);
        row2.add(createModeButton("ERRONKAK\nIKUSI", 4, onViewChallenges));
        row2.add(createModeButton("ERRONKA\nSORTU", 5, onCreateChallenge));

        modesContainer.add(Box.createVerticalStrut(16));
        modesContainer.add(row1);
        modesContainer.add(Box.createVerticalStrut(26));
        modesContainer.add(row2);

        JLabel footer = new JLabel(
                "Kontuan izan behin bakarrik joka daitekeela jolas modu bakoitzean!",
                SwingConstants.CENTER
        );
        footer.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        footer.setForeground(INK_BLACK);

        root.add(top, BorderLayout.NORTH);
        root.add(modesContainer, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
    }

    private JPanel createSideAction(String labelText, JPanel icon, Runnable action) {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setPreferredSize(new Dimension(130, 130));
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lbl = new JLabel(
                "<html><div style='text-align:center;'>" + labelText.replace("\n", "<br>") + "</div></html>"
        );
        lbl.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        lbl.setForeground(INK_BLACK);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(icon);
        box.add(Box.createVerticalStrut(4));
        box.add(lbl);

        box.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (action != null) {
                    action.run();
                } else {
                    JOptionPane.showMessageDialog(
                            MainMenuFrame.this,
                            "Atal hau geroago konektatuko da.",
                            "Wordle",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }
        });
        return box;
    }

    private JButton createModeButton(String text, int idModua, Runnable action) {
        JButton btn = new JButton(
                "<html><div style='text-align:center;'>" + text.replace("\n", "<br>") + "</div></html>"
        );
        Dimension size = new Dimension(145, 130);
        btn.setPreferredSize(size);
        btn.setMinimumSize(size);
        btn.setMaximumSize(size);
        btn.setBackground(CARD_BG);
        btn.setForeground(INK_BLACK);
        btn.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            if (idModua >= 1 && idModua <= 3) {
                Sistema.getInstance().aukeratuModua(idModua);
            }
            dispose();
            if (action != null) {
                action.run();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Modu hau geroago konektatuko da.",
                        "Wordle",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });
        return btn;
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

    private JPanel createStatsIconPanel(int size) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INK_BLACK);

                int baseY = getHeight() - 14;
                int barW = Math.max(6, size / 7);
                int gap = Math.max(4, size / 14);
                int startX = 12;

                int[] heights = { (int) (size * 0.28), (int) (size * 0.50), (int) (size * 0.36) };
                for (int i = 0; i < heights.length; i++) {
                    int bx = startX + i * (barW + gap);
                    g2.fillRect(bx, baseY - heights[i], barW, heights[i]);
                }

                Stroke dashed = new BasicStroke(
                        3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        0f, new float[]{4f, 6f}, 0f
                );
                g2.setStroke(dashed);
                int x1 = startX + 2;
                int y1 = baseY - heights[0] - 12;
                int x2 = getWidth() - 18;
                int y2 = 16;
                g2.drawLine(x1, y1, x2, y2);

                g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x2 - 12, y2, x2 + 2, y2);
                g2.drawLine(x2 + 2, y2, x2 + 2, y2 + 14);

                g2.dispose();
            }
        };
        panel.setOpaque(false);
        Dimension d = new Dimension(size, size);
        panel.setPreferredSize(d);
        panel.setMaximumSize(d);
        return panel;
    }
}
