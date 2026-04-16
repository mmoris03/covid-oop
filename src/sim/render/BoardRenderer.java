package sim.render;

public class BoardRenderer extends AbstractBoardRenderer {

    @Override
    protected void writeLine(String line) {
        System.out.println(line);
    }

    @Override
    protected boolean useColors() {
        return true;
    }
}
