package sim.world;

import sim.config.WorldConfig;
import sim.world.person.CellPosition;
import sim.world.person.Person;
import sim.world.person.PersonState;
import sim.world.board.Board;
import sim.world.board.RectangularBoard;
import sim.world.policy.MovementPolicy;
import sim.util.ArgumentChecks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class World {
    private final Board board;
    private final int totalPopulation;

    private final List<Person> people;

    public World(WorldConfig worldConfig, Random random) {
        ArgumentChecks.isNotNull(worldConfig, "worldConfig cannot be null");
        ArgumentChecks.isNotNull(random, "random cannot be null");

        this.board = createBoard(worldConfig);
        this.totalPopulation = worldConfig.getPopulation();
        this.people = new ArrayList<>();

        initialize(worldConfig, random);
    }

    private static Board createBoard(WorldConfig worldConfig) {
        return switch (worldConfig.getBoardShape()) {
            case SQUARE -> new RectangularBoard(
                    worldConfig.getBoardArgument(0),
                    worldConfig.getBoardArgument(0)
            );
            case RECTANGLE -> new RectangularBoard(
                    worldConfig.getBoardArgument(0),
                    worldConfig.getBoardArgument(1)
            );
        };
    }

    private void initialize(WorldConfig worldConfig, Random random) {
        ArgumentChecks.isFalse(worldConfig.getPopulation() > board.getCapacity(),
                "population cannot exceed board capacity");

        List<CellPosition> allCells = new ArrayList<>(board.getAllCells());
        Collections.shuffle(allCells, random);

        for (int i = 0; i < worldConfig.getPopulation(); i++) {
            PersonState state = (i < worldConfig.getInitialInfectedCount())
                    ? PersonState.INFECTED
                    : PersonState.SUSCEPTIBLE;
            CellPosition initialPosition = allCells.get(i);
            Person person = new Person(state, initialPosition);
            people.add(person);
        }
    }

    public Board getBoard() {
        return board;
    }

    public int getTotalPopulation() {
        return totalPopulation;
    }

    public List<Person> getPeople() {
        return new ArrayList<>(people);
    }

    public List<Person> getPeopleOnBoard() {
        List<Person> peopleOnBoard = new ArrayList<>();
        for (Person person : people) {
            if (person.getState() != PersonState.DEAD) {
                peopleOnBoard.add(person);
            }
        }
        return peopleOnBoard;
    }

    public List<CellPosition> getAvailablePositions(Person person) {
        return board.getAvailablePositions(person.getPosition(), getOccupiedPositions());
    }

    public Set<CellPosition> getOccupiedPositions() {
        Set<CellPosition> occupied = new HashSet<>();
        for (Person person : people) {
            if (person.getState() == PersonState.DEAD) {
                continue;
            }
            occupied.add(person.getPosition());
        }
        return occupied;
    }

    public List<Person> getInfectedPeople() {
        return findPeopleInState(PersonState.INFECTED);
    }

    public List<Person> getSusceptiblePeople() {
        return findPeopleInState(PersonState.SUSCEPTIBLE);
    }

    private List<Person> findPeopleInState(PersonState state) {
        ArgumentChecks.isNotNull(state, "state cannot be null");
        List<Person> filteredPeople = new ArrayList<>();
        for (Person person : people) {
            if (person.getState() == state) {
                filteredPeople.add(person);
            }
        }
        return filteredPeople;
    }

    public int countPeopleInState(PersonState state) {
        ArgumentChecks.isNotNull(state, "state cannot be null");
        int count = 0;
        for (Person person : people) {
            if (person.getState() == state) {
                count++;
            }
        }
        return count;
    }

    public int countInfectedNeighbors(Person person) {
        ArgumentChecks.isNotNull(person, "person cannot be null");
        int count = 0;
        Set<CellPosition> neighbors = board.getAdjacentPositions(person.getPosition());
        for (Person infectedPerson : getInfectedPeople()) {
            if (neighbors.contains(infectedPerson.getPosition())) {
                count++;
            }
        }
        return count;
    }

    public void move(Person person, MovementPolicy movementPolicy) {
        ArgumentChecks.isNotNull(person, "person cannot be null");
        ArgumentChecks.isNotNull(movementPolicy, "movementPolicy cannot be null");

        person.moveTo(movementPolicy.chooseNextPosition(person, this));
    }
}

