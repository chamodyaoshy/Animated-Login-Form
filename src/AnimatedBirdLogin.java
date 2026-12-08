import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AnimatedBirdLogin extends JPanel implements ActionListener {

    private static final int STAGE_FLYING = 0;
    private static final int STAGE_HANDOVER = 1;
    private static final int STAGE_UNFOLDING = 2;
    private static final int STAGE_LOGIN_READY = 3;

    private int stage = STAGE_FLYING;
    private Timer timer;
    private Random random = new Random();

    // Main messenger bird state
    private double birdX = 780;
    private double birdY = 175;
    private double birdScale = 0.72;
    private double wingPhase = 0;
    private boolean birdLeaving = false;
    private boolean birdGone = false;

    // Flock of birds flying across the upper sky
    private static class SkyBird {
        double x;
        double y;
        double speedX;
        double wavePhase;
        double waveSpeed;
        double scale;

        SkyBird(double x, double y, double speedX, double wavePhase, double waveSpeed, double scale) {
            this.x = x;
            this.y = y;
            this.speedX = speedX;
            this.wavePhase = wavePhase;
            this.waveSpeed = waveSpeed;
            this.scale = scale;
        }
    }

    private List<SkyBird> skyFlock = new ArrayList<>();

    // Playful Dog & Cat animation phase
    private double playPhase = 0.0;

    // Person arm & book state
    private double armExtend = 0.0;
    private double bookAside = 0.0;

    // Paper / Login card state
    private double paperX = 0;
    private double paperY = 0;
    private double paperW = 24;
    private double paperH = 16;

    // Login Form Components
    private JLabel titleLabel, userLabel, passLabel;
    private JTextField userField;
    private JPasswordField passField;
    private JButton loginButton;

    public AnimatedBirdLogin() {
        setPreferredSize(new Dimension(920, 580));
        setLayout(null);

        initSkyFlock();
        initLoginForm();

        timer = new Timer(16, this); // ~60 FPS
        timer.start();
    }

    private void initSkyFlock() {
        int count = 14;
        for (int i = 0; i < count; i++) {
            double startX = 950 + i * 75 + random.nextInt(45);
            double startY = 48 + random.nextInt(95);
            double speedX = 1.1 + random.nextDouble() * 1.1;
            double phase = random.nextDouble() * Math.PI * 2;
            double waveSpeed = 0.18 + random.nextDouble() * 0.1;
            double scale = 0.28 + random.nextDouble() * 0.24;
            skyFlock.add(new SkyBird(startX, startY, speedX, phase, waveSpeed, scale));
        }
    }

    private void initLoginForm() {
        titleLabel = new JLabel("MEMBER LOGIN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 21));
        titleLabel.setForeground(new Color(30, 41, 59));
        titleLabel.setBounds(330, 155, 260, 30);

        userLabel = new JLabel("Username");
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        userLabel.setForeground(new Color(71, 85, 105));
        userLabel.setBounds(340, 196, 240, 18);

        userField = new JTextField();
        userField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        userField.setBounds(340, 216, 240, 32);

        passLabel = new JLabel("Password");
        passLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        passLabel.setForeground(new Color(71, 85, 105));
        passLabel.setBounds(340, 258, 240, 18);

        passField = new JPasswordField();
        passField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        passField.setBounds(340, 278, 240, 32);

        loginButton = new JButton("LOGIN");
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        loginButton.setBackground(new Color(15, 118, 110));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setBounds(340, 326, 240, 38);

        loginButton.addActionListener(e -> {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword());
            if (!u.isEmpty() && !p.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Welcome, " + u + "!");
            } else {
                JOptionPane.showMessageDialog(this, "Enter Username and Password.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            }
        });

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
        updateSkyFlock();
        wingPhase += 0.26;
        playPhase += 0.085;

        if (birdLeaving && !birdGone) {
            birdX += 4.6;
            birdY -= 2.9;
            birdScale = Math.max(0.32, birdScale - 0.0045);
            if (birdX > getWidth() + 100 || birdY < -90) {
                birdGone = true;
            }
        }

        if (stage == STAGE_FLYING) {
            double targetX = 365;
            double targetY = 325;
            double targetScale = 1.15;

            birdX += (targetX - birdX) * 0.035;
            birdY += (targetY - birdY) * 0.035;
            birdScale += (targetScale - birdScale) * 0.035;

            paperX = birdX - 28 * birdScale;
            paperY = birdY + 1 * birdScale;

            if (Math.hypot(targetX - birdX, targetY - birdY) < 5) {
                stage = STAGE_HANDOVER;
            }
        } else if (stage == STAGE_HANDOVER) {
            armExtend = Math.min(1.0, armExtend + 0.04);
            bookAside = Math.min(1.0, bookAside + 0.045);

            if (armExtend >= 1.0 && bookAside >= 1.0) {
                stage = STAGE_UNFOLDING;
                birdLeaving = true;
            }
        } else if (stage == STAGE_UNFOLDING) {
            double targetX = 310;
            double targetY = 135;
            double targetW = 300;
            double targetH = 260;

            paperX += (targetX - paperX) * 0.08;
            paperY += (targetY - paperY) * 0.08;
            paperW += (targetW - paperW) * 0.08;
            paperH += (targetH - paperH) * 0.08;

            if (Math.abs(targetW - paperW) < 2) {
                paperX = targetX;
                paperY = targetY;
                paperW = targetW;
                paperH = targetH;
                stage = STAGE_LOGIN_READY;
                setLoginVisible(true);
                userField.requestFocusInWindow();
            }
        }

        repaint();
    }

    private void updateSkyFlock() {
        for (SkyBird b : skyFlock) {
            b.x -= b.speedX;
            b.wavePhase += b.waveSpeed;
            if (b.x < -70) {
                b.x = getWidth() + 40 + random.nextInt(120);
                b.y = 42 + random.nextInt(100);
                b.speedX = 1.1 + random.nextDouble() * 1.1;
                b.scale = 0.28 + random.nextDouble() * 0.24;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        draw3DEnvironment(g2);
        drawSkyFlock(g2);
        drawBackgroundHouse(g2);
        drawParkedCar(g2);
        drawForegroundScene(g2);
        drawPlayfulDogAndCat(g2);
        drawPersonReading(g2);

        if (!birdGone) {
            drawRealisticBird(g2, birdX, birdY, birdScale, wingPhase, birdLeaving);
        }

        drawPaperAndCard(g2);
    }

    private void draw3DEnvironment(Graphics2D g2) {
        int w = getWidth();
        int h = getHeight();
        int horizonY = 270;

        GradientPaint skyPaint = new GradientPaint(
                0, 0, new Color(54, 130, 206),
                0, horizonY, new Color(202, 232, 248)
        );
        g2.setPaint(skyPaint);
        g2.fillRect(0, 0, w, horizonY);

        RadialGradientPaint sunGlow = new RadialGradientPaint(
                new Point(135, 72), 95f,
                new float[]{0f, 0.4f, 1f},
                new Color[]{new Color(255, 246, 195, 230), new Color(255, 222, 125, 85), new Color(255, 222, 125, 0)}
        );
        g2.setPaint(sunGlow);
        g2.fillRect(0, 0, w, horizonY);

        g2.setColor(new Color(255, 255, 255, 175));
        g2.fillOval(250, 58, 95, 34);
        g2.fillOval(282, 46, 85, 42);
        g2.fillOval(590, 65, 110, 36);
        g2.fillOval(628, 52, 85, 44);

        g2.setColor(new Color(142, 184, 172));
        g2.fillArc(-130, horizonY - 52, 680, 115, 0, 180);
        g2.fillArc(390, horizonY - 62, 720, 125, 0, 180);

        GradientPaint groundPaint = new GradientPaint(
                0, horizonY, new Color(94, 152, 86),
                0, h, new Color(46, 98, 52)
        );
        g2.setPaint(groundPaint);
        g2.fillRect(0, horizonY, w, h - horizonY);

        Polygon driveway = new Polygon(
                new int[]{610, 770, 860, 565},
                new int[]{horizonY + 8, horizonY + 8, 375, 375},
                4
        );
        g2.setColor(new Color(175, 178, 174, 210));
        g2.fill(driveway);
    }

    private void drawSkyFlock(Graphics2D g2) {
        for (SkyBird b : skyFlock) {
            double bobY = b.y + Math.sin(b.wavePhase) * 4.5;
            double flap = Math.sin(b.wavePhase * 1.4);

            AffineTransform old = g2.getTransform();
            g2.translate(b.x, bobY);
            g2.scale(b.scale, b.scale);

            int wingY = (int) (-flap * 16);
            GeneralPath birdShape = new GeneralPath();
            birdShape.moveTo(-22, wingY);
            birdShape.quadTo(-9, wingY - 8, 0, 0);
            birdShape.quadTo(9, wingY - 8, 22, wingY);
            birdShape.quadTo(9, wingY - 2, 0, 4);
            birdShape.quadTo(-9, wingY - 2, -22, wingY);
            birdShape.closePath();

            g2.setColor(new Color(45, 68, 96, 185));
            g2.fill(birdShape);

            g2.setTransform(old);
        }
    }

    private void drawBackgroundHouse(Graphics2D g2) {
        int hx = 565;
        int hy = 178;
        int hw = 175;
        int hh = 102;

        g2.setColor(new Color(0, 0, 0, 45));
        g2.fillOval(hx - 10, hy + hh - 8, hw + 25, 22);

        GradientPaint wallGrad = new GradientPaint(
                hx, hy, new Color(246, 238, 222),
                hx + hw, hy + hh, new Color(212, 198, 176)
        );
        g2.setPaint(wallGrad);
        g2.fillRoundRect(hx, hy, hw, hh, 6, 6);

        Polygon sideWall = new Polygon(
                new int[]{hx + hw, hx + hw + 28, hx + hw + 28, hx + hw},
                new int[]{hy, hy + 12, hy + hh + 6, hy + hh},
                4
        );
        g2.setColor(new Color(188, 174, 152));
        g2.fill(sideWall);

        Polygon frontRoof = new Polygon(
                new int[]{hx - 14, hx + hw / 2, hx + hw + 14},
                new int[]{hy + 4, hy - 46, hy + 4},
                3
        );
        GradientPaint roofGrad = new GradientPaint(
                hx, hy - 46, new Color(166, 72, 56),
                hx, hy + 4, new Color(118, 46, 36)
        );
        g2.setPaint(roofGrad);
        g2.fill(frontRoof);

        Polygon sideRoof = new Polygon(
                new int[]{hx + hw / 2, hx + hw + 14, hx + hw + 36, hx + hw / 2 + 24},
                new int[]{hy - 46, hy + 4, hy + 14, hy - 36},
                4
        );
        g2.setColor(new Color(102, 40, 32));
        g2.fill(sideRoof);

        g2.setColor(new Color(132, 62, 48));
        g2.fillRect(hx + hw - 36, hy - 42, 16, 26);

        g2.setColor(new Color(104, 66, 42));
        g2.fillRoundRect(hx + 72, hy + 44, 28, 58, 4, 4);
        g2.setColor(new Color(225, 190, 90));
        g2.fillOval(hx + 93, hy + 72, 4, 4);

        drawHouseWindow(g2, hx + 22, hy + 36, 32, 28);
        drawHouseWindow(g2, hx + 118, hy + 36, 32, 28);
    }

    private void drawHouseWindow(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(new Color(255, 224, 130));
        g2.fillRect(x, y, w, h);

        g2.setColor(new Color(92, 64, 44));
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawRect(x, y, w, h);
        g2.drawLine(x + w / 2, y, x + w / 2, y + h);
        g2.drawLine(x, y + h / 2, x + w, y + h / 2);
    }

    private void drawParkedCar(Graphics2D g2) {
        int cx = 675;
        int cy = 304;

        g2.setColor(new Color(0, 0, 0, 65));
        g2.fillOval(cx - 8, cy + 28, 126, 16);

        GradientPaint carPaint = new GradientPaint(
                cx, cy, new Color(59, 130, 196),
                cx, cy + 32, new Color(28, 72, 124)
        );
        g2.setPaint(carPaint);
        g2.fillRoundRect(cx, cy + 12, 110, 22, 12, 12);

        Polygon cabin = new Polygon(
                new int[]{cx + 22, cx + 40, cx + 82, cx + 96},
                new int[]{cy + 13, cy - 2, cy - 2, cy + 13},
                4
        );
        g2.setColor(new Color(45, 108, 168));
        g2.fill(cabin);

        Polygon frontWin = new Polygon(
                new int[]{cx + 27, cx + 41, cx + 56, cx + 56},
                new int[]{cy + 12, cy + 1, cy + 1, cy + 12},
                4
        );
        Polygon rearWin = new Polygon(
                new int[]{cx + 60, cx + 80, cx + 91, cx + 60},
                new int[]{cy + 1, cy + 1, cy + 12, cy + 12},
                4
        );
        g2.setColor(new Color(205, 232, 248));
        g2.fill(frontWin);
        g2.fill(rearWin);

        g2.setColor(new Color(255, 244, 175));
        g2.fillRoundRect(cx + 2, cy + 16, 7, 5, 3, 3);
        g2.setColor(new Color(225, 55, 55));
        g2.fillRoundRect(cx + 102, cy + 16, 6, 5, 3, 3);

        drawCarWheel(g2, cx + 24, cy + 32);
        drawCarWheel(g2, cx + 86, cy + 32);
    }

    private void drawCarWheel(Graphics2D g2, int wx, int wy) {
        g2.setColor(new Color(28, 32, 36));
        g2.fillOval(wx - 10, wy - 10, 20, 20);
        g2.setColor(new Color(185, 195, 205));
        g2.fillOval(wx - 5, wy - 5, 10, 10);
    }

    private void drawForegroundScene(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 45));
        g2.fillOval(45, 425, 130, 28);

        GradientPaint trunkPaint = new GradientPaint(75, 240, new Color(120, 82, 62), 108, 240, new Color(75, 48, 35));
        g2.setPaint(trunkPaint);
        g2.fillRoundRect(78, 245, 28, 195, 6, 6);

        RadialGradientPaint canopyPaint = new RadialGradientPaint(
                new Point(82, 165), 95f,
                new float[]{0f, 0.7f, 1f},
                new Color[]{new Color(92, 178, 76), new Color(52, 128, 54), new Color(32, 88, 38)}
        );
        g2.setPaint(canopyPaint);
        g2.fillOval(25, 125, 135, 130);

        g2.setColor(new Color(0, 0, 0, 50));
        g2.fillOval(185, 432, 150, 26);

        g2.setColor(new Color(38, 46, 54));
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(198, 315, 198, 438);
        g2.drawLine(205, 385, 315, 385);
        g2.drawLine(212, 385, 212, 438);
        g2.drawLine(305, 385, 305, 438);

        g2.setColor(new Color(156, 108, 72));
        g2.fillRoundRect(188, 318, 16, 68, 5, 5);
        g2.fillRoundRect(195, 378, 132, 12, 5, 5);
        g2.setColor(new Color(185, 132, 92));
        g2.fillRect(197, 379, 128, 3);
    }

    private void drawPlayfulDogAndCat(Graphics2D g2) {
        int baseX = 725;
        int baseY = 475;

        double hopDog = Math.abs(Math.sin(playPhase * 1.3)) * 12;
        double moveDogX = Math.sin(playPhase * 0.7) * 18;

        double hopCat = Math.abs(Math.cos(playPhase * 1.5)) * 10;
        double moveCatX = Math.cos(playPhase * 0.7) * 16;

        int ballX = (int) (baseX + Math.sin(playPhase * 1.1) * 26);
        int ballY = (int) (baseY + 14 - Math.abs(Math.sin(playPhase * 2.2)) * 18);
        g2.setColor(new Color(0, 0, 0, 45));
        g2.fillOval(ballX - 5, baseY + 18, 12, 5);
        g2.setColor(new Color(225, 55, 55));
        g2.fillOval(ballX - 5, ballY, 11, 11);
        g2.setColor(new Color(255, 180, 180));
        g2.fillOval(ballX - 3, ballY + 2, 3, 3);

        int dx = (int) (baseX - 48 + moveDogX);
        int dy = (int) (baseY - hopDog);

        g2.setColor(new Color(0, 0, 0, 45));
        g2.fillOval(dx - 16, baseY + 16, 38, 9);

        g2.setColor(new Color(186, 124, 62));
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int tailWagY = dy - 8 + (int) (Math.sin(playPhase * 4.5) * 6);
        g2.drawLine(dx - 12, dy + 2, dx - 22, tailWagY);

        g2.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(dx - 8, dy + 10, dx - 11, dy + 20);
        g2.drawLine(dx + 10, dy + 10, dx + 14, dy + 20);

        g2.setColor(new Color(214, 152, 82));
        g2.fillRoundRect(dx - 14, dy - 2, 30, 16, 10, 10);
        g2.fillOval(dx + 8, dy - 14, 18, 17);

        g2.setColor(new Color(142, 86, 38));
        g2.fillOval(dx + 8, dy - 11, 7, 12);

        g2.setColor(Color.BLACK);
        g2.fillOval(dx + 20, dy - 9, 3, 3);
        g2.fillOval(dx + 24, dy - 6, 3, 3);

        g2.setColor(new Color(220, 45, 45));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawLine(dx + 11, dy - 1, dx + 17, dy + 3);

        int cx = (int) (baseX + 46 + moveCatX);
        int cy = (int) (baseY + 2 - hopCat);

        g2.setColor(new Color(0, 0, 0, 45));
        g2.fillOval(cx - 14, baseY + 16, 32, 8);

        g2.setColor(new Color(75, 82, 92));
        g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int catTailX = cx + 22 + (int) (Math.cos(playPhase * 3.5) * 5);
        g2.drawLine(cx + 12, cy + 4, catTailX, cy - 10);

        g2.setStroke(new BasicStroke(3.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx - 7, cy + 9, cx - 10, cy + 18);
        g2.drawLine(cx + 8, cy + 9, cx + 10, cy + 18);

        g2.setColor(new Color(88, 96, 108));
        g2.fillRoundRect(cx - 10, cy, 24, 13, 9, 9);
        g2.fillOval(cx - 18, cy - 10, 15, 14);

        Polygon leftEar = new Polygon(new int[]{cx - 16, cx - 14, cx - 11}, new int[]{cy - 8, cy - 15, cy - 9}, 3);
        Polygon rightEar = new Polygon(new int[]{cx - 10, cx - 7, cx - 5}, new int[]{cy - 9, cy - 15, cy - 8}, 3);
        g2.fill(leftEar);
        g2.fill(rightEar);

        g2.setColor(new Color(165, 235, 110));
        g2.fillOval(cx - 15, cy - 5, 3, 3);
        g2.fillOval(cx - 10, cy - 5, 3, 3);
    }

    private void drawPersonReading(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 50));
        g2.fillOval(225, 432, 105, 22);

        g2.setColor(new Color(42, 58, 78));
        g2.setStroke(new BasicStroke(15f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(242, 372, 296, 372);
        g2.drawLine(296, 372, 302, 434);

        g2.setColor(new Color(30, 30, 34));
        g2.fillRoundRect(294, 430, 26, 11, 6, 6);

        GradientPaint shirtPaint = new GradientPaint(
                215, 295, new Color(235, 138, 52),
                255, 375, new Color(182, 88, 22)
        );
        g2.setPaint(shirtPaint);
        g2.fillRoundRect(218, 295, 38, 84, 16, 16);

        g2.setColor(new Color(245, 198, 162));
        g2.fillOval(221, 250, 34, 36);

        g2.setColor(new Color(42, 32, 26));
        g2.fillArc(220, 248, 36, 24, 0, 180);

        g2.setColor(new Color(45, 35, 30));
        g2.fillOval(244, 264, 4, 4);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(245, 275, 250, 275);

        int bx = (int) (272 - bookAside * 54);
        int by = (int) (334 + bookAside * 32);
        g2.setColor(new Color(248, 250, 252));
        Polygon leftPage = new Polygon(new int[]{bx, bx + 20, bx + 20, bx}, new int[]{by, by + 5, by + 20, by + 15}, 4);
        Polygon rightPage = new Polygon(new int[]{bx + 20, bx + 40, bx + 40, bx + 20}, new int[]{by + 5, by - 2, by + 13, by + 20}, 4);
        g2.fill(leftPage);
        g2.fill(rightPage);
        g2.setColor(new Color(51, 92, 129));
        g2.setStroke(new BasicStroke(1.8f));
        g2.draw(leftPage);
        g2.draw(rightPage);

        g2.setColor(new Color(198, 98, 28));
        g2.setStroke(new BasicStroke(10.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int sx = 238, sy = 310;
        double readLift = (stage == STAGE_LOGIN_READY) ? 1.0 : 0.0;
        int hx = (int) (282 + armExtend * 46 - readLift * 18);
        int hy = (int) (342 - armExtend * 16 - readLift * 24);
        g2.drawLine(sx, sy, hx, hy);

        g2.setColor(new Color(245, 198, 162));
        g2.fillOval(hx - 5, hy - 5, 11, 11);
    }

    private void drawRealisticBird(Graphics2D g2, double x, double y, double scale, double phase, boolean facingRight) {
        AffineTransform old = g2.getTransform();
        g2.translate(x, y);
        g2.scale(facingRight ? -scale : scale, scale);

        GeneralPath body = new GeneralPath();
        body.moveTo(-14, 2);
        body.curveTo(-6, -12, 18, -11, 34, 2);
        body.curveTo(22, 14, -4, 15, -14, 2);
        body.closePath();

        GradientPaint bodyGrad = new GradientPaint(0, -10, new Color(56, 128, 196), 0, 14, new Color(24, 68, 118));
        g2.setPaint(bodyGrad);
        g2.fill(body);

        g2.setColor(new Color(165, 205, 238, 140));
        g2.fillOval(-8, 1, 18, 9);

        g2.setColor(new Color(28, 62, 102));
        Polygon tail = new Polygon(new int[]{32, 52, 49, 30}, new int[]{1, -5, 8, 5}, 4);
        g2.fill(tail);

        g2.setColor(new Color(42, 104, 168));
        g2.fillOval(-20, -11, 18, 17);

        g2.setColor(Color.WHITE);
        g2.fillOval(-15, -8, 6, 6);
        g2.setColor(Color.BLACK);
        g2.fill(new Ellipse2D.Float(-14f, -7f, 3.5f, 3.5f));
        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Float(-14.5f, -7.5f, 1.5f, 1.5f));

        g2.setColor(new Color(235, 165, 35));
        Polygon beak = new Polygon(new int[]{-20, -32, -20}, new int[]{-5, -2, 1}, 3);
        g2.fill(beak);

        double flap = Math.sin(phase);
        int tipY = (int) (-flap * 24);
        int tipX = (int) (8 + Math.abs(flap) * 6);

        GeneralPath wing = new GeneralPath();
        wing.moveTo(2, -3);
        wing.curveTo(10, tipY - 8, 22, tipY, tipX + 18, tipY + 4);
        wing.curveTo(16, tipY + 12, 8, 6, 2, 3);
        wing.closePath();

        g2.setColor(flap > 0 ? new Color(36, 92, 152) : new Color(72, 146, 214));
        g2.fill(wing);
        g2.setColor(new Color(20, 52, 88));
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(wing);

        g2.setTransform(old);
    }

    private void drawPaperAndCard(Graphics2D g2) {
        int px = (int) paperX;
        int py = (int) paperY;
        int pw = (int) paperW;
        int ph = (int) paperH;

        g2.setColor(new Color(0, 0, 0, 55));
        g2.fillRoundRect(px + 5, py + 7, pw, ph, 14, 14);

        g2.setColor(new Color(252, 252, 250));
        g2.fillRoundRect(px, py, pw, ph, 14, 14);

        g2.setColor(new Color(203, 213, 225));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(px, py, pw, ph, 14, 14);

        if (stage == STAGE_FLYING || stage == STAGE_HANDOVER) {
            g2.setColor(new Color(148, 163, 184));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawLine(px, py, px + pw / 2, py + ph / 2);
            g2.drawLine(px + pw, py, px + pw / 2, py + ph / 2);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Outdoor House, Pets & Letter Login");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.add(new AnimatedBirdLogin());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}