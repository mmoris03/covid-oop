package sim.config;

public final class ProjectConfig {
    private final DiseaseConfig diseaseConfig;
    private final WorldConfig worldConfig;
    private final SimulationConfig simulationConfig;
    private final RenderConfig renderConfig;

    public ProjectConfig(
            DiseaseConfig diseaseConfig,
            WorldConfig worldConfig,
            SimulationConfig simulationConfig,
            RenderConfig renderConfig
    ) {
        if (diseaseConfig == null) {
            throw new IllegalArgumentException("diseaseConfig cannot be null");
        }
        if (worldConfig == null) {
            throw new IllegalArgumentException("worldConfig cannot be null");
        }
        if (simulationConfig == null) {
            throw new IllegalArgumentException("simulationConfig cannot be null");
        }
        if (renderConfig == null) {
            throw new IllegalArgumentException("renderConfig cannot be null");
        }
        this.diseaseConfig = diseaseConfig;
        this.worldConfig = worldConfig;
        this.simulationConfig = simulationConfig;
        this.renderConfig = renderConfig;
    }

    public DiseaseConfig getDiseaseConfig() {
        return diseaseConfig;
    }

    public WorldConfig getWorldConfig() {
        return worldConfig;
    }

    public SimulationConfig getSimulationConfig() {
        return simulationConfig;
    }

    public RenderConfig getRenderConfig() {
        return renderConfig;
    }
}

