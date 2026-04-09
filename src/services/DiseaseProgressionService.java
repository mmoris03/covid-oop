package services;

import domain.Person;
import domain.Board;

public class DiseaseProgressionService {
    public static final int DEFAULT_RECOVERY_TICKS = 50;

    private final int recoveryTicks;


    public DiseaseProgressionService(int recoveryTicks) {
        if (recoveryTicks < 0) {
            throw new IllegalArgumentException("recoveryTicks must be >= 0");
        }
        this.recoveryTicks = recoveryTicks;
    }

    public void apply(Board board) {
        for (Person person : board.getPeople()) {
            person.progressDisease(recoveryTicks);
        }
    }
}


