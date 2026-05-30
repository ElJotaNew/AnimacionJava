package com.mompygames.football;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class VoiceManager {
    private static final Object LOCK = new Object();
    private static String lastUtterance = "";

    private VoiceManager() {
    }

    public static void speak(String speaker, String text) {
        if (text == null || text.isBlank()) {
            return;
        }

        String utterance = speaker + ". " + text;
        synchronized (LOCK) {
            if (utterance.equals(lastUtterance)) {
                return;
            }
            lastUtterance = utterance;
        }

        Thread thread = new Thread(() -> runVbsTts(utterance), "voice-speaker");
        thread.setDaemon(true);
        thread.start();
    }

    private static void runVbsTts(String text) {
        String safeText = text.replace("\"", "\"\"");
        Path scriptFile = null;

        try {
            scriptFile = Files.createTempFile("football-voice-", ".vbs");
            String script = "Set voice = CreateObject(\"SAPI.SpVoice\")\r\n"
                    + "voice.Rate = -1\r\n"
                    + "voice.Volume = 100\r\n"
                    + "voice.Speak \"" + safeText + "\"\r\n";
            Files.writeString(scriptFile, script, StandardCharsets.UTF_8);

            ProcessBuilder processBuilder = new ProcessBuilder(
                    "wscript.exe",
                    "//B",
                    "//Nologo",
                    scriptFile.toAbsolutePath().toString()
            );
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();
            process.waitFor();
        } catch (IOException ex) {
            ex.printStackTrace();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } finally {
            if (scriptFile != null) {
                try {
                    Files.deleteIfExists(scriptFile);
                } catch (IOException ignored) {
                }
            }
        }
    }
}
