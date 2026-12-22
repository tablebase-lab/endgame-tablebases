package dev.michalrelich.engine.backend.helper;

import dev.michalrelich.engine.backend.Constants;
import dev.michalrelich.engine.frontend.Piece;

public class ExtractMoveThreePiece {

    public static String extractMove(int[] originalPos, int[] movePos) {
        for (int i = 0; i < originalPos.length; i++) {
            if (Constants.skipNonPositionIndex(i)) continue;
            for (int j = 0; j < movePos.length; j++) {
                if (Constants.skipNonPositionIndex(i)) continue;

                if (originalPos[i] != movePos[j] && i == j) {
                    return moveToPos(originalPos[i] / 100, movePos[j] / 100,
                            originalPos[Constants.TURN_INDEX] == 1, movePos[j] % 100);
                }
            }
        }

        return null;
    }

    public static String moveToPos(int originalPieceInt, int newPieceInt, boolean isWhite, int pos) {
        Piece.PieceType type = switch (newPieceInt) {
            case 0 -> Piece.PieceType.KING;
            case 1 -> Piece.PieceType.QUEEN;
            case 2 -> Piece.PieceType.ROOK;
            case 3 -> Piece.PieceType.BISHOP;
            case 4 -> Piece.PieceType.KNIGHT;
            case 5 -> Piece.PieceType.PAWN;
            default -> null;
        };

        Piece piece = new Piece(type, isWhite ? Piece.PieceColor.WHITE : Piece.PieceColor.BLACK);

        int posNumber = (pos / Constants.BOARD_LENGTH) + 1;
        char posLetter = (char) ('a' + pos % Constants.BOARD_LENGTH);

        if (originalPieceInt != newPieceInt) {
            return "" + posLetter + posNumber + "=" + piece.toString().toUpperCase();
        }

        return piece.toString().toUpperCase() + posLetter + posNumber;
    }
}
