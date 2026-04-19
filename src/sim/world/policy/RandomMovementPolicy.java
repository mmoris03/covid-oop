package sim.world.policy;

import sim.world.person.CellPosition;
import sim.world.person.Person;
import sim.world.World;
import sim.util.ArgumentChecks;

import java.util.List;
import java.util.Random;

public class RandomMovementPolicy implements MovementPolicy {
    private final Random random;

    public RandomMovementPolicy(Random random) {
        ArgumentChecks.isNotNull(random, "random cannot be null");
        this.random = random;
    }

    @Override
    public CellPosition chooseNextPosition(Person person, World world) {
        List<CellPosition> candidates = world.getAvailablePositions(person);

        return candidates.isEmpty()
                ? person.getPosition()
                : candidates.get(random.nextInt(candidates.size()));
    }
}


