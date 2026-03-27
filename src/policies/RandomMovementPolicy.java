package policies;

import domain.CellPosition;
import domain.Person;
import domain.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class RandomMovementPolicy implements MovementPolicy {
    private final Random random;

    public RandomMovementPolicy(Random random) {
        this.random = random;
    }

    @Override
    public CellPosition chooseNextPosition(Person person, World world, Set<CellPosition> occupiedPositions) {
        List<CellPosition> candidates = new ArrayList<>();
        CellPosition current = person.getPosition();

        if (!occupiedPositions.contains(current)) {
            candidates.add(current);
        }

        for (CellPosition neighbor : world.getBoard().getAdjacentPositions(current)) {
            if (!occupiedPositions.contains(neighbor)) {
                candidates.add(neighbor);
            }
        }

        if (candidates.isEmpty()) {
            return current;
        }

        return candidates.get(random.nextInt(candidates.size()));
    }
}


