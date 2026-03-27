package services;

import domain.Person;
import domain.World;

public class DiseaseProgressionService {
    private final int recoveryTicks;

    public DiseaseProgressionService(int recoveryTicks) {
        this.recoveryTicks = recoveryTicks;
    }

    public void apply(World world) {
        for (Person person : world.getPeople()) {
            person.progressDisease(recoveryTicks);
        }
    }
}


