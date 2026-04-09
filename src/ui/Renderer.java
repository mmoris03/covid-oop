package ui;

import domain.Board;

public interface Renderer {
    void render(Board board, int tick);
}

