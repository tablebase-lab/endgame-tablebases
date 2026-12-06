package dev.michalrelich.engine.backend.move;

import dev.michalrelich.engine.backend.Constants;
import dev.michalrelich.engine.backend.helper.Check;
import dev.michalrelich.engine.backend.positioncheck.DirectionCheck;

import java.util.Arrays;

public class Move {

    // counts on gauss being valid, fullPieceInt being valid, and movePos being 0-63
    // returns -1 if move can't be performed, else returns modified gauss number

    // method works for inCheck positions aswell because the checks at the end.
    public static int[] move(int[] original, int fullPieceInt, int movePos, int promotionPiece) {
        int[] pieces = Arrays.copyOf(original, original.length);

        int piecePos = fullPieceInt % 100;
        int length = Constants.BOARD_LENGTH;

        if (piecePos == movePos) return null;
        if (!canMove(pieces[Constants.TURN_INDEX] == 1, fullPieceInt, movePos) ||
                !movePosCheck(pieces, movePos)) return null;

        int[] finalArr;

        if (fullPieceInt / 100 == 5) {
            finalArr = PawnMove.pawnMove(pieces, piecePos, movePos, promotionPiece);
            if (finalArr == null) return null;
        } else {
            // code for all other pieces except pawns
            if (!checkInBetweenPieces(pieces, length, fullPieceInt, movePos))
                return null; // horse and king is handled within the method
            finalArr = changeValues(pieces, fullPieceInt, movePos, Constants.NO_EN_PASSANT_COLUMN); // side effect, therefore dont have to assign
        }

        // code for all pieces



        if (pieces[Constants.TURN_INDEX] == 1) pieces[Constants.TURN_INDEX] = 2;
        else pieces[Constants.TURN_INDEX] = 1;

        boolean checkCheck = Check.isInCheck(finalArr) != -1;
        boolean kingCheck;
        if (fullPieceInt / 100 != 0) {
            kingCheck = true;
        } else {
            kingCheck = !DirectionCheck.king(pieces[Constants.WHITE_KING_INDEX], pieces[Constants.BLACK_KING_INDEX]);
        }

        pieces = removeZeroes(pieces);

//        if (!checkCheck) System.out.println("Somethings wrong with the checks!");
//        if (!kingCheck) System.out.println("Kings are near each other!");

        return checkCheck && kingCheck ? pieces : null;
    }

    public static int[] move(int[] pieces, int fullPieceInt, int movePos) {
        return move(pieces, fullPieceInt, movePos, -1);
    }

    public static int[] removeZeroes(int[] pieces) {

        int totalSpaces = Constants.DELIMITER_INDEX + 1;
        for (int i = Constants.DELIMITER_INDEX + 1; i < pieces.length; i++) {
            if (pieces[i] != 0) totalSpaces++;
        }

        int[] piecesShortened = new int[totalSpaces];
        int newIndex = 0;
        for (int i = 0; i < piecesShortened.length; i++) {
            if (i <= Constants.DELIMITER_INDEX) {
                piecesShortened[newIndex] = pieces[i];
                newIndex++;
                continue;
            }

            if (pieces[i] == 0) continue;

            piecesShortened[newIndex] = pieces[i];
            newIndex++;
        }

        return piecesShortened;
    }

    // returns an array due to en passant (even after the move is made the en passant index might be changed)
    public static int[] changeValues(int[] pieces, int fullPieceInt, int movePos, int enPassantCol) {

        for (int i = 0; i < pieces.length; i++) {
            if (Constants.skipNonPositionIndex(i)) continue;

            if (pieces[i] == fullPieceInt) {
                pieces[i] = fullPieceInt / 100 * 100 + movePos;
                continue;
            }
            if (pieces[i] % 100 == movePos) { // if it is it must be the opposite color of our turn else it would have been flagged
                boolean isCapturedWhite = pieces[Constants.TURN_INDEX] == Constants.BLACK_TURN;
                if (isCapturedWhite) pieces[Constants.DELIMITER_INDEX]--;
                pieces[i] = 0;
            }
        }

        pieces[Constants.EN_PASSANT_INDEX] = enPassantCol; // for any non-pawn move logically there won't be en passant anymore if there was
        // the long is handled wholly in the pawn class

        return pieces;
    }

    public static boolean checkInBetweenPieces(int[] pieces, int length, int fullPieceInt, int movePos) {
        if (fullPieceInt / 100 == 4 || fullPieceInt / 100 == 0) return true; // horse or king

        int piecePos = fullPieceInt % 100;

        if (piecePos / length == movePos / length) { // the move is horizontal
            return validHorizontalMove(pieces, piecePos, movePos);
        } else if (piecePos % length == movePos % length) { // the move is vertical
            return validVerticalMove(pieces, length, piecePos, movePos);
        } else { // the move is diagonal
            return validDiagonalMove(pieces, length, piecePos, movePos);
        }


    }

    public static boolean validHorizontalMove(int[] pieces, int piecePos, int movePos) {
        for (int i = 0; i < pieces.length; i++) {
            int piece = pieces[i];
            if (Constants.skipNonPositionIndex(i)) continue;

            int randomPiece = piece % 100;

            boolean isBetween = (randomPiece > piecePos && randomPiece < movePos) || (randomPiece > movePos && randomPiece < piecePos);
            if (isBetween) return false;
        }

        return true;
    }

    public static boolean validVerticalMove(int[] pieces, int length, int piecePos, int movePos) {
        for (int i = 0; i < pieces.length; i++) {
            int piece = pieces[i];

            if (Constants.skipNonPositionIndex(i)) continue;

            int randomPiece = piece % 100;
            if (randomPiece % length != piecePos % length) continue;

            boolean isBetweenOne = randomPiece / length > piecePos / length && randomPiece / length < movePos / length;
            boolean isBetweenTwo = randomPiece / length > movePos / length && randomPiece / length < piecePos / length;

            if (isBetweenOne || isBetweenTwo) return false;
        }

        return true;
    }

    public static boolean validDiagonalMove(int[] pieces, int length, int piecePos, int movePos) {
        for (int i = 0; i < pieces.length; i++) {
            int piece = pieces[i];

            if (Constants.skipNonPositionIndex(i)) continue;

            boolean isBetween = (piece > piecePos && piece < movePos) || (piece > movePos && piece < piecePos);
            int randomPiece = piece % 100;

            if (piecePos % (length + 1) == movePos % (length + 1)) { // diagonal from left to right
                if (randomPiece % (length + 1) == piecePos % (length + 1) && isBetween) return false;
            } else { // diagonal from right to left
                if (randomPiece % (length - 1) == piecePos % (length - 1) && isBetween) return false;
            }
        }

        return true;
    }

    // checks the movePos for a piece of same color / king
    public static boolean movePosCheck(int[] pieces, int movePos) {
        boolean isPieceWhite = pieces[0] == 1;

        for (int i = 0; i < pieces.length; i++) {

            if (pieces[i] / 100 == 0 && pieces[i] % 100 == 0 && i > Constants.BLACK_KING_INDEX) continue; // if there's a capture and we have an array with a 0, like [1, 8, 1, 11, 0, 0]

            if (Constants.skipNonPositionIndex(i)) continue;

            if (pieces[i] % 100 != movePos || i <= Constants.EN_PASSANT_INDEX || i == Constants.DELIMITER_INDEX) continue;
            // from here there's a piece at the movePos

            if (pieces[i] / 100 == 0) return false; // king

            boolean isIteratedPieceWhite = i - (Constants.DELIMITER_INDEX + 1) < pieces[Constants.DELIMITER_INDEX];
            if (isIteratedPieceWhite == isPieceWhite) return false;
        }

        return true;
    }

    // DONE
    // focuses purely on if it's possible
    public static boolean canMove(boolean whiteTurn, int fullPieceInt, int movePos) {

        int piecePos = fullPieceInt % 100;

        return switch (fullPieceInt / 100) {
            case 0 -> DirectionCheck.king(piecePos, movePos); // since king has two digits it will be 0
            case 1 -> DirectionCheck.queen(piecePos, movePos);
            case 2 -> DirectionCheck.rook(piecePos, movePos);
            case 3 -> DirectionCheck.bishop(piecePos, movePos);
            case 4 -> DirectionCheck.knight(piecePos, movePos);
            case 5 -> DirectionCheck.pawn(piecePos, movePos, whiteTurn);
            default -> false;
        };
    }
}
