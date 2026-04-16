package sim.simulation.phases;

import sim.config.DiseaseConfig;
import sim.world.CellPosition;
import sim.world.Person;
import sim.world.World;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class InfectionPhase {
    private final double infectionProbability;
    private final Random random;

    public InfectionPhase(DiseaseConfig diseaseConfig, Random random) {
        if (diseaseConfig == null) {
            throw new IllegalArgumentException("diseaseConfig cannot be null");
        }
        if (random == null) {
            throw new IllegalArgumentException("random cannot be null");
        }
        this.infectionProbability = diseaseConfig.getInfectionProbability();
        this.random = random;
    }

    public void apply(World world) {
        Set<CellPosition> infectedPositions = new HashSet<>();
        for (Person person : world.getPeople()) {
            if (person.isInfected()) {
                infectedPositions.add(world.getPosition(person));
            }
        }

        List<Person> toInfect = new ArrayList<>();
        for (Person person : world.getPeople()) {
            if (!person.isSusceptible()) {
                continue;
            }

            if (hasInfectedNeighbor(world.getPosition(person), world, infectedPositions)
                    && random.nextDouble() < infectionProbability) {
                toInfect.add(person);
            }
        }

        for (Person person : toInfect) {
            person.infect();
        }
    }

    private boolean hasInfectedNeighbor(CellPosition position, World world, Set<CellPosition> infectedPositions) {
        return world.hasInfectedNeighbor(position, infectedPositions);
    }
}



