package sim.world;

import sim.config.WorldConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Random;
import java.util.Set;

public class World {
    private final Board board;
    private final int totalPopulation;
    private int deadCount;

    private final List<Person> people;
    private final Map<Person, CellPosition> positions;

    public World(WorldConfig worldConfig, Random random) {
        if (worldConfig == null) {
            throw new IllegalArgumentException("worldConfig cannot be null");
        }
        if (random == null) {
            throw new IllegalArgumentException("random cannot be null");
        }

        this.board = new Board(worldConfig.getBoardWidth(), worldConfig.getBoardHeight());
        this.totalPopulation = worldConfig.getPopulation();
        this.people = new ArrayList<>();
        this.positions = new HashMap<>();
        this.deadCount = 0;

        initialize(worldConfig, random);
    }

    private void initialize(WorldConfig worldConfig, Random random) {
        List<CellPosition> allCells = new ArrayList<>();
        for (int row = 0; row < worldConfig.getBoardHeight(); row++) {
            for (int col = 0; col < worldConfig.getBoardWidth(); col++) {
                allCells.add(new CellPosition(row, col));
            }
        }
        Collections.shuffle(allCells, random);

        for (int i = 0; i < worldConfig.getPopulation(); i++) {
            Person.State state = (i < worldConfig.getInitialInfectedCount())
                    ? Person.State.INFECTED
                    : Person.State.SUSCEPTIBLE;
            Person person = new Person(state);
            people.add(person);
            positions.put(person, allCells.get(i));
        }
    }

    public Board getBoard() {
        return board;
    }

    public List<Person> getPeople() {
        return Collections.unmodifiableList(people);
    }

    public CellPosition getPosition(Person person) {
        return positions.get(person);
    }

    public void movePerson(Person person, CellPosition newPosition) {
        if (person == null || newPosition == null) {
            return;
        }
        positions.put(person, newPosition);
    }

    public Set<CellPosition> getOccupiedPositions() {
        return new HashSet<>(positions.values());
    }

    public int getDeadCount() {
        return deadCount;
    }

    public int getTotalPopulation() {
        return totalPopulation;
    }

    public void removePerson(Person person) {
        if (person == null) {
            return;
        }
        if (people.remove(person)) {
            positions.remove(person);
            deadCount++;
        }
    }

    public boolean hasInfectedNeighbor(CellPosition position, Set<CellPosition> infectedPositions) {
        for (CellPosition neighbor : board.getAdjacentPositions(position)) {
            if (infectedPositions.contains(neighbor)) {
                return true;
            }
        }
        return false;
    }
}

