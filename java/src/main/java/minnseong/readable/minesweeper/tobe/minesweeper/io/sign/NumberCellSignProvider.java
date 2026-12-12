package minnseong.readable.minesweeper.tobe.minesweeper.io.sign;

import minnseong.readable.minesweeper.tobe.minesweeper.board.cell.CellSnapShotStatus;
import minnseong.readable.minesweeper.tobe.minesweeper.board.cell.CellSnapshot;

public class NumberCellSignProvider implements CellSignProvidable {

    @Override
    public boolean supports(CellSnapshot cellSnapshot) {
        return cellSnapshot.isSameStatus(CellSnapShotStatus.NUMBER);
    }

    @Override
    public String provide(CellSnapshot cellSnapshot) {
        return String.valueOf(cellSnapshot.getNearbyLandMineCount());
    }
}
