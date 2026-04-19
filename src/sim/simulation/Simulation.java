package sim.simulation;

import sim.config.DiseaseConfig;
import sim.config.SimulationConfig;
import sim.config.WorldConfig;
import sim.render.TtyRenderer;
import sim.render.FileRenderer;
import sim.render.Renderer;
import sim.world.policy.MovementPolicy;
import sim.world.policy.RandomMovementPolicy;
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

    public Simulation(SimulationConfig simulationConfig) {
        WorldConfig worldConfig = simulationConfig.worldConfig();
        DiseaseConfig diseaseConfig = simulationConfig.diseaseConfig();
        this.diseaseName = diseaseConfig.getDiseaseName();

        Random random = new Random(simulationConfig.randomSeed());

        this.world = new World(worldConfig, random);
        this.totalTicks = simulationConfig.totalTicks();
        MovementPolicy movementPolicy = createMovementPolicy(simulationConfig.movementPolicy(), random);
        this.movementPhase = new MovementPhase(movementPolicy, random);
        this.infectionPhase = new InfectionPhase(diseaseConfig, random);
        this.diseaseProgressionPhase = new DiseaseProgressionPhase(diseaseConfig, random);
        this.renderer = createRenderer();
    }

    private static MovementPolicy createMovementPolicy(String policyType, Random random) {
        return switch (policyType) {
            case "random" -> new RandomMovementPolicy(random);
            default -> throw new IllegalArgumentException("Unsupported movement policy: " + policyType);
        };
    }

    private void tick() {
        movementPhase.apply(world);
        infectionPhase.apply(world);
        diseaseProgressionPhase.apply(world);
    }

    public void run() {
        renderer.renderHeader(diseaseName, world, totalTicks);
        renderer.render(world, 0);
        for (int tick = 1; tick <= totalTicks; tick++) {
            tick();
            renderer.render(world, tick);
        }
    }

    private Renderer createRenderer() {
        return isInteractiveTty()
                ? new TtyRenderer()
                : new FileRenderer();
    }

    private boolean isInteractiveTty() {
        return System.console() != null;
    }
}
