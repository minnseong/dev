package minnseong.readable.minesweeper.tobe.minesweeper.config;

import minnseong.readable.minesweeper.tobe.minesweeper.gameLevel.GameLevel;
import minnseong.readable.minesweeper.tobe.minesweeper.io.InputHandler;
import minnseong.readable.minesweeper.tobe.minesweeper.io.OutputHandler;

public class GameConfig {

    private final GameLevel gameLevel;
    private final InputHandler inputHandler;
    private final OutputHandler outputHandler;

    public GameConfig(GameLevel gameLevel, InputHandler inputHandler, OutputHandler outputHandler) {
        this.gameLevel = gameLevel;
        this.inputHandler = inputHandler;
        this.outputHandler = outputHandler;
    }

    public GameLevel getGameLevel() {
        return gameLevel;
    }

    public InputHandler getInputHandler() {
        return inputHandler;
    }

    public OutputHandler getOutputHandler() {
        return outputHandler;
    }
}
