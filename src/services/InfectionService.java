package services;

import domain.Board;
import domain.CellPosition;
import domain.Person;
import domain.World;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class InfectionService {
    private final double infectionProbability;
    private final Random random;

    public InfectionService(double infectionProbability, Random random) {
        this.infectionProbability = infectionProbability;
        this.random = random;
    }

    public void apply(World world) {
        Set<CellPosition> infectedPositions = new HashSet<>();
        for (Person person : world.getPeople()) {
            if (person.isInfected()) {
                infectedPositions.add(person.getPosition());
            }
        }

        List<Person> toInfect = new ArrayList<>();
        for (Person person : world.getPeople()) {
            if (!person.isSusceptible()) {
                continue;
            }

            if (hasInfectedNeighbor(person.getPosition(), world.getBoard(), infectedPositions)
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


