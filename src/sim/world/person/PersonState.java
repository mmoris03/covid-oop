package sim.world.person;

public enum PersonState {
    SUSCEPTIBLE('S', "Susceptible", "\u001B[32m"),
    INFECTED('I', "Infected", "\u001B[31m"),
    RECOVERED('R', "Recovered", "\u001B[34m"),
    DEAD('D', "Dead", "\u001B[90m");

    private static final String ANSI_RESET = "\u001B[0m";

    private final char symbol;
    private final String displayText;
    private final String ansiColor;

    PersonState(char symbol, String displayText, String ansiColor) {
        this.symbol = symbol;
        this.displayText = displayText;
        this.ansiColor = ansiColor;
    }

    public char getSymbol() {
        return symbol;
    }

    public String getDisplayText() {
        return displayText;
    }

    public String colorize(char glyph, boolean useColors) {
        if (!useColors) {
            return String.valueOf(glyph);
        }
        return ansiColor + glyph + ANSI_RESET;
    }

    public String colorize(String text, boolean useColors) {
        if (!useColors || text.isEmpty()) {
            return text;
        }
        return ansiColor + text + ANSI_RESET;
    }
}

