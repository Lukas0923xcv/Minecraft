package io.github.lukas0923xcv.exactmobs;

/** One column of the grid. A mob belongs to the column of the lowest corner of its box. */
final class Cell {
    final int cellX;
    final int cellZ;
    /** Where the mobs are. Replaced by a larger one when full. */
    volatile Rows mobs = new Rows(16);
    /** Where mobs were when they pushed their neighbours, in the order of time. */
    volatile Rows events = new Rows(16);

    Cell(int cellX, int cellZ) {
        this.cellX = cellX;
        this.cellZ = cellZ;
    }
}
