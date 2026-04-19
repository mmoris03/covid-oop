package sim.render;

import sim.world.board.Board;
import sim.world.person.CellPosition;
import sim.world.person.Person;
import sim.world.person.PersonState;
import sim.world.World;

import java.util.HashMap;
import java.util.Map;

public abstract class AbstractRenderer implements Renderer {
    private static final char HISTOGRAM_GLYPH = '█';
    private static final char HISTOGRAM_EMPTY_GLYPH = '░';
    private static final int HISTOGRAM_BAR_WIDTH = 40;
    private static final char LEGEND_SOLID_GLYPH = '●';

    @Override
    public void renderHeader(String diseaseName, World world, int totalTicks) {
        Board board = world.getBoard();
        writeLine("==================================================");
        writeLine(String.format("Epidemiological simulation: %s", diseaseName));
        writeLine(String.format(
                "Board: %s | Capacity: %d cells | Initial population: %d | Ticks: %d",
                board.getBoardInfo(),
                board.getCapacity(),
                world.getTotalPopulation(),
                totalTicks
        ));
        writeLine("==================================================");
        writeLine("");
    }

    @Override
    public void render(World world, int tick) {
        Board board = world.getBoard();
        Map<CellPosition, String> cellToGlyph = new HashMap<>();

        for (Person person : world.getPeopleOnBoard()) {
            CellPosition pos = person.getPosition();
            PersonState state = person.getState();
            cellToGlyph.put(pos, state.colorize(state.getSymbol(), useColors()));
        }

        long infected = world.countPeopleInState(PersonState.INFECTED);
        long recovered = world.countPeopleInState(PersonState.RECOVERED);
        long susceptible = world.countPeopleInState(PersonState.SUSCEPTIBLE);
        long dead = world.countPeopleInState(PersonState.DEAD);

        writeLine(String.format("Tick %d", tick));
        writeLine(
                "Legend: "
                        + legendEntry(PersonState.SUSCEPTIBLE) + ", "
                        + legendEntry(PersonState.INFECTED) + ", "
                        + legendEntry(PersonState.RECOVERED) + ", "
                        + legendEntry(PersonState.DEAD) + ", .=Empty"
        );
        writeHistogram(susceptible, infected, recovered, dead, world.getTotalPopulation());

        board.print(cellToGlyph);
        writeLine("");
    }

    protected abstract void writeLine(String line);

    protected abstract boolean useColors();


    private void writeHistogram(long susceptible, long infected, long recovered, long dead, int totalPopulation) {
        writeLine("SIRD histogram:");
        writeBar(PersonState.SUSCEPTIBLE, susceptible, totalPopulation);
        writeBar(PersonState.INFECTED, infected, totalPopulation);
        writeBar(PersonState.RECOVERED, recovered, totalPopulation);
        writeBar(PersonState.DEAD, dead, totalPopulation);
        writeLine("");
    }

    private void writeBar(PersonState state, long value, int totalPopulation) {
        int filledWidth = totalPopulation == 0
                ? 0
                : (int) Math.round((double) value * HISTOGRAM_BAR_WIDTH / totalPopulation);
        int emptyWidth = Math.max(0, HISTOGRAM_BAR_WIDTH - filledWidth);

        String filled = String.valueOf(HISTOGRAM_GLYPH).repeat(filledWidth);
        String bar = state.colorize(filled, useColors())
                + String.valueOf(HISTOGRAM_EMPTY_GLYPH).repeat(emptyWidth);
        writeLine(String.format("%s [%s] %d", state.colorize(state.getSymbol(), useColors()), bar, value));
    }


    private String legendEntry(PersonState state) {
        char legendGlyph = useColors() ? LEGEND_SOLID_GLYPH : state.getSymbol();
        return state.colorize(legendGlyph, useColors()) + "=" + state.getDisplayText();
    }
}

