package sim.config;

public final class RenderConfig {
    public enum Type {
        TERMINAL,
        FILE
    }

    private final Type type;
    private final String outputPath;

    public RenderConfig(String type, String outputPath) {
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("render.type cannot be null or empty");
        }

        String normalizedType = type.trim().toUpperCase();
        try {
            this.type = Type.valueOf(normalizedType);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("render.type must be TERMINAL or FILE");
        }

        if (this.type == Type.FILE && (outputPath == null || outputPath.trim().isEmpty())) {
            throw new IllegalArgumentException("render.outputPath must be configured when render.type is FILE");
        }

        this.outputPath = (outputPath == null) ? "" : outputPath.trim();
    }

    public Type getType() {
        return type;
    }

    public String getOutputPath() {
        return outputPath;
    }
}


