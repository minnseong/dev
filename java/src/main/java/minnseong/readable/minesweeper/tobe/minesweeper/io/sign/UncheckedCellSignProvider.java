package minnseong.readable.minesweeper.tobe.minesweeper.io.sign;

import minnseong.readable.minesweeper.tobe.minesweeper.board.cell.CellSnapShotStatus;
import minnseong.readable.minesweeper.tobe.minesweeper.board.cell.CellSnapshot;

public class UncheckedCellSignProvider implements CellSignProvidable {

    private static final String UNCHECKED_SIGN = "□";

    @Override
    public boolean supports(CellSnapshot cellSnapshot) {
        return cellSnapshot.isSameStatus(CellSnapShotStatus.UNCHECKED);
    }

    @Override
    public String provide(CellSnapshot cellSnapshot) {
        return UNCHECKED_SIGN;
    }
}
