package com.mompygames.football;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;

public class GamePanel extends JPanel {
    public static final int WIDTH = 1920;
    public static final int HEIGHT = 1080;
    private static final int FPS_DELAY_MS = 33;
    private static final double TOTAL_SECONDS = 30.0;
    private static final int DIALOGUE_BLOCK_SECONDS = 5;

    private final long startNanos;
    private int lastSpokenBlock = -1;

    public GamePanel() {
        this.startNanos = System.nanoTime();
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
        new Timer(FPS_DELAY_MS, e -> repaint()).start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            applyQualityHints(g2);

            double elapsedSeconds = (System.nanoTime() - startNanos) / 1_000_000_000.0;
            double timeline = Math.min(elapsedSeconds, TOTAL_SECONDS);
            int dialogueBlock = (int) Math.floor(timeline / DIALOGUE_BLOCK_SECONDS);
            if (dialogueBlock != lastSpokenBlock) {
                lastSpokenBlock = dialogueBlock;
                DialogueManager.DialogueLine spokenLine = DialogueManager.getLine(timeline);
                // Habla solo cuando cambia el bloque de diálogo
                // (evita que se dispare demasiadas veces y suene “raro”)
                VoiceManager.speak(spokenLine.speaker, spokenLine.text);


            }

            double zoom = computeZoom(timeline);
            int width = getWidth();
            int height = getHeight();

            AffineTransform original = g2.getTransform();
            g2.translate(width / 2.0, height / 2.0);
            g2.scale(zoom, zoom);
            g2.translate(-width / 2.0, -height / 2.0);

            StadiumScene.draw(g2, width, height, timeline);

            DialogueManager.DialogueLine line = DialogueManager.getLine(timeline);
            double phraseProgress = (timeline % DIALOGUE_BLOCK_SECONDS) / (double) DIALOGUE_BLOCK_SECONDS;

            int leftPlayerX = (int) (width * 0.29);
            int rightPlayerX = (int) (width * 0.71);
            int playerY = (int) (height * 0.43);

            drawSpotlight(g2, leftPlayerX, playerY, 180, 95);
            drawSpotlight(g2, rightPlayerX, playerY, 180, 95);

            FootballCharacter.drawMessi(g2, leftPlayerX, playerY, timeline, phraseProgress, line.leftSpeaker && timeline < TOTAL_SECONDS);
            FootballCharacter.drawCristiano(g2, rightPlayerX, playerY + 4, timeline, phraseProgress, !line.leftSpeaker && timeline < TOTAL_SECONDS);

            // Cuadro de diálogo abajo (no encima), evitando que se salga de la pantalla
            int bubbleHeight = 180;
            int bottomPadding = 40;
            int bubbleY = Math.max(36, height - bottomPadding - bubbleHeight);
            // Quitar globo grande para que no salga sobre ellos
            // SpeechBubble.draw(g2, line.speaker, line.text, line.leftSpeaker ? 120 : width - 940, bubbleY, 820, bubbleHeight, line.leftSpeaker);

            // Dejar solo la barra de subtítulos abajo
            drawSubtitleBar(g2, line, timeline, width, height);

            g2.setTransform(original);

        } finally {
            g2.dispose();
        }
    }

    private void applyQualityHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    private double computeZoom(double time) {
        if (time < 24.0) {
            return 1.0;
        }
        double progress = Math.min((time - 24.0) / 6.0, 1.0);
        return 1.0 - (0.08 * easeInOut(progress));
    }

    private double easeInOut(double value) {
        return value < 0.5 ? 2.0 * value * value : 1.0 - Math.pow(-2.0 * value + 2.0, 2.0) / 2.0;
    }

    private void drawSpotlight(Graphics2D g2, int centerX, int centerY, int width, int height) {
        g2.setColor(new Color(255, 255, 210, 45));
        g2.fillOval(centerX - width / 2, centerY - height / 2, width, height);
    }

    private void drawSubtitleBar(Graphics2D g2, DialogueManager.DialogueLine line, double timeline, int width, int height) {
        int barY = height - 140;
        int barH = 115;

        // Fondo y franja de color: menos “ruido” visual para que el diálogo se vea limpio
        g2.setColor(new Color(0, 0, 0, 165));
        g2.fillRoundRect(80, barY, width - 160, barH, 28, 28);
        g2.setColor(line.leftSpeaker ? new Color(35, 90, 200) : new Color(210, 60, 45));
        g2.fillRoundRect(80, barY, 10, barH, 28, 28);


        g2.setFont(new Font("Arial", Font.BOLD, 30));
        g2.setColor(Color.WHITE);
        g2.drawString(line.speaker, 130, barY + 38);

        g2.setFont(new Font("Arial", Font.PLAIN, 26));
        FontMetrics metrics = g2.getFontMetrics();
        drawWrappedText(g2, line.text, 130, barY + 75, width - 300, metrics);

        g2.setFont(new Font("Arial", Font.BOLD, 22));
        g2.setColor(new Color(255, 235, 160));
        g2.drawString(String.format("0:%02d / 0:30", Math.min((int) timeline, 30)), width - 230, barY + 38);
    }

    private void drawWrappedText(Graphics2D g2, String text, int x, int y, int width, FontMetrics metrics) {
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
