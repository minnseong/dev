package minnseong.readable.minesweeper.tobe;

import minnseong.readable.minesweeper.tobe.minesweeper.MineSweeper;
import minnseong.readable.minesweeper.tobe.minesweeper.config.GameConfig;
import minnseong.readable.minesweeper.tobe.minesweeper.gameLevel.Advanced;
import minnseong.readable.minesweeper.tobe.minesweeper.io.ConsoleInputHandler;
import minnseong.readable.minesweeper.tobe.minesweeper.io.ConsoleOutputHandler;

public class GameApplication {

    public static void main(String[] args) {

        GameConfig gameConfig = new GameConfig(
                new Advanced(),
                new ConsoleInputHandler(),
                new ConsoleOutputHandler()
        );
        
        MineSweeper minesweeper = new MineSweeper(gameConfig);
        minesweeper.initialize();
        minesweeper.run();
    }
}
