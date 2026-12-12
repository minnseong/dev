package minnseong.readable.minesweeper.tobe.minesweeper.io.sign;

import minnseong.readable.minesweeper.tobe.minesweeper.board.cell.CellSnapShotStatus;
import minnseong.readable.minesweeper.tobe.minesweeper.board.cell.CellSnapshot;

public class EmptyCellSignProvider implements CellSignProvidable {

    private static final String EMPTY_SIGN = "■";

    @Override
    public boolean supports(CellSnapshot cellSnapshot) {
        return cellSnapshot.isSameStatus(CellSnapShotStatus.EMPTY);
    }


    @Override
    public String provide(CellSnapshot cellSnapshot) {
        return EMPTY_SIGN;
    }
}
