package sim.simulation.phases;

import sim.config.DiseaseConfig;
import sim.world.person.Person;
import sim.world.World;
import sim.util.ArgumentChecks;

import java.util.Random;

public class InfectionPhase {
    private final double infectionProbability;
    private final Random random;

    public InfectionPhase(DiseaseConfig diseaseConfig, Random random) {
        ArgumentChecks.isNotNull(diseaseConfig, "diseaseConfig cannot be null");
        ArgumentChecks.isNotNull(random, "random cannot be null");
        this.infectionProbability = diseaseConfig.getInfectionProbability();
        this.random = random;
    }

    public void apply(World world) {
        for (Person person : world.getSusceptiblePeople()) {
            int infectedNeighbors = world.countInfectedNeighbors(person);
            if (infectedNeighbors == 0) {
                continue;
            }

            // Independent exposure approximation: more infected neighbors -> higher infection probability.
            double effectiveInfectionProbability = 1.0 - Math.pow(1.0 - infectionProbability, infectedNeighbors);
            if (random.nextDouble() < effectiveInfectionProbability) {
                person.infect();
            }
        }
    }
}



