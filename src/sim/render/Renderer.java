package sim.render;

import sim.world.World;

public interface Renderer {
    void renderHeader(String diseaseName, World world, int totalTicks);

    void render(World world, int tick);
}

