package sim.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class JsonConfigLoader {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private JsonConfigLoader() {
    }

    public static ProjectConfig loadFromPath(String jsonPath) {
        if (jsonPath == null || jsonPath.trim().isEmpty()) {
            throw new IllegalArgumentException("jsonPath cannot be null or empty");
        }

        JsonNode root = readJson(jsonPath.trim());
        JsonNode diseaseObject = requireObject(root, "disease");
        JsonNode worldObject = requireObject(root, "world");
        JsonNode simulationObject = requireObject(root, "simulation");
        JsonNode renderObject = requireObject(root, "render");

        DiseaseConfig diseaseConfig = new DiseaseConfig(
                requireText(diseaseObject, "name"),
                requireDouble(diseaseObject, "infectionProbability"),
                requireInt(diseaseObject, "recoveryTicks"),
                requireDouble(diseaseObject, "mortalityProbability")
        );

        WorldConfig worldConfig = new WorldConfig(
                requireInt(worldObject, "boardWidth"),
                requireInt(worldObject, "boardHeight"),
                requireInt(worldObject, "population"),
                requireInt(worldObject, "initialInfectedCount")
        );

        SimulationConfig simulationConfig = new SimulationConfig(
                requireInt(simulationObject, "totalTicks"),
                requireLong(simulationObject, "randomSeed")
        );

        RenderConfig renderConfig = new RenderConfig(
                requireText(renderObject, "type"),
                requireOptionalText(renderObject, "outputPath")
        );

        return new ProjectConfig(diseaseConfig, worldConfig, simulationConfig, renderConfig);
    }

    private static JsonNode readJson(String jsonPath) {
        try {
            byte[] content = Files.readAllBytes(Path.of(jsonPath));
            return OBJECT_MAPPER.readTree(content);
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot load JSON config from: " + jsonPath, e);
        }
    }

    private static JsonNode requireObject(JsonNode parent, String key) {
        JsonNode node = parent.get(key);
        if (node == null || !node.isObject()) {
            throw new IllegalArgumentException("Missing JSON object: " + key);
        }
        return node;
    }

    private static String requireText(JsonNode objectNode, String key) {
        JsonNode node = objectNode.get(key);
        if (node == null || !node.isTextual()) {
            throw new IllegalArgumentException("Missing string field: " + key);
        }
        return node.asText().trim();
    }

    private static String requireOptionalText(JsonNode objectNode, String key) {
        JsonNode node = objectNode.get(key);
        if (node == null || node.isNull()) {
            return "";
        }
        if (!node.isTextual()) {
            throw new IllegalArgumentException("Field must be string or null: " + key);
        }
        return node.asText().trim();
    }

    private static int requireInt(JsonNode objectNode, String key) {
        JsonNode node = objectNode.get(key);
        if (node == null || !node.canConvertToInt()) {
            throw new IllegalArgumentException("Missing integer field: " + key);
        }
        return node.asInt();
    }

    private static double requireDouble(JsonNode objectNode, String key) {
        JsonNode node = objectNode.get(key);
        if (node == null || !node.isNumber()) {
            throw new IllegalArgumentException("Missing decimal field: " + key);
        }
        return node.asDouble();
    }

    private static long requireLong(JsonNode objectNode, String key) {
        JsonNode node = objectNode.get(key);
        if (node == null || !node.canConvertToLong()) {
            throw new IllegalArgumentException("Missing long field: " + key);
        }
        return node.asLong();
    }
}


