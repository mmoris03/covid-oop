package app;

import domain.Board;
import domain.CellPosition;
import domain.Person;
import domain.World;
import policies.MovementPolicy;
import policies.RandomMovementPolicy;
import services.DiseaseProgressionService;
import services.InfectionService;
import services.MovementService;
import ui.BoardRenderer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        int boardSide = 20;
        int population = 90;
        int totalTicks = 60;

        Random random = new Random();
        Board board = new Board(boardSide, boardSide);
        List<Person> people = createPopulation(board, population, random);
        World world = new World(board, people);

        MovementPolicy movementPolicy = new RandomMovementPolicy(random);
        MovementService movementService = new MovementService(movementPolicy, random);
        InfectionService infectionService = new InfectionService(0.30, random);
        DiseaseProgressionService diseaseProgressionService = new DiseaseProgressionService(50);
        Simulation sim = new Simulation(world, movementService, infectionService, diseaseProgressionService);
        BoardRenderer renderer = new BoardRenderer();

        renderer.render(world, 0);
        for (int tick = 1; tick <= totalTicks; tick++) {
            sim.tick();
            renderer.render(world, tick);
        }
    }

    private static List<Person> createPopulation(Board board, int population, Random random) {
        int totalCells = board.getWidth() * board.getHeight();
        if (population > totalCells) {
            throw new IllegalArgumentException("Population cannot exceed board capacity");
        }

        List<CellPosition> allCells = new ArrayList<>();
        for (int row = 0; row < board.getHeight(); row++) {
            for (int col = 0; col < board.getWidth(); col++) {
                allCells.add(new CellPosition(row, col));
            }
        }
        Collections.shuffle(allCells, random);

        List<Person> people = new ArrayList<>();
        for (int i = 0; i < population; i++) {
            Person.State state = (i == 0) ? Person.State.INFECTED : Person.State.SUSCEPTIBLE;
            people.add(new Person(i, allCells.get(i), state));
        }

        return people;
    }
}
