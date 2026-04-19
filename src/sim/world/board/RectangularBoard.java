package sim.world.board;

import java.util.*;

import sim.world.person.CellPosition;
import sim.util.ArgumentChecks;

public final class RectangularBoard implements Board {
    private final int width;
    private final int height;
    private final List<CellPosition> cells;

    public RectangularBoard(int width, int height) {
        ArgumentChecks.isTrue(width > 0, "boardWidth must be > 0");
        ArgumentChecks.isTrue(height > 0, "boardHeight must be > 0");
        this.width = width;
        this.height = height;
        this.cells = buildCells();
    }

    @Override
    public String getBoardInfo() {
        return String.format("rectangle[%d, %d]", width, height);
    }


    @Override
    public int getCapacity() {
        return width * height;
    }

    @Override
    public List<CellPosition> getAllCells() {
        return List.copyOf(cells);
    }

    @Override
    public List<CellPosition> getAvailablePositions(CellPosition current, Set<CellPosition> occupiedPositions) {
        List<CellPosition> available = new ArrayList<>();

        for (CellPosition neighbor : getAdjacentPositions(current)) {
            // if adjacent cell is free, it is available for movement
            if (!occupiedPositions.contains(neighbor)) {
                available.add(neighbor);
            }
        }

        return available;
    }

    @Override
    public Set<CellPosition> getAdjacentPositions(CellPosition position) {
        Set<CellPosition> neighbors = new HashSet<>();

        for (int rowDelta = -1; rowDelta <= 1; rowDelta++) {
            for (int colDelta = -1; colDelta <= 1; colDelta++) {
                if (rowDelta == 0 && colDelta == 0) {
                    continue;
                }

                CellPosition candidate = new CellPosition(
                        position.getRow() + rowDelta,
                        position.getCol() + colDelta
                );

                if (isInside(candidate)) {
                    neighbors.add(candidate);
                }
            }
        }

        return neighbors;
    }

    private boolean isInside(CellPosition position) {
        return position.getRow() >= 0 && position.getRow() < height
                && position.getCol() >= 0 && position.getCol() < width;
    }

    @Override
    public void print(Map<CellPosition, String> cellToGlyph) {
        StringBuilder rowSymbols = new StringBuilder();

        for (CellPosition position : this.cells) {
            if (position.getCol() > 0) {
                rowSymbols.append(' ');
            }

            rowSymbols.append(cellToGlyph.getOrDefault(position, "."));

            if (position.getCol() == width - 1) {
                System.out.println(rowSymbols);
                rowSymbols = new StringBuilder();
            }
        }
    }

    private List<CellPosition> buildCells() {
        List<CellPosition> cells = new ArrayList<>(width * height);
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                cells.add(new CellPosition(row, col));
            }
        }
        return cells;
    }
}

