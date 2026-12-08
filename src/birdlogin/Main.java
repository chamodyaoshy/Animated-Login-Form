package birdlogin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Main extends JPanel implements ActionListener {

    // Animation Stages
    private static final int STAGE_FLYING = 0;
    private static final int STAGE_HANDOVER = 1;
    private static final int STAGE_UNFOLDING = 2;
    private static final int STAGE_LOGIN_READY = 3;

    private int stage = STAGE_FLYING;
    private Timer timer;

    // Bird coordinates & wing animation
    private double birdX = 820;
    private double birdY = 110;
    private double wingAngle = 0;

    // Person's arm & book state
    private double armExtend = 0; // 0 = reading book, 1 = reaching for paper

    // Paper unfolding dimensions
    private double paperWidth = 28;
    private double paperHeight = 18;
    private double paperX = 0;
    private double paperY = 0;

    // Swing Login Components
    private JTextField userField;
    private JPasswordField passField;
    private JButton loginButton;
    private JLabel titleLabel, userLabel, passLabel;

    public Main() {
        setPreferredSize(new Dimension(850, 550));
        setLayout(null); // Absolute positioning to place inputs right on the unfolded paper

        initLoginComponents();

        // 60 FPS Animation Loop (~16ms)
        timer = new Timer(16, this);
        timer.start();
    }

    private void initLoginComponents() {
        titleLabel = new JLabel("MEMBER LOGIN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(new Color(45, 55, 72));
        titleLabel.setBounds(295, 165, 260, 30);

        userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        userLabel.setForeground(new Color(74, 85, 104));
        userLabel.setBounds(305, 205, 240, 20);

        userField = new JTextField();
        userField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        userField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(160, 174, 192), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        userField.setBounds(305, 228, 240, 32);

        passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        passLabel.setForeground(new Color(74, 85, 104));
        passLabel.setBounds(305, 268, 240, 20);

        passField = new JPasswordField();
        passField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        passField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(160, 174, 192), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        passField.setBounds(305, 291, 240, 32);

        loginButton = new JButton("LOGIN");
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        loginButton.setBackground(new Color(49, 130, 206));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setBounds(305, 342, 240, 36);

        loginButton.addActionListener(e -> {
            String user = userField.getText();
            String pass = new String(passField.getPassword());
            if (!user.isEmpty() && !pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Welcome, " + user + "! Login Successful.");
            } else {
                JOptionPane.showMessageDialog(this, "Please enter both Username and Password.", "Warning", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Hide components until the paper unfolds completely
        setLoginVisible(false);

        add(titleLabel);
        add(userLabel);
        add(userField);
        add(passLabel);
        add(passField);
        add(loginButton);
    }

    private void setLoginVisible(boolean visible) {
        titleLabel.setVisible(visible);
        userLabel.setVisible(visible);
        userField.setVisible(visible);
        passLabel.setVisible(visible);
        passField.setVisible(visible);
        loginButton.setVisible(visible);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        wingAngle += 0.25;

        if (stage == STAGE_FLYING) {
            // Target position right in front of the seated person
            double targetX = 335;
            double targetY = 305;

            birdX += (targetX - birdX) * 0.035;
            birdY += (targetY - birdY) * 0.035;

            // Paper stays in the bird's beak
            paperX = birdX - 28;
            paperY = birdY + 2;

            if (Math.hypot(targetX - birdX, targetY - birdY) < 4) {
                stage = STAGE_HANDOVER;
            }
        } else if (stage == STAGE_HANDOVER) {
            // Person reaches hand out to take the paper
            armExtend += 0.04;
            if (armExtend >= 1.0) {
                armExtend = 1.0;
                stage = STAGE_UNFOLDING;
            }
        } else if (stage == STAGE_UNFOLDING) {
            // Bird gently flies away upward-left
            birdX -= 3.5;
            birdY -= 2.2;

            // Paper moves to center and expands like opening a letter
            double targetPaperX = 275;
            double targetPaperY = 145;
            double targetW = 300;
            double targetH = 260;

            paperX += (targetPaperX - paperX) * 0.08;
            paperY += (targetPaperY - paperY) * 0.08;
            paperWidth += (targetW - paperWidth) * 0.08;
            paperHeight += (targetH - paperHeight) * 0.08;

            if (Math.abs(targetW - paperWidth) < 2) {
                paperX = targetPaperX;
                paperY = targetPaperY;
                paperWidth = targetW;
                paperHeight = targetH;
                stage = STAGE_LOGIN_READY;
                setLoginVisible(true);
                userField.requestFocusInWindow();
            }
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Outdoor Background (Sky, Sun, Clouds, Grass, Tree)
        drawEnvironment(g2);

        // 2. Bench / Outdoor Chair
        drawBench(g2);

        // 3. Seated Person reading a book
        drawPerson(g2);

        // 4. Bird (if still on screen)
        if (birdX > -60) {
            drawBird(g2, (int) birdX, (int) birdY);
        }

        // 5. Paper / Letter (folded -> unfolding -> login card)
        drawPaper(g2);
    }

    private void drawEnvironment(Graphics2D g2) {
        // Sky gradient
        GradientPaint sky = new GradientPaint(0, 0, new Color(135, 206, 250), 0, 400, new Color(224, 247, 250));
        g2.setPaint(sky);
        g2.fillRect(0, 0, getWidth(), 400);

        // Sun
        g2.setColor(new Color(255, 223, 93));
        g2.fillOval(80, 50, 70, 70);

        // Clouds
        g2.setColor(new Color(255, 255, 255, 210));
        g2.fillOval(220, 70, 90, 40);
        g2.fillOval(250, 55, 80, 50);
        g2.fillOval(520, 85, 110, 45);
        g2.fillOval(560, 70, 85, 50);

        // Distant Hills
        g2.setColor(new Color(129, 199, 132));
        g2.fillArc(-100, 310, 500, 180, 0, 180);
        g2.fillArc(350, 320, 600, 170, 0, 180);

        // Grass Lawn
        g2.setColor(new Color(76, 175, 80));
        g2.fillRect(0, 395, getWidth(), 155);

        // Tree on the left
        g2.setColor(new Color(109, 76, 65));
        g2.fillRect(75, 230, 26, 170);
        g2.setColor(new Color(56, 142, 60));
        g2.fillOval(30, 150, 115, 100);
        g2.fillOval(55, 120, 95, 90);
    }

    private void drawBench(Graphics2D g2) {
        // Bench legs (iron)
        g2.setColor(new Color(55, 71, 79));
        g2.fillRect(185, 365, 8, 55);
        g2.fillRect(285, 365, 8, 55);
        g2.fillRect(180, 295, 8, 75);

        // Wooden slats (backrest & seat)
        g2.setColor(new Color(141, 110, 99));
        g2.fillRoundRect(175, 300, 16, 60, 5, 5);
        g2.fillRoundRect(180, 360, 125, 12, 5, 5);
    }

    private void drawPerson(Graphics2D g2) {
        // Legs (Trousers)
        g2.setColor(new Color(44, 62, 80));
        g2.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(225, 355, 275, 355); // Thigh
        g2.drawLine(275, 355, 280, 415); // Lower leg

        // Shoes
        g2.setColor(new Color(33, 33, 33));
        g2.fillRoundRect(272, 410, 24, 10, 5, 5);

        // Torso (Shirt)
        g2.setColor(new Color(230, 126, 34));
        g2.fillRoundRect(202, 280, 36, 80, 15, 15);

        // Head
        g2.setColor(new Color(255, 213, 180));
        g2.fillOval(205, 238, 32, 34);

        // Hair
        g2.setColor(new Color(45, 35, 30));
        g2.fillArc(204, 236, 34, 24, 0, 180);

        // Eye looking towards book / bird
        g2.fillOval(227, 250, 4, 4);

        // Book held in lap / left hand
        g2.setColor(new Color(255, 255, 255));
        Polygon bookLeft = new Polygon(new int[]{255, 275, 275, 255}, new int[]{318, 324, 342, 336}, 4);
        Polygon bookRight = new Polygon(new int[]{275, 295, 295, 275}, new int[]{324, 316, 334, 342}, 4);
        g2.fill(bookLeft);
        g2.fill(bookRight);
        g2.setColor(new Color(41, 128, 185)); // Book cover outline
        g2.setStroke(new BasicStroke(2));
        g2.draw(bookLeft);
        g2.draw(bookRight);

        // Arm (animates from holding book to reaching out for the paper)
        g2.setColor(new Color(211, 84, 0));
        g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int shoulderX = 222;
        int shoulderY = 295;
        int handX = (int) (262 + armExtend * 42);
        int handY = (int) (325 - armExtend * 18);
        g2.drawLine(shoulderX, shoulderY, handX, handY);

        // Hand
        g2.setColor(new Color(255, 213, 180));
        g2.fillOval(handX - 5, handY - 5, 11, 11);
    }

    private void drawBird(Graphics2D g2, int x, int y) {
        // Bird Body (Bluebird style)
        g2.setColor(new Color(30, 136, 229));
        g2.fillOval(x, y, 36, 22);

        // Bird Head
        g2.fillOval(x - 10, y - 6, 20, 18);

        // Tail
        Polygon tail = new Polygon(new int[]{x + 34, x + 48, x + 46, x + 32}, new int[]{y + 8, y + 2, y + 14, y + 15}, 4);
        g2.fill(tail);

        // Eye
        g2.setColor(Color.WHITE);
        g2.fillOval(x - 6, y - 2, 5, 5);
        g2.setColor(Color.BLACK);
        g2.fillOval(x - 5, y - 1, 3, 3);

        // Beak
        g2.setColor(new Color(255, 160, 0));
        Polygon beak = new Polygon(new int[]{x - 10, x - 20, x - 10}, new int[]{y + 1, y + 4, y + 7}, 3);
        g2.fill(beak);

        // Flapping Wing
        g2.setColor(new Color(21, 101, 192));
        int wingTipY = y - 16 + (int) (Math.sin(wingAngle) * 18);
        Polygon wing = new Polygon(new int[]{x + 10, x + 22, x + 28}, new int[]{y + 8, wingTipY, y + 10}, 3);
        g2.fill(wing);
    }

    private void drawPaper(Graphics2D g2) {
        int px = (int) paperX;
        int py = (int) paperY;
        int pw = (int) paperWidth;
        int ph = (int) paperHeight;

        // Shadow under the paper
        g2.setColor(new Color(0, 0, 0, 45));
        g2.fillRoundRect(px + 4, py + 4, pw, ph, 12, 12);

        // Paper Sheet
        g2.setColor(new Color(252, 252, 250));
        g2.fillRoundRect(px, py, pw, ph, 12, 12);

        // Paper Border
        g2.setColor(new Color(203, 213, 224));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(px, py, pw, ph, 12, 12);

        // Envelope flap line while still folded
        if (stage == STAGE_FLYING || stage == STAGE_HANDOVER) {
            g2.setColor(new Color(160, 174, 192));
            g2.setStroke(new BasicStroke(1));
            g2.drawLine(px, py, px + pw / 2, py + ph / 2);
            g2.drawLine(px + pw, py, px + pw / 2, py + ph / 2);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Outdoor Bird Letter - Animated Login");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.add(new Main());
            frame.pack();
            frame.setLocationRelativeTo(null); // Center on screen
            frame.setVisible(true);
        });
    }
}