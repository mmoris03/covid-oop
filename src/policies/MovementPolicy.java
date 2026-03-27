package policies;

import domain.CellPosition;
import domain.Person;
import domain.World;

import java.util.Set;

public interface MovementPolicy {
    CellPosition chooseNextPosition(Person person, World world, Set<CellPosition> occupiedPositions);
}


