package sim.config;

public final class WorldConfig {
    private final int boardWidth;
    private final int boardHeight;
    private final int population;
    private final int initialInfectedCount;

    public WorldConfig(int boardWidth, int boardHeight, int population, int initialInfectedCount) {
        if (boardWidth <= 0) {
            throw new IllegalArgumentException("boardWidth must be > 0");
        }
        if (boardHeight <= 0) {
            throw new IllegalArgumentException("boardHeight must be > 0");
        }
        if (population <= 0) {
            throw new IllegalArgumentException("population must be > 0");
        }
        if (initialInfectedCount < 0) {
            throw new IllegalArgumentException("initialInfectedCount must be >= 0");
        }
        if (initialInfectedCount > population) {
            throw new IllegalArgumentException("initialInfectedCount must be <= population");
        }
        if (population > boardWidth * boardHeight) {
            throw new IllegalArgumentException("population cannot exceed board capacity");
        }

        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;
        this.population = population;
        this.initialInfectedCount = initialInfectedCount;
    }

    public int getBoardWidth() {
        return boardWidth;
    }

    public int getBoardHeight() {
        return boardHeight;
    }

    public int getPopulation() {
        return population;
    }

    public int getInitialInfectedCount() {
        return initialInfectedCount;
    }
}

