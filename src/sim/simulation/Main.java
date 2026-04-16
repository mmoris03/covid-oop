package sim.simulation;

import sim.config.JsonConfigLoader;
import sim.config.ProjectConfig;

public class Main {
    public static void main(String[] args) {
        String configPath = args[0].trim();
        ProjectConfig projectConfig = JsonConfigLoader.loadFromPath(configPath);
        Simulation simulation = new Simulation(projectConfig);
        simulation.run();
    }
}



