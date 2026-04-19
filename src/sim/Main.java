package sim;

import sim.config.PropertiesConfigLoader;
import sim.config.SimulationConfig;
import sim.simulation.Simulation;

public class Main {
    public static void main(String[] args) {
        String configPath = args[0];
        SimulationConfig simulationConfig = PropertiesConfigLoader.loadFromPath(configPath);
        Simulation simulation = new Simulation(simulationConfig);
        simulation.run();
    }
}



