package sim.world.board;

import sim.world.person.CellPosition;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface Board {

    String getBoardInfo();

    int getCapacity();

    List<CellPosition> getAllCells();

    Set<CellPosition> getAdjacentPositions(CellPosition position);

    List<CellPosition> getAvailablePositions(CellPosition position, Set<CellPosition> occupiedPositions);

    void print(Map<CellPosition, String> cellToGlyph);
}