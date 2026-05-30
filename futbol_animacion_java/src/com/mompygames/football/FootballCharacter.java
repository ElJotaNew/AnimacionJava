package com.mompygames.football;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;

public final class FootballCharacter {
    private FootballCharacter() {
    }

    public static void drawMessi(Graphics2D g2, int baseX, int baseY, double time, double phraseProgress, boolean speaking) {
        drawCharacter(g2, baseX, baseY, time, phraseProgress, speaking,
                new Color(42, 108, 232),
                new Color(248, 214, 175),
                new Color(140, 92, 52),
                new Color(250, 250, 250),
                true);
    }

    public static void drawCristiano(Graphics2D g2, int baseX, int baseY, double time, double phraseProgress, boolean speaking) {
        drawCharacter(g2, baseX, baseY, time, phraseProgress, speaking,
                new Color(212, 52, 44),
                new Color(237, 202, 162),
                new Color(70, 45, 35),
                new Color(240, 240, 240),
                false);
    }

    private static void drawCharacter(Graphics2D g2, int baseX, int baseY, double time, double phraseProgress, boolean speaking,
                                      Color shirtColor, Color skinColor, Color hairColor, Color shortsColor, boolean leftFacing) {
        Graphics2D g = (Graphics2D) g2.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            double bob = Math.sin(time * 4.0) * 6.0;
            double breathe = Math.sin(time * 2.0) * 2.0;
            double armSwing = Math.sin(time * 3.0) * 0.18 + (speaking ? Math.sin(time * 6.0) * 0.08 : 0.0);
            double headTilt = Math.sin(time * 1.6) * 0.05 + (speaking ? Math.sin(time * 7.0) * 0.02 : 0.0);
            double mouthOpen = speaking ? 0.75 + (Math.sin(phraseProgress * Math.PI * 2.0) * 0.35 + 0.35) : 0.18;
            double eyeOpen = speaking ? 0.92 : 0.78;

            g.translate(baseX, baseY + bob);
            g.scale(leftFacing ? 1.0 : -1.0, 1.0);
            g.scale(1.15, 1.15);

            drawShadow(g);
            drawLegs(g, shortsColor, breathe);
            drawTorso(g, shirtColor);
            drawArms(g, shirtColor, skinColor, armSwing, speaking);
            drawHead(g, skinColor, hairColor, mouthOpen, eyeOpen, headTilt, speaking);
        } finally {
            g.dispose();
        }
    }

    private static void drawShadow(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 85));
        g.fillOval(-62, 198, 124, 22);
    }

    private static void drawLegs(Graphics2D g, Color shortsColor, double breathe) {
        g.setColor(new Color(20, 20, 25));
        g.fillRoundRect(-30, 136, 22, 72 + (int) breathe, 10, 10);
        g.fillRoundRect(8, 136, 22, 72 - (int) breathe, 10, 10);

        g.setColor(shortsColor);
        g.fillRoundRect(-42, 106, 84, 42, 16, 16);

        g.setColor(new Color(255, 255, 255, 230));
        g.fillRoundRect(-34, 202 + (int) breathe, 28, 12, 8, 8);
        g.fillRoundRect(6, 202 - (int) breathe, 28, 12, 8, 8);

        g.setColor(new Color(0, 0, 0, 180));
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(-42, 106, 84, 42, 16, 16);
        g.drawRoundRect(-30, 136, 22, 72 + (int) breathe, 10, 10);
        g.drawRoundRect(8, 136, 22, 72 - (int) breathe, 10, 10);
    }

    private static void drawTorso(Graphics2D g, Color shirtColor) {
        g.setColor(shirtColor);
        g.fillRoundRect(-52, 54, 104, 82, 28, 28);
        g.fillRoundRect(-44, 44, 88, 28, 16, 16);

        g.setColor(new Color(255, 255, 255, 55));
        g.fillRoundRect(-14, 60, 28, 68, 10, 10);

        g.setColor(new Color(0, 0, 0, 185));
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(-52, 54, 104, 82, 28, 28);
        g.drawRoundRect(-44, 44, 88, 28, 16, 16);
    }

    private static void drawArms(Graphics2D g, Color shirtColor, Color skinColor, double armSwing, boolean speaking) {
        g.setColor(shirtColor);
        g.fillRoundRect(-74, 66, 24, 18, 10, 10);
        g.fillRoundRect(50, 66, 24, 18, 10, 10);

        AffineTransform original = g.getTransform();

        g.rotate(-0.48 + armSwing);
        g.setColor(skinColor);
        g.fillRoundRect(-84, 70, 22, 72, 10, 10);
        g.setColor(new Color(0, 0, 0, 170));
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(-84, 70, 22, 72, 10, 10);

        g.setTransform(original);
        g.rotate(0.52 - armSwing);
        g.setColor(skinColor);
        g.fillRoundRect(62, 66, 22, 72, 10, 10);
        g.setColor(new Color(0, 0, 0, 170));
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(62, 66, 22, 72, 10, 10);

        g.setTransform(original);

        if (speaking) {
            g.setColor(new Color(255, 255, 255, 50));
            g.fillOval(-94, 130, 16, 16);
        }
    }

    private static void drawHead(Graphics2D g, Color skinColor, Color hairColor, double mouthOpen, double eyeOpen, double headTilt, boolean speaking) {
        AffineTransform original = g.getTransform();
        g.rotate(headTilt);

        g.setColor(skinColor);
        g.fillOval(-38, -18, 76, 78);

        g.setColor(hairColor);
        g.fillArc(-40, -20, 80, 52, 0, 180);
        g.fillArc(-28, -16, 56, 28, 0, 180);

        g.setColor(new Color(0, 0, 0, 175));
        g.setStroke(new BasicStroke(3f));
        g.drawOval(-38, -18, 76, 78);

        g.setColor(new Color(255, 255, 255));
        g.fillOval(-24, 10, 13, 9);
        g.fillOval(11, 10, 13, 9);

        g.setColor(new Color(25, 25, 30));
        g.fillOval(-20, 11, 5, Math.max(4, (int) (8 * eyeOpen)));
        g.fillOval(15, 11, 5, Math.max(4, (int) (8 * eyeOpen)));

        g.setColor(new Color(205, 140, 120));
        g.fillRoundRect(-3, 30, 6, 12, 6, 6);

        g.setColor(new Color(120, 45, 40));
        int mouthWidth = speaking ? 24 : 16;
        int mouthHeight = speaking ? (int) (7 + 8 * mouthOpen) : 5;
        g.fillRoundRect(-mouthWidth / 2, 45, mouthWidth, mouthHeight, 10, 10);

        if (speaking) {
            g.setColor(new Color(255, 255, 255, 60));
            g.fillOval(-30, 25, 22, 8);
        }

        g.setTransform(original);
    }
}
