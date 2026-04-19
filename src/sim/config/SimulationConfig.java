package sim.config;

import sim.util.ArgumentChecks;

public record SimulationConfig(
        int totalTicks,
        long randomSeed,
        String movementPolicy,
        DiseaseConfig diseaseConfig,
        WorldConfig worldConfig
) {
    public SimulationConfig {
        ArgumentChecks.isTrue(totalTicks >= 0, "totalTicks must be >= 0");
        ArgumentChecks.isNotNull(diseaseConfig, "diseaseConfig cannot be null");
        ArgumentChecks.isNotNull(worldConfig, "worldConfig cannot be null");
        ArgumentChecks.isNotNull(movementPolicy, "movementPolicy cannot be null");
        ArgumentChecks.isFalse(movementPolicy.trim().isEmpty(), "movementPolicy cannot be empty");
        movementPolicy = movementPolicy.trim().toLowerCase();
    }
}

