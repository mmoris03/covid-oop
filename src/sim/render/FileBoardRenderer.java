package sim.render;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class FileBoardRenderer extends AbstractBoardRenderer {
    private final BufferedWriter writer;

    public FileBoardRenderer(String outputPath) {
        if (outputPath == null || outputPath.trim().isEmpty()) {
            throw new IllegalArgumentException("outputPath cannot be null or empty");
        }
        try {
            this.writer = Files.newBufferedWriter(
                    Path.of(outputPath.trim()),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot open render output file: " + outputPath, e);
        }
    }

    @Override
    protected void writeLine(String line) {
        try {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot write render output", e);
        }
    }

    @Override
    protected boolean useColors() {
        return false;
    }

    public void close() {
        try {
            writer.flush();
            writer.close();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot close render output file", e);
        }
    }
}
