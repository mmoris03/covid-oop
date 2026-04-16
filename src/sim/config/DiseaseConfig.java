package sim.config;

public final class DiseaseConfig {
    private final String diseaseName;
    private final double infectionProbability;
    private final int recoveryTicks;
    private final double mortalityProbability;

    public DiseaseConfig(
            String diseaseName,
            double infectionProbability,
            int recoveryTicks,
            double mortalityProbability
    ) {
        if (diseaseName == null || diseaseName.trim().isEmpty()) {
            throw new IllegalArgumentException("diseaseName cannot be null or empty");
        }
        if (infectionProbability < 0.0 || infectionProbability > 1.0) {
            throw new IllegalArgumentException("infectionProbability must be in [0,1]");
        }
        if (recoveryTicks < 0) {
            throw new IllegalArgumentException("recoveryTicks must be >= 0");
        }
        if (mortalityProbability < 0.0 || mortalityProbability > 1.0) {
            throw new IllegalArgumentException("mortalityProbability must be in [0,1]");
        }

        this.diseaseName = diseaseName;
        this.infectionProbability = infectionProbability;
        this.recoveryTicks = recoveryTicks;
        this.mortalityProbability = mortalityProbability;
    }


    public String getDiseaseName() {
        return diseaseName;
    }

    public double getInfectionProbability() {
        return infectionProbability;
    }

    public int getRecoveryTicks() {
        return recoveryTicks;
    }

    public double getMortalityProbability() {
        return mortalityProbability;
    }
}

