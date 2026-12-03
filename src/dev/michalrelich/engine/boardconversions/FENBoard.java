package dev.michalrelich.engine.boardconversions;

import java.util.Map;
import java.util.NavigableSet;
import java.util.TreeMap;
import java.util.TreeSet;

public class FENBoard {

    public static class FENPiece implements Comparable<FENPiece> {

        private final int positionWithPieceInt;

        public FENPiece(int positionWithPieceInt) {
            this.positionWithPieceInt = positionWithPieceInt;
        }

        @Override
        public int compareTo(FENPiece o) {
            return Integer.compare(this.positionWithPieceInt % 100, o.positionWithPieceInt % 100);
        }
    }

    private final Map<Integer, NavigableSet<FENPiece>> FENboard = new TreeMap<>();

    public void addToFENBoard(int key, FENPiece piece) {
        FENboard.computeIfAbsent(key, _ -> new TreeSet<>())
                .add(piece);
    }

}
