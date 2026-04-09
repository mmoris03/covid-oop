package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Board {
    public static final int DEFAULT_WIDTH = 20;
    public static final int DEFAULT_HEIGHT = 20;
    public static final int DEFAULT_POPULATION_SIZE = 90;
    public static final int DEFAULT_INITIAL_INFECTED_COUNT = 1;

    private int width;
    private int height;
    private int populationSize;
    private int initialInfectedCount;
    
    private List<Person> people = new ArrayList<>();


    public Board(int width, int height, int populationSize, int initialInfectedCount) {
        setPopulationSize(populationSize);
        setInitialInfectedCount(initialInfectedCount);
        setWidth(width);
        setHeight(height);

        initializePeople();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public List<Person> getPeople() {
        return people;
    }

    private void setWidth(int width) {
        if (width <= 0) {
            throw new IllegalArgumentException("boardWidth must be > 0");
        }
        this.width = width;
    }

    private void setHeight(int height) {
        if (height <= 0) {
            throw new IllegalArgumentException("boardHeight must be > 0");
        }
        this.height = height;
    }

    private void setPopulationSize(int populationSize) {
        if (populationSize <= 0) {
            throw new IllegalArgumentException("population must be > 0");
        }
        if (initialInfectedCount > 0 && initialInfectedCount > populationSize) {
            throw new IllegalArgumentException("population cannot be lower than initialInfectedCount");
        }
        this.populationSize = populationSize;
    }

    private void setInitialInfectedCount(int initialInfectedCount) {
        if (initialInfectedCount < 0) {
            throw new IllegalArgumentException("initialInfectedCount must be >= 0");
        }
        if (populationSize > 0 && initialInfectedCount > populationSize) {
            throw new IllegalArgumentException("initialInfectedCount must be <= population");
        }
        this.initialInfectedCount = initialInfectedCount;
    }

    private void initializePeople() {
        int totalCells = width * height;
        if (populationSize > totalCells) {
            throw new IllegalArgumentException("Population cannot exceed board capacity");
        }

        List<CellPosition> allCells = new ArrayList<>();
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                allCells.add(new CellPosition(row, col));
            }
        }
        Collections.shuffle(allCells);

        List<Person> initializedPeople = new ArrayList<>();
        for (int i = 0; i < populationSize; i++) {
            Person.State state = (i < initialInfectedCount) ? Person.State.INFECTED : Person.State.SUSCEPTIBLE;
            initializedPeople.add(new Person(allCells.get(i), state));
        }

        this.people = initializedPeople;
    }

    public boolean isInside(CellPosition position) {
        return position.getRow() >= 0 && position.getRow() < height
                && position.getCol() >= 0 && position.getCol() < width;
    }

    public List<CellPosition> getAdjacentPositions(CellPosition position) {
        List<CellPosition> neighbors = new ArrayList<>();

        for (int rowDelta = -1; rowDelta <= 1; rowDelta++) {
            for (int colDelta = -1; colDelta <= 1; colDelta++) {
                if (rowDelta == 0 && colDelta == 0) {
                    continue;
                }

                CellPosition candidate = new CellPosition(
                        position.getRow() + rowDelta,
                        position.getCol() + colDelta
                );

                if (isInside(candidate)) {
                    neighbors.add(candidate);
                }
            }
        }

        return neighbors;
    }
}


