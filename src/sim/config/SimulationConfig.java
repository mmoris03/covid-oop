package sim.config;

public final class SimulationConfig {
    private final int totalTicks;
    private final long randomSeed;

    public SimulationConfig(int totalTicks, long randomSeed) {
        if (totalTicks < 0) {
            throw new IllegalArgumentException("totalTicks must be >= 0");
        }
        this.totalTicks = totalTicks;
        this.randomSeed = randomSeed;
    }


    public int getTotalTicks() {
        return totalTicks;
    }

    public long getRandomSeed() {
        return randomSeed;
    }
}


