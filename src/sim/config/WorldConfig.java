package sim.config;

import java.util.ArrayList;
import java.util.List;

import sim.util.ArgumentChecks;

public final class WorldConfig {
    public enum BoardShape {
        SQUARE,
        RECTANGLE
    }

    private final BoardShape boardShape;
    private final List<Integer> boardArguments;
    private final int population;
    private final int initialInfectedCount;

    public WorldConfig(
            String boardDimensions,
            int population,
            int initialInfectedCount
    ) {
        ArgumentChecks.isTrue(population > 0, "population must be > 0");
        ArgumentChecks.isTrue(initialInfectedCount >= 0, "initialInfectedCount must be >= 0");
        ArgumentChecks.isTrue(initialInfectedCount <= population, "initialInfectedCount must be <= population");

        ArgumentChecks.isNotNull(boardDimensions, "board.boardDimensions cannot be null");
        ArgumentChecks.isFalse(boardDimensions.trim().isEmpty(), "board.boardDimensions cannot be empty");

        ParsedBoardDimensions parsedBoardDimensions = parseBoardDimensions(boardDimensions.trim());
        this.boardShape = parsedBoardDimensions.shape();
        this.boardArguments = List.copyOf(parsedBoardDimensions.arguments());

        this.population = population;
        this.initialInfectedCount = initialInfectedCount;
    }

    private ParsedBoardDimensions parseBoardDimensions(String rawValue) {
        int openingBracketIndex = rawValue.indexOf('[');
        int closingBracketIndex = rawValue.lastIndexOf(']');

        if (openingBracketIndex <= 0 || closingBracketIndex <= openingBracketIndex) {
            throw invalidBoardDimensions(rawValue);
        }

        String shapeToken = rawValue.substring(0, openingBracketIndex).trim().toUpperCase();
        String argumentsToken = rawValue.substring(openingBracketIndex + 1, closingBracketIndex).trim();

        if (rawValue.substring(closingBracketIndex + 1).trim().length() > 0 || argumentsToken.isEmpty()) {
            throw invalidBoardDimensions(rawValue);
        }

        BoardShape shape;
        try {
            shape = BoardShape.valueOf(shapeToken);
        } catch (IllegalArgumentException ex) {
            throw invalidBoardDimensions(rawValue);
        }

        String[] argumentChunks = argumentsToken.split(",");
        List<Integer> parsedArguments = new ArrayList<>(argumentChunks.length);
        for (String argumentChunk : argumentChunks) {
            String trimmedArgument = argumentChunk.trim();
            if (trimmedArgument.isEmpty()) {
                throw invalidBoardDimensions(rawValue);
            }
            int argumentValue;
            try {
                argumentValue = Integer.parseInt(trimmedArgument);
            } catch (NumberFormatException ex) {
                throw invalidBoardDimensions(rawValue);
            }
            if (argumentValue <= 0) {
                throw invalidBoardDimensions(rawValue);
            }
            parsedArguments.add(argumentValue);
        }

        int expectedArgumentCount = expectedArgumentCount(shape);
        if (parsedArguments.size() != expectedArgumentCount) {
            throw invalidBoardDimensions(rawValue);
        }

        return new ParsedBoardDimensions(shape, parsedArguments);
    }

    private int expectedArgumentCount(BoardShape shape) {
        return switch (shape) {
            case SQUARE -> 1;
            case RECTANGLE -> 2;
        };
    }

    private IllegalArgumentException invalidBoardDimensions(String rawValue) {
        return new IllegalArgumentException(
                "Invalid board.boardDimensions: " + rawValue
                        + ". Expected one of: square[side], rectangle[length,height]"
        );
    }

    public int getBoardArgument(int index) {
        return boardArguments.get(index);
    }

    public List<Integer> getBoardArguments() {
        return boardArguments;
    }

    public int getPopulation() {
        return population;
    }

    public int getInitialInfectedCount() {
        return initialInfectedCount;
    }

    public BoardShape getBoardShape() {
        return boardShape;
    }

    private record ParsedBoardDimensions(BoardShape shape, List<Integer> arguments) {
    }
}

