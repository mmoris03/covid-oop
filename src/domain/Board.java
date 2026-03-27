package domain;

import java.util.ArrayList;
import java.util.List;

public class Board {
    private final int width;
    private final int height;

    public Board(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Board dimensions must be greater than 0");
        }
        this.width = width;
        this.height = height;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isInside(CellPosition position) {
        return position.getRow() >= 0 && position.getRow() < height
                && position.getCol() >= 0 && position.getCol() < width;
    }

    public List<CellPosition> getAdjacentPositions(CellPosition position) {
        List<CellPosition> neighbors = new ArrayList<>();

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
}


