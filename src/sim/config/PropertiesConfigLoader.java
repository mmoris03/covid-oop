package sim.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import sim.util.ArgumentChecks;

public final class PropertiesConfigLoader {
    private PropertiesConfigLoader() {
    }

    public static SimulationConfig loadFromPath(String propertiesPath) {
        ArgumentChecks.isNotNull(propertiesPath, "propertiesPath cannot be null");
        ArgumentChecks.isFalse(propertiesPath.trim().isEmpty(), "propertiesPath cannot be empty");

        Properties properties = readProperties(propertiesPath.trim());

        int totalTicks = requireInt(properties, "simulation.totalTicks");
        long randomSeed = requireLong(properties, "simulation.randomSeed");
        String movementPolicy = requireText(properties, "simulation.movementPolicy");

        DiseaseConfig diseaseConfig = new DiseaseConfig(
                requireText(properties, "disease.name"),
                requireDouble(properties, "disease.infectionProbability"),
                requireInt(properties, "disease.recoveryTicks"),
                requireDouble(properties, "disease.mortalityProbability")
        );

        WorldConfig worldConfig = new WorldConfig(
                requireText(properties, "world.boardDimensions"),
                requireInt(properties, "world.population"),
                requireInt(properties, "world.initialInfectedCount")
        );

        return new SimulationConfig(totalTicks, randomSeed, movementPolicy, diseaseConfig, worldConfig);
    }

    private static Properties readProperties(String propertiesPath) {
        Properties properties = new Properties();
        try (InputStream inputStream = Files.newInputStream(Path.of(propertiesPath))) {
            properties.load(inputStream);
            return properties;
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot load properties config from: " + propertiesPath, e);
        }
    }

    private static String requireText(Properties properties, String key) {
        String value = properties.getProperty(key);
        ArgumentChecks.isNotNull(value, "Missing string property: " + key);
        ArgumentChecks.isFalse(value.trim().isEmpty(), "String property cannot be empty: " + key);
        return value.trim();
    }

    private static int requireInt(Properties properties, String key) {
        String value = requireText(properties, key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Property must be integer: " + key, e);
        }
    }

    private static double requireDouble(Properties properties, String key) {
        String value = requireText(properties, key);
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Property must be decimal: " + key, e);
        }
    }

    private static long requireLong(Properties properties, String key) {
        String value = requireText(properties, key);
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Property must be long: " + key, e);
        }
    }
}


