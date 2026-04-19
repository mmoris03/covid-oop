package sim.simulation.phases;

import sim.config.DiseaseConfig;
import sim.world.person.Person;
import sim.world.World;
import sim.util.ArgumentChecks;

import java.util.Random;

public class DiseaseProgressionPhase {
    private final int recoveryTicks;
    private final double mortalityProbability;
    private final Random random;

    public DiseaseProgressionPhase(DiseaseConfig diseaseConfig, Random random) {
        ArgumentChecks.isNotNull(diseaseConfig, "diseaseConfig cannot be null");
        ArgumentChecks.isNotNull(random, "random cannot be null");
        this.recoveryTicks = diseaseConfig.getRecoveryTicks();
        this.mortalityProbability = diseaseConfig.getMortalityProbability();
        this.random = random;
    }

    public void apply(World world) {
        for (Person person : world.getInfectedPeople()) {
            person.advanceInfectionTime();
            if (person.hasReachedInfectionOutcomeTime(recoveryTicks)) decideOutcome(person);
        }
    }

    private void decideOutcome(Person person) {
        if (random.nextDouble() < mortalityProbability) {
            person.die();
        } else {
            person.recover();
        }
    }
}



