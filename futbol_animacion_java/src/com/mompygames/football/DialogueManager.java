package com.mompygames.football;

public final class DialogueManager {

    public static final int TOTAL_SECONDS = 30;

    private static final DialogueLine[] LINES = {
            new DialogueLine("Messi", true, "Qué carrera tan increíble hemos vivido. He tenido la suerte de ganar muchos títulos y cumplir grandes sueños."),
            new DialogueLine("Cristiano", false, "Sin duda. Yo también estoy orgulloso de los campeonatos y récords que he conseguido a lo largo de los años."),
            new DialogueLine("Messi", true, "La competencia entre nosotros ayudó a que ambos mejoráramos constantemente."),
            new DialogueLine("Cristiano", false, "Estoy de acuerdo. Cada temporada fue una oportunidad para superarnos."),
            new DialogueLine("Messi", true, "Más allá de los trofeos, el apoyo de los aficionados ha sido algo inolvidable."),
            new DialogueLine("Cristiano", false, "Exactamente. Ese cariño y esos recuerdos son parte de nuestro legado.")
    };

    private DialogueManager() {
    }

    public static DialogueLine getLine(double seconds) {
        int index = (int) Math.floor(seconds / 5.0);
        if (index < 0) {
            index = 0;
        }
        if (index >= LINES.length) {
            index = LINES.length - 1;
        }
        return LINES[index];
    }

    public static String getDialogue(double seconds) {
        return getLine(seconds).text;
    }

    public static String getSpeaker(double seconds) {
        return getLine(seconds).speaker;
    }

    public static boolean isLeftSpeaker(double seconds) {
        return getLine(seconds).leftSpeaker;
    }

    public static final class DialogueLine {
        public final String speaker;
        public final boolean leftSpeaker;
        public final String text;

        private DialogueLine(String speaker, boolean leftSpeaker, String text) {
            this.speaker = speaker;
            this.leftSpeaker = leftSpeaker;
            this.text = text;
        }
    }
}
