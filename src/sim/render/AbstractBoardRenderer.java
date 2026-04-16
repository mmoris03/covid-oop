package sim.render;

import sim.world.Board;
import sim.world.CellPosition;
import sim.world.Person;
import sim.world.World;

public abstract class AbstractBoardRenderer implements Renderer {
    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_GREEN = "\u001B[32m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_BLUE = "\u001B[34m";
    private static final String ANSI_GRAY = "\u001B[90m";

    private static final char HISTOGRAM_GLYPH = '█';
    private static final char HISTOGRAM_EMPTY_GLYPH = '░';
    private static final int HISTOGRAM_BAR_WIDTH = 40;
    private static final char LEGEND_SOLID_GLYPH = '●';

    @Override
    public void renderHeader(String diseaseName, World world, int totalTicks) {
        Board board = world.getBoard();
        writeLine("==================================================");
        writeLine(String.format("Simulacion epidemiologica: %s", diseaseName));
        writeLine(String.format(
                "Tablero: %dx%d | Poblacion inicial: %d | Ticks: %d",
                board.getWidth(),
                board.getHeight(),
                world.getTotalPopulation(),
                totalTicks
        ));
        writeLine("==================================================");
        writeLine("");
    }

    @Override
    public void render(World world, int tick) {
        Board board = world.getBoard();
        char[][] grid = new char[board.getHeight()][board.getWidth()];

        for (int row = 0; row < board.getHeight(); row++) {
            for (int col = 0; col < board.getWidth(); col++) {
                grid[row][col] = '.';
            }
        }

        for (Person person : world.getPeople()) {
            CellPosition pos = world.getPosition(person);
            char symbol = stateToSymbol(person.getState());
            grid[pos.getRow()][pos.getCol()] = mergeSymbol(grid[pos.getRow()][pos.getCol()], symbol);
        }

        long infected = world.getPeople().stream().filter(Person::isInfected).count();
        long recovered = world.getPeople().stream().filter(p -> p.getState() == Person.State.RECOVERED).count();
        long dead = world.getDeadCount();
        long susceptible = world.getPeople().size() - infected - recovered;

        writeLine(String.format("Tick %d", tick));
        writeLine(
                "Leyenda: "
                        + colorizeSymbol(Person.State.SUSCEPTIBLE.getSymbol(), LEGEND_SOLID_GLYPH) + "=" + Person.State.SUSCEPTIBLE.getDisplayText() + ", "
                        + colorizeSymbol(Person.State.INFECTED.getSymbol(), LEGEND_SOLID_GLYPH) + "=" + Person.State.INFECTED.getDisplayText() + ", "
                        + colorizeSymbol(Person.State.RECOVERED.getSymbol(), LEGEND_SOLID_GLYPH) + "=" + Person.State.RECOVERED.getDisplayText() + ", "
                        + colorizeSymbol(Person.State.DEAD.getSymbol(), LEGEND_SOLID_GLYPH) + "=" + Person.State.DEAD.getDisplayText() + ", .=Vacia"
        );
        writeHistogram(susceptible, infected, recovered, dead, world.getTotalPopulation());

        writeOuterBorder(board.getWidth());
        for (int row = 0; row < board.getHeight(); row++) {
            writeCompactRow(grid[row]);
        }
        writeOuterBorder(board.getWidth());
        writeLine("");
    }

    protected abstract void writeLine(String line);

    protected abstract boolean useColors();

    private char stateToSymbol(Person.State state) {
        if (state == Person.State.INFECTED) {
            return 'I';
        }
        if (state == Person.State.RECOVERED) {
            return 'R';
        }
        return 'S';
    }

    private char mergeSymbol(char current, char incoming) {
        if (current == '.') {
            return incoming;
        }
        if (current == incoming) {
            return current;
        }
        if (current == 'I' || incoming == 'I') {
            return 'I';
        }
        if (current == 'R' || incoming == 'R') {
            return 'R';
        }
        return 'S';
    }

    private void writeHistogram(long susceptible, long infected, long recovered, long dead, int totalPopulation) {
        writeLine("Histograma SIRD:");
        writeBar('S', susceptible, totalPopulation);
        writeBar('I', infected, totalPopulation);
        writeBar('R', recovered, totalPopulation);
        writeBar('D', dead, totalPopulation);
        writeLine("");
    }

    private void writeBar(char stateSymbol, long value, int totalPopulation) {
        int filledWidth = totalPopulation == 0
                ? 0
                : (int) Math.round((double) value * HISTOGRAM_BAR_WIDTH / totalPopulation);
        int emptyWidth = Math.max(0, HISTOGRAM_BAR_WIDTH - filledWidth);

        String filled = String.valueOf(HISTOGRAM_GLYPH).repeat(filledWidth);
        String bar = colorizeStateText(stateSymbol, filled)
                + String.valueOf(HISTOGRAM_EMPTY_GLYPH).repeat(emptyWidth);
        writeLine(String.format("%s [%s] %d", colorize(stateSymbol), bar, value));
    }

    private void writeOuterBorder(int width) {
        int innerWidth = width * 2 + 1;
        writeLine("+" + "-".repeat(innerWidth) + "+");
    }

    private void writeCompactRow(char[] rowValues) {
        StringBuilder row = new StringBuilder();
        for (int i = 0; i < rowValues.length; i++) {
            if (i > 0) {
                row.append(' ');
            }
            row.append(colorize(rowValues[i]));
        }
        writeLine("| " + row + " |");
    }

    private String colorize(char symbol) {
        return colorizeSymbol(symbol, symbol);
    }

    private String colorizeSymbol(char stateSymbol, char glyph) {
        if (!useColors()) {
            return String.valueOf(glyph);
        }
        if (stateSymbol == 'S') {
            return ANSI_GREEN + glyph + ANSI_RESET;
        }
        if (stateSymbol == 'I') {
            return ANSI_RED + glyph + ANSI_RESET;
        }
        if (stateSymbol == 'R') {
            return ANSI_BLUE + glyph + ANSI_RESET;
        }
        if (stateSymbol == 'D') {
            return ANSI_GRAY + glyph + ANSI_RESET;
        }
        return String.valueOf(glyph);
    }

    private String colorizeStateText(char stateSymbol, String text) {
        if (!useColors() || text.isEmpty()) {
            return text;
        }
        if (stateSymbol == 'S') {
            return ANSI_GREEN + text + ANSI_RESET;
        }
        if (stateSymbol == 'I') {
            return ANSI_RED + text + ANSI_RESET;
        }
        if (stateSymbol == 'R') {
            return ANSI_BLUE + text + ANSI_RESET;
        }
        if (stateSymbol == 'D') {
            return ANSI_GRAY + text + ANSI_RESET;
        }
        return text;
    }
}

