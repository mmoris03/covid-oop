package sim.render;

public class TtyRenderer extends AbstractRenderer {

    @Override
    protected void writeLine(String line) {
        System.out.println(line);
    }

    @Override
    protected boolean useColors() {
        return true;
    }
}
