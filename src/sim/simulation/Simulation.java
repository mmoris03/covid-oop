package sim.simulation;

import sim.config.DiseaseConfig;
import sim.config.ProjectConfig;
import sim.config.RenderConfig;
import sim.config.SimulationConfig;
import sim.config.WorldConfig;
import sim.render.BoardRenderer;
import sim.render.FileBoardRenderer;
import sim.render.Renderer;
import sim.simulation.policy.MovementPolicy;
import sim.simulation.policy.RandomMovementPolicy;
import sim.simulation.phases.DiseaseProgressionPhase;
import sim.simulation.phases.InfectionPhase;
import sim.simulation.phases.MovementPhase;
import sim.world.World;

import java.util.Random;

public final class Simulation {
    private final String diseaseName;
    private final World world;
    private final int totalTicks;
    private final MovementPhase movementPhase;
    private final InfectionPhase infectionPhase;
    private final DiseaseProgressionPhase diseaseProgressionPhase;
    private final Renderer renderer;

    public Simulation(ProjectConfig projectConfig) {
        if (projectConfig == null) {
            throw new IllegalArgumentException("projectConfig cannot be null");
        }

        SimulationConfig simulationConfig = projectConfig.getSimulationConfig();
        WorldConfig worldConfig = projectConfig.getWorldConfig();
        DiseaseConfig diseaseConfig = projectConfig.getDiseaseConfig();
        RenderConfig renderConfig = projectConfig.getRenderConfig();
        this.diseaseName = diseaseConfig.getDiseaseName();

        Random random = new Random(simulationConfig.getRandomSeed());

        this.world = new World(worldConfig, random);
        this.totalTicks = simulationConfig.getTotalTicks();
        MovementPolicy movementPolicy = new RandomMovementPolicy(random);
        this.movementPhase = new MovementPhase(movementPolicy, random);
        this.infectionPhase = new InfectionPhase(diseaseConfig, random);
        this.diseaseProgressionPhase = new DiseaseProgressionPhase(diseaseConfig, random);
        this.renderer = createRenderer(renderConfig);
    }

    private void tick() {
        movementPhase.apply(world);
        infectionPhase.apply(world);
        diseaseProgressionPhase.apply(world);
    }

    public void run() {
        renderer.renderHeader(diseaseName, world, totalTicks);
        try {
            renderer.render(world, 0);
            for (int tick = 1; tick <= totalTicks; tick++) {
                tick();
                renderer.render(world, tick);
            }
        } finally {
            closeRenderer();
        }
    }

    private Renderer createRenderer(RenderConfig renderConfig) {
        if (renderConfig.getType() == RenderConfig.Type.FILE) {
            return new FileBoardRenderer(renderConfig.getOutputPath());
        }
        return new BoardRenderer();
    }

    private void closeRenderer() {
        if (renderer instanceof FileBoardRenderer fileBoardRenderer) {
            fileBoardRenderer.close();
        }
    }
}
