package minnseong.readable.minesweeper.tobe.minesweeper.io.sign;

import minnseong.readable.minesweeper.tobe.minesweeper.board.cell.CellSnapshot;

public interface CellSignProvidable {

    boolean supports(CellSnapshot cellSnapshot);

    String provide(CellSnapshot cellSnapshot);

}
