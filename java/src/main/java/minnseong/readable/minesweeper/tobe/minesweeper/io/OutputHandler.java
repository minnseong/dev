package minnseong.readable.minesweeper.tobe.minesweeper.io;

import minnseong.readable.minesweeper.tobe.minesweeper.board.GameBoard;
import minnseong.readable.minesweeper.tobe.minesweeper.exception.GameException;

public interface OutputHandler {

    void showGameStartComments();

    void showBoard(GameBoard board);

    void showGameWinningComment();

    void showGameLosingComment();

    void showCommentForSelectingCell();

    void showCommentForUserAction();

    void showExceptionMessage(GameException e);

    void showSimpleMessage(String message);
}
