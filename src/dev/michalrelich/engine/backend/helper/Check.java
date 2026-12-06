package dev.michalrelich.engine.backend.helper;

import dev.michalrelich.engine.backend.Constants;
import dev.michalrelich.engine.backend.move.Move;

import static dev.michalrelich.engine.backend.Constants.*;

public class Check {
    // returns a 0 if no one is in check, a 1 if white, a 2 if black, a -1 if the check is impossible (both or wrong side)
    // so figures out everything you need to know check-wise about a position

    public static int isInCheck(int[] pieces) {

        int length = BOARD_LENGTH;

        int whiteKing = pieces[WHITE_KING_INDEX];
        int blackKing = pieces[BLACK_KING_INDEX];

        boolean whiteCheck = false;
        boolean blackCheck = false;

        int delimiter = pieces[DELIMITER_INDEX];
        for (int i = DELIMITER_INDEX + 1; i < pieces.length; i++) {
            int iPiece = pieces[i];

            boolean isPieceWhite = i - (DELIMITER_INDEX + 1) < delimiter;

            boolean whiteCheckPre = false;
            boolean blackCheckPre = false;
            if (iPiece / 100 != 5) {
                if (isPieceWhite) blackCheckPre = Move.canMove(pieces[Constants.TURN_INDEX] == 1,
                        iPiece, blackKing) &&
                        Move.checkInBetweenPieces(pieces, length, iPiece, blackKing);
                else whiteCheckPre = Move.canMove(pieces[Constants.TURN_INDEX] == 1, iPiece,
                        whiteKing) &&
                        Move.checkInBetweenPieces(pieces, length, iPiece, whiteKing);
            } else {
                if (isPieceWhite) blackCheckPre = pawnCheck(iPiece, blackKing, length, true);
                else whiteCheckPre = pawnCheck(iPiece, whiteKing, length, false);
            }

            if (whiteCheckPre) whiteCheck = true;
            if (blackCheckPre) blackCheck = true;
        }

        if (whiteCheck && blackCheck) {
            return -1;
        }

        if ((whiteCheck && pieces[TURN_INDEX] != WHITE_TURN) || (blackCheck && pieces[TURN_INDEX] != BLACK_TURN)) return -1;

        else if (whiteCheck) return 1;
        else if (blackCheck) return 2;
        else return 0;
    }

    // counts that the king is the opposite color
    public static boolean pawnCheck(int fullPawnInt, int king, int length, boolean isPawnWhite) {
        int pawn = fullPawnInt % 100;

        boolean correctRowDifference = isPawnWhite ? king / length == (pawn / length) + 1 : king / length == (pawn / length) - 1;
        if (!correctRowDifference) return false; // else would result in problems

        if (isPawnWhite) {
            return Math.abs(king - pawn - length) == 1; // king == pawn + length + 1 || king == pawn + length - 1;
        } else {
            return Math.abs(king - pawn + length) == 1; // king == pawn - length + 1 || king == pawn - length - 1;
        }
    }
}
