package sim.simulation.policy;

import sim.world.CellPosition;
import sim.world.Person;
import sim.world.World;

import java.util.List;
import java.util.Random;
import java.util.Set;

public class RandomMovementPolicy implements MovementPolicy {
    private final Random random;

    public RandomMovementPolicy(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("random cannot be null");
        }
        this.random = random;
    }

    @Override
    public CellPosition chooseNextPosition(Person person, World world, Set<CellPosition> occupiedPositions) {
        CellPosition current = world.getPosition(person);

        List<CellPosition> candidates = world.getBoard().getAvailablePositions(current, occupiedPositions);

        if (candidates.isEmpty()) {
            return current;
        }

        return candidates.get(random.nextInt(candidates.size()));
    }
}


