package policies;

import domain.CellPosition;
import domain.Board;
import domain.Person;

import java.util.Set;

public interface MovementPolicy {
    CellPosition chooseNextPosition(Person person, Board board, Set<CellPosition> occupiedPositions);
}


