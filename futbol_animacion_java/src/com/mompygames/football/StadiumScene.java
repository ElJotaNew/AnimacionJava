package com.mompygames.football;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

public final class StadiumScene {
    private static final Color SKY = new Color(8, 14, 28);
    private static final Color STADIUM_DARK = new Color(26, 30, 42);
    private static final Color STADIUM_LIGHT = new Color(62, 68, 84);
    private static final Color GRASS_A = new Color(26, 135, 46);
    private static final Color GRASS_B = new Color(22, 118, 40);
    private static final Color LINE_WHITE = new Color(240, 240, 240);
    private static final Color CROWD_DARK = new Color(30, 33, 38);
    private static final Color CROWD_LIGHT = new Color(240, 220, 80);
    private static final Color SPOTLIGHT = new Color(255, 248, 210, 60);

    private StadiumScene() {
    }

    public static void draw(Graphics2D g2, int width, int height, double time) {
        g2.setColor(SKY);
        g2.fillRect(0, 0, width, height);

        drawMoon(g2, width);
        drawUpperStands(g2, width);
        drawFloodLights(g2, width);
        drawSpotlights(g2, width, time);
        drawPitch(g2, width, height);
        drawLowerStands(g2, width, height, time);
        drawCrowdWave(g2, width, height, time);
    }

    private static void drawMoon(Graphics2D g2, int width) {
        g2.setColor(new Color(250, 250, 245));
        g2.fillOval(width - 260, 70, 70, 70);
        g2.setColor(SKY);
        g2.fillOval(width - 246, 78, 54, 54);
    }

    private static void drawUpperStands(Graphics2D g2, int width) {
        g2.setColor(STADIUM_DARK);
        g2.fillRect(0, 120, width, 230);
        g2.setColor(STADIUM_LIGHT);
        g2.fillRect(0, 120, width, 18);
        drawCrowdRows(g2, 0, 150, width, 7, 20, CROWD_DARK);
    }

    private static void drawFloodLights(Graphics2D g2, int width) {
        int[] xs = {90, 320, width - 320, width - 90};
        for (int x : xs) {
            g2.setColor(new Color(190, 195, 210));
            g2.fillRoundRect(x - 18, 70, 36, 130, 18, 18);
            g2.setColor(new Color(255, 255, 240));
            g2.fillRoundRect(x - 48, 36, 96, 40, 16, 16);
            g2.setColor(new Color(255, 245, 200));
            g2.fillOval(x - 14, 44, 28, 28);
        }
    }

    private static void drawSpotlights(Graphics2D g2, int width, double time) {
        g2.setColor(SPOTLIGHT);
        int sway = (int) (Math.sin(time * 0.8) * 25);
        Polygon leftBeam = new Polygon(
                new int[]{100, 290, 800 + sway, 560 + sway},
                new int[]{92, 92, 620, 620},
                4
        );
        Polygon rightBeam = new Polygon(
                new int[]{width - 100, width - 290, width - 800 - sway, width - 560 - sway},
                new int[]{92, 92, 620, 620},
                4
        );
        g2.fillPolygon(leftBeam);
        g2.fillPolygon(rightBeam);
    }

    private static void drawPitch(Graphics2D g2, int width, int height) {
        int pitchTop = 370;
        g2.setColor(GRASS_A);
        g2.fillRect(0, pitchTop, width, height - pitchTop);

        for (int y = pitchTop; y < height; y += 24) {
            g2.setColor(((y / 24) % 2 == 0) ? GRASS_A : GRASS_B);
            g2.fillRect(0, y, width, 24);
        }

        g2.setColor(new Color(255, 255, 255, 20));
        g2.fillOval(340, 560, 1240, 370);

        g2.setColor(LINE_WHITE);
        g2.fillRect(140, 420, width - 280, 6);
        g2.fillRect(140, 420, 6, 540);
        g2.fillRect(width - 146, 420, 6, 540);
        g2.fillRect(140, 954, width - 280, 6);
        g2.fillRect(width / 2 - 3, 420, 6, 540);
        g2.fillOval(width / 2 - 85, 650, 170, 170);
        g2.fillOval(width / 2 - 8, 733, 16, 16);

        g2.fillRect(140, 560, 180, 6);
        g2.fillRect(140, 560, 6, 220);
        g2.fillRect(314, 560, 6, 220);
        g2.fillRect(140, 780, 180, 6);

        g2.fillRect(width - 320, 560, 180, 6);
        g2.fillRect(width - 320, 560, 6, 220);
        g2.fillRect(width - 146, 560, 6, 220);
        g2.fillRect(width - 320, 780, 180, 6);
    }

    private static void drawLowerStands(Graphics2D g2, int width, int height, double time) {
        g2.setColor(new Color(24, 28, 38));
        g2.fillRect(0, 300, width, 120);

        g2.setColor(new Color(55, 60, 72));
        g2.fillRoundRect(0, 320, width, 90, 0, 0);

        drawCrowdRows(g2, 0, 332, width, 5, 18, CROWD_LIGHT);
        drawCrowdRows(g2, 0, 352, width, 6, 16, new Color(255, 120, 60));

        g2.setColor(new Color(15, 15, 18));
        g2.fillRect(0, 900, width, 20);
        g2.setColor(new Color(40, 42, 50));
        g2.fillRect(0, 920, width, 20);

        g2.setColor(new Color(255, 255, 255, 18));
        for (int i = 0; i < 16; i++) {
            int x = 40 + i * 120;
            int offset = (int) (Math.sin(time * 2.2 + i) * 4);
            g2.fillRect(x, 910 + offset, 70, 4);
        }
    }

    private static void drawCrowdWave(Graphics2D g2, int width, int height, double time) {
        for (int i = 0; i < 30; i++) {
            int x = 50 + i * 63;
            int y = 338 + (int) (Math.sin(time * 2.4 + i * 0.6) * 6);
            g2.setColor((i % 3 == 0) ? CROWD_LIGHT : new Color(255, 120, 60));
            g2.fillOval(x, y, 16, 16);
            g2.fillRect(x + 4, y + 14, 8, 16);
        }
    }

    private static void drawCrowdRows(Graphics2D g2, int startX, int startY, int width, int rowCount, int step, Color color) {
        g2.setColor(color);
        for (int row = 0; row < rowCount; row++) {
            int y = startY + row * step;
            for (int x = startX + 20; x < width - 20; x += 28) {
                g2.fillOval(x, y, 8, 8);
                g2.fillRect(x + 2, y + 7, 4, 8);
            }
        }
    }
}
