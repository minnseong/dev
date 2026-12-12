package minnseong.readable.minesweeper.tobe.minesweeper.io;

import minnseong.readable.minesweeper.tobe.minesweeper.board.position.CellPosition;
import minnseong.readable.minesweeper.tobe.minesweeper.user.UserAction;

public interface InputHandler {

    UserAction getUserActionFromUser();

    CellPosition getCellPositionFromUser();
}
