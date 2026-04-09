package policies;

import domain.CellPosition;
import domain.Board;
import domain.Person;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class RandomMovementPolicy implements MovementPolicy {
    private final Random random = new Random();

    @Override
    public CellPosition chooseNextPosition(Person person, Board board, Set<CellPosition> occupiedPositions) {
        List<CellPosition> candidates = new ArrayList<>();
        CellPosition current = person.getPosition();

        if (!occupiedPositions.contains(current)) {
            candidates.add(current);
        }

        for (CellPosition neighbor : board.getAdjacentPositions(current)) {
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


