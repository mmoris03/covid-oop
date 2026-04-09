package app;

public class Main {
    public static void main(String[] args) {
        Simulation simulation = Simulation.builder()
                // .setBoardWidth(20)
                // .setBoardHeight(20)
                // .setPopulation(90)
                // .setInitialInfectedCount(1)
                // .setInfectionProbability(0.30)
                // .setRecoveryTicks(50)
                // .setTotalTicks(60)
                .build();
        simulation.run();
    }
}
