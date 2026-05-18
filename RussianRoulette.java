import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.Random;

public class RussianRoulette extends JPanel {

    // --- Costanti ---
    static final int CHAMBERS = 6;
    static final int W = 500;
    static final int H = 600;

    // --- Stato di gioco ---
    int bulletPos;        // camera con la pallottola (0-5)
    int currentChamber;   // camera puntata ora (0-5)
    int shotsFired;       // quanti colpi sparati
    boolean gameOver;
    String message;
    Color messageColor;

    // --- Animazione rotazione ---
    double cylinderAngle = 0;   // angolo corrente in gradi
    double targetAngle = 0;
    Timer spinTimer;
    boolean isSpinning = false;

    // --- Animazione rinculo ---
    int recoilOffset = 0;
    Timer recoilTimer;

    Random rng = new Random();

    // -------------------------------------------------------
    public RussianRoulette() {
        setPreferredSize(new Dimension(W, H));
        setBackground(new Color(245, 243, 238));
        resetGame();
    }

    // -------------------------------------------------------
    void resetGame() {
        bulletPos     = rng.nextInt(CHAMBERS);
        currentChamber = 0;
        shotsFired    = 0;
        gameOver      = false;
        message       = "Premi \"Gira\" poi \"Spara\"";
        messageColor  = new Color(100, 100, 95);
        cylinderAngle  = 0;
        targetAngle    = 0;
        isSpinning     = false;
        recoilOffset   = 0;
        repaint();
    }

    // -------------------------------------------------------
    void spin() {
        if (isSpinning || gameOver) return;

        // Scegli camera a caso
        currentChamber = rng.nextInt(CHAMBERS);

        // Calcola angolo target: giri completi + posizione camera
        double spins = 3 + rng.nextInt(3);
        double extra = (currentChamber / (double) CHAMBERS) * 360.0;
        targetAngle = cylinderAngle + spins * 360 + extra;

        message      = "Il tamburo gira...";
        messageColor = new Color(100, 100, 95);

        isSpinning = true;
        spinTimer = new Timer(16, e -> animateSpin());
        spinTimer.start();
    }

    void animateSpin() {
        double diff = targetAngle - cylinderAngle;
        if (diff < 1) {
            cylinderAngle = targetAngle % 360;
            isSpinning = false;
            spinTimer.stop();
            message      = "Pronto. Spara quando vuoi.";
            messageColor = new Color(100, 100, 95);
        } else {
            // ease-out: rallenta avvicinandosi al target
            cylinderAngle += diff * 0.08 + 0.5;
        }
        repaint();
    }

    // -------------------------------------------------------
    void fire() {
        if (isSpinning || gameOver) return;

        shotsFired++;
        startRecoil();

        boolean hit = (currentChamber == bulletPos);

        Timer delay = new Timer(220, e -> {
            if (hit) {
                message      = "☠  Colpo fatale";
                messageColor = new Color(163, 45, 45);
                gameOver     = true;
            } else {
                if (shotsFired >= CHAMBERS) {
                    message      = "Sei sopravvissuto!";
                    messageColor = new Color(15, 110, 86);
                    gameOver     = true;
                } else {
                    message      = "Scatto a vuoto — continua...";
                    messageColor = new Color(100, 100, 95);
                    // Avanza alla prossima camera
                    currentChamber = (currentChamber + 1) % CHAMBERS;
                }
            }
            repaint();
        });
        delay.setRepeats(false);
        delay.start();

        repaint();
    }

    void startRecoil() {
        recoilOffset = 0;
        int[] step = {0};
        recoilTimer = new Timer(16, null);
        recoilTimer.addActionListener(e -> {
            step[0]++;
            if (step[0] < 5)       recoilOffset = step[0] * 3;
            else if (step[0] < 12) recoilOffset = (12 - step[0]) * 2;
            else {
                recoilOffset = 0;
                recoilTimer.stop();
            }
            repaint();
        });
        recoilTimer.start();
    }

    // -------------------------------------------------------
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawTitle(g2);
        drawCylinder(g2);
        drawInfo(g2);
        drawMessage(g2);
    }

    void drawTitle(Graphics2D g2) {
        g2.setFont(new Font("Serif", Font.PLAIN, 13));
        g2.setColor(new Color(150, 148, 140));
        String title = "R U S S I A N   R O U L E T T E";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, (W - fm.stringWidth(title)) / 2, 40);
    }

    void drawCylinder(Graphics2D g2) {
        int cx = W / 2;
        int cy = 240 + recoilOffset;
        int R  = 110;   // raggio tamburo
        int cr = 22;    // raggio camera

        // Cerchio esterno tamburo
        g2.setColor(new Color(200, 198, 190));
        g2.setStroke(new BasicStroke(1f));
        g2.drawOval(cx - R, cy - R, R * 2, R * 2);

        // Indicatore martello (sopra)
        g2.setColor(new Color(163, 45, 45));
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(cx, cy - R - 12, cx, cy - R + 4);

        // Sei camere
        for (int i = 0; i < CHAMBERS; i++) {
            double angle = Math.toRadians(cylinderAngle + (i / (double) CHAMBERS) * 360 - 90);
            int px = (int) (cx + Math.cos(angle) * (R - cr - 10));
            int py = (int) (cy + Math.sin(angle) * (R - cr - 10));

            boolean isCurrent = (i == currentChamber);
            boolean hasBullet = (i == bulletPos);

            // Sfondo camera
            g2.setColor(isCurrent ? new Color(232, 228, 218) : new Color(215, 213, 204));
            g2.fillOval(px - cr, py - cr, cr * 2, cr * 2);

            // Bordo camera
            if (isCurrent) {
                g2.setColor(new Color(163, 45, 45));
                g2.setStroke(new BasicStroke(1.8f));
            } else {
                g2.setColor(new Color(170, 168, 160));
                g2.setStroke(new BasicStroke(0.8f));
            }
            g2.drawOval(px - cr, py - cr, cr * 2, cr * 2);

            // Pallottola (visibile solo se partita finita)
            if (hasBullet && gameOver) {
                g2.setColor(new Color(95, 94, 90));
                g2.fillOval(px - cr / 2, py - cr / 2, cr, cr);
                g2.setColor(new Color(186, 117, 23));
                g2.fillOval(px - cr / 4, py - cr / 4, cr / 2, cr / 2);
            }
        }

        // Perno centrale
        g2.setColor(new Color(180, 178, 169));
        g2.fillOval(cx - 8, cy - 8, 16, 16);
    }

    void drawInfo(Graphics2D g2) {
        g2.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g2.setColor(new Color(150, 148, 140));

        String colpi = "Colpo: " + shotsFired + " / " + CHAMBERS;
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(colpi, (W - fm.stringWidth(colpi)) / 2, 390);

        // Puntini storici
        int dotR = 5;
        int totalW = CHAMBERS * (dotR * 2 + 8) - 8;
        int startX = (W - totalW) / 2;
        int dotY   = 410;

        for (int i = 0; i < CHAMBERS; i++) {
            int dx = startX + i * (dotR * 2 + 8);
            if (i == currentChamber && !gameOver) {
                g2.setColor(new Color(163, 45, 45));
                g2.fillOval(dx, dotY, dotR * 2, dotR * 2);
            } else {
                g2.setColor(new Color(200, 198, 190));
                g2.fillOval(dx, dotY, dotR * 2, dotR * 2);
                g2.setColor(new Color(170, 168, 160));
                g2.drawOval(dx, dotY, dotR * 2, dotR * 2);
            }
        }
    }

    void drawMessage(Graphics2D g2) {
        g2.setFont(new Font("Serif", Font.PLAIN, 20));
        g2.setColor(messageColor);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(message, (W - fm.stringWidth(message)) / 2, 470);
    }

    // -------------------------------------------------------
    public static void main(String[] args) {
        JFrame frame = new JFrame("Russian Roulette");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        RussianRoulette panel = new RussianRoulette();

        // Pulsanti
        JButton spinBtn  = new JButton("Gira il tamburo");
        JButton fireBtn  = new JButton("Spara");
        JButton resetBtn = new JButton("Reset");

        styleButton(spinBtn,  new Color(80, 78, 74),   Color.WHITE);
        styleButton(fireBtn,  new Color(163, 45, 45),  Color.WHITE);
        styleButton(resetBtn, new Color(200, 198, 190), new Color(80, 78, 74));

        spinBtn.addActionListener(e -> panel.spin());
        fireBtn.addActionListener(e -> panel.fire());
        resetBtn.addActionListener(e -> panel.resetGame());

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(245, 243, 238));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        btnPanel.add(spinBtn);
        btnPanel.add(fireBtn);
        btnPanel.add(resetBtn);

        frame.setLayout(new BorderLayout());
        frame.add(panel,    BorderLayout.CENTER);
        frame.add(btnPanel, BorderLayout.SOUTH);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }

    static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setPreferredSize(new Dimension(160, 36));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
