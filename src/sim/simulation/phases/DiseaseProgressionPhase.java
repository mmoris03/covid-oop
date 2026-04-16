package sim.simulation.phases;

import sim.config.DiseaseConfig;
import sim.world.Person;
import sim.world.World;

import java.util.ArrayList;
import java.util.Random;

public class DiseaseProgressionPhase {
    private final int recoveryTicks;
    private final double mortalityProbability;
    private final Random random;

    public DiseaseProgressionPhase(DiseaseConfig diseaseConfig, Random random) {
        if (diseaseConfig == null) {
            throw new IllegalArgumentException("diseaseConfig cannot be null");
        }
        if (random == null) {
            throw new IllegalArgumentException("random cannot be null");
        }
        this.recoveryTicks = diseaseConfig.getRecoveryTicks();
        this.mortalityProbability = diseaseConfig.getMortalityProbability();
        this.random = random;
    }

    public void apply(World world) {
        for (Person person : new ArrayList<>(world.getPeople())) {
            if (!person.isInfected()) {
                continue;
            }

            person.advanceInfectionTime();
            if (!person.canResolveInfection(recoveryTicks)) {
                continue;
            }

            if (random.nextDouble() < mortalityProbability) {
                person.die();
                world.removePerson(person);
            } else {
                person.recover();
            }
        }
    }
}



