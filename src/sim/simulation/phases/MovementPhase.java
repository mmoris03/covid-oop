package sim.simulation.phases;

import sim.world.policy.MovementPolicy;
import sim.world.person.Person;
import sim.world.World;
import sim.util.ArgumentChecks;

import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MovementPhase {
    private final MovementPolicy movementPolicy;
    private final Random random;

    public MovementPhase(MovementPolicy movementPolicy, Random random) {
        ArgumentChecks.isNotNull(movementPolicy, "movementPolicy cannot be null");
        ArgumentChecks.isNotNull(random, "random cannot be null");
        this.movementPolicy = movementPolicy;
        this.random = random;
    }

    public void apply(World world) {
        List<Person> orderedPeople = world.getPeopleOnBoard();
        Collections.shuffle(orderedPeople, random);

        for (Person person : orderedPeople) {
            world.move(person, movementPolicy);
        }
    }
}



