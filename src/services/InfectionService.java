package services;

import domain.Board;
import domain.CellPosition;
import domain.Person;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class InfectionService {
    public static final double DEFAULT_INFECTION_PROBABILITY = 0.30;

    private final double infectionProbability;
    private final Random random = new Random();

    public InfectionService(double infectionProbability) {
        if (infectionProbability < 0.0 || infectionProbability > 1.0) {
            throw new IllegalArgumentException("infectionProbability must be in [0,1]");
        }
        this.infectionProbability = infectionProbability;
    }

    public void apply(Board board) {
        Set<CellPosition> infectedPositions = new HashSet<>();
        for (Person person : board.getPeople()) {
            if (person.isInfected()) {
                infectedPositions.add(person.getPosition());
            }
        }

        List<Person> toInfect = new ArrayList<>();
        for (Person person : board.getPeople()) {
            if (!person.isSusceptible()) {
                continue;
            }

            if (hasInfectedNeighbor(person.getPosition(), board, infectedPositions)
                    && random.nextDouble() < infectionProbability) {
                toInfect.add(person);
            }
        }

        for (Person person : toInfect) {
            person.infect();
        }
    }

    private boolean hasInfectedNeighbor(CellPosition position, Board board, Set<CellPosition> infectedPositions) {
        for (CellPosition neighbor : board.getAdjacentPositions(position)) {
            if (infectedPositions.contains(neighbor)) {
                return true;
            }
        }
        return false;
    }
}


