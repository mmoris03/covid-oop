package sim.render;

public class FileRenderer extends AbstractRenderer {
    public FileRenderer() {
    }

    @Override
    protected void writeLine(String line) {
        System.out.println(line);
        System.out.flush();
    }

    @Override
    protected boolean useColors() {
        return false;
    }
}
