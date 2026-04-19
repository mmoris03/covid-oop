package sim.config;

import sim.util.ArgumentChecks;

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
        ArgumentChecks.isNotNull(diseaseName, "diseaseName cannot be null");
        ArgumentChecks.isFalse(diseaseName.trim().isEmpty(), "diseaseName cannot be empty");
        ArgumentChecks.isTrue(infectionProbability >= 0.0 && infectionProbability <= 1.0,
                "infectionProbability must be in [0,1]");
        ArgumentChecks.isTrue(recoveryTicks >= 0, "recoveryTicks must be >= 0");
        ArgumentChecks.isTrue(mortalityProbability >= 0.0 && mortalityProbability <= 1.0,
                "mortalityProbability must be in [0,1]");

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

