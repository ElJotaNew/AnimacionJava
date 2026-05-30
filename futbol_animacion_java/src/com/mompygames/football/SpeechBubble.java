package com.mompygames.football;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Polygon;

public final class SpeechBubble {
    private SpeechBubble() {
    }

    public static void draw(Graphics2D g2, String speaker, String text, int x, int y, int width, int height, boolean leftAligned) {
        int bubbleX = leftAligned ? x : x - width + 120;
        int bubbleY = y;

        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(bubbleX + 8, bubbleY + 8, width, height, 30, 30);

        g2.setColor(new Color(255, 250, 235));
        g2.fillRoundRect(bubbleX, bubbleY, width, height, 30, 30);

        g2.setColor(leftAligned ? new Color(35, 90, 200) : new Color(210, 60, 45));
        g2.fillRoundRect(bubbleX, bubbleY, 12, height, 30, 30);

        Polygon tail = new Polygon();
        if (leftAligned) {
            tail.addPoint(bubbleX + 90, bubbleY + height);
            tail.addPoint(bubbleX + 130, bubbleY + height);
            tail.addPoint(bubbleX + 115, bubbleY + height + 30);
        } else {
            tail.addPoint(bubbleX + width - 90, bubbleY + height);
            tail.addPoint(bubbleX + width - 130, bubbleY + height);
            tail.addPoint(bubbleX + width - 115, bubbleY + height + 30);
        }
        g2.fillPolygon(tail);

        g2.setFont(new Font("Arial", Font.BOLD, 26));
        g2.setColor(new Color(25, 25, 30));
        g2.drawString(speaker, bubbleX + 32, bubbleY + 38);

        g2.setFont(new Font("Arial", Font.PLAIN, 24));
        g2.setColor(new Color(35, 35, 40));
        drawWrappedText(g2, text, bubbleX + 32, bubbleY + 76, width - 64);

        g2.setColor(new Color(255, 255, 255, 90));
        g2.drawRoundRect(bubbleX, bubbleY, width, height, 30, 30);
    }

    private static void drawWrappedText(Graphics2D g2, String text, int x, int y, int width) {
        FontMetrics metrics = g2.getFontMetrics();
        StringBuilder line = new StringBuilder();
        int cursorY = y;

        for (String word : text.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (metrics.stringWidth(candidate) > width && line.length() > 0) {
                g2.drawString(line.toString(), x, cursorY);
                cursorY += metrics.getHeight() + 2;
                line.setLength(0);
                line.append(word);
            } else {
                if (line.length() > 0) {
                    line.append(" ");
                }
                line.append(word);
            }
        }

        if (line.length() > 0) {
            g2.drawString(line.toString(), x, cursorY);
        }
    }
}
