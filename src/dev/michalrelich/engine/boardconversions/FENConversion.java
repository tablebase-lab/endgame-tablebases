package dev.michalrelich.engine.boardconversions;

import dev.michalrelich.engine.backend.Constants;
import dev.michalrelich.engine.backend.helper.GaussHelper;
import dev.michalrelich.engine.backend.positioncheck.PositionCheck;
import dev.michalrelich.engine.exceptions.InvalidBoardException;
import dev.michalrelich.engine.frontend.Board;

import java.util.Arrays;
import java.util.NavigableSet;
import java.util.Objects;

import static dev.michalrelich.engine.backend.Constants.*;

public class FENConversion {

    // doesn't have validation
    // built for up to 5 piece endgames for EGTBs -> doesn't work with castling info and half moves / full moves (they are ignored)

    public static int[] toIntArr(String FEN) {

        String[] split = FEN.split(" ");
        if (!Objects.equals(split[2], "-")) {
            split[2] = "-";

            FEN = "";
            for (String s : split) {
                FEN = FEN + s + " ";
            }
            FEN = FEN.stripTrailing();
        }

        int[] position = new int[MOST_POSSIBLE_ARRAY_SIZE_FIVE_PIECE];
        int[] whitePieces = new int[MAX_NON_KING_PIECES];
        int[] blackPieces = new int[MAX_NON_KING_PIECES];
        int whiteIndex = 0;
        int blackIndex = 0;

        char[] arr = FEN.toCharArray();
        int start = 56;
        int offset = start;
        int firstSpaceIndex = -1;

        for (int i = 0; i < arr.length; i++) {
            char index = arr[i];
            if (index == ' ') {
                firstSpaceIndex = i;
                break;
            }

            if (index == '8') continue;

            if (index == '/') {
                start -= Constants.BOARD_LENGTH;
                offset = start;
                continue;
            }

            if (index >= 48 && index <= 57) {
                offset += index - 48;
                continue;
            }

            final boolean addOne = i + 1 < arr.length;
            switch (index) {
                case 'K' -> {
                    position[WHITE_KING_INDEX] = offset;
                    if (addOne) offset++;
                    continue;
                }
                case 'k' -> {
                    position[BLACK_KING_INDEX] = offset;
                    if (addOne) offset++;
                    continue;
                }
            }

            switch (index) {
                case 'Q' -> whitePieces[whiteIndex] = 100 + offset;
                case 'q' -> blackPieces[blackIndex] = 100 + offset;
                case 'R' -> whitePieces[whiteIndex] = 200 + offset;
                case 'r' -> blackPieces[blackIndex] = 200 + offset;
                case 'B' -> whitePieces[whiteIndex] = 300 + offset;
                case 'b' -> blackPieces[blackIndex] = 300 + offset;
                case 'N' -> whitePieces[whiteIndex] = 400 + offset;
                case 'n' -> blackPieces[blackIndex] = 400 + offset;
                case 'P' -> whitePieces[whiteIndex] = 500 + offset;
                case 'p' -> blackPieces[blackIndex] = 500 + offset;
            }

            if (addOne) offset++;

            if (index <= 90) { // uppercase
                whiteIndex++;
            } else {
                blackIndex++;
            }
        }

        position[TURN_INDEX] = arr[firstSpaceIndex + 1] == 'w' ? 1 : 2;
        position[DELIMITER_INDEX] = whiteIndex;

        for (int i = 0; i < whiteIndex; i++) {
            position[i + DELIMITER_INDEX + 1] = whitePieces[i];
        }

        for (int i = 0; i < blackIndex; i++) {
            position[i + DELIMITER_INDEX + 1 + whiteIndex] = blackPieces[i];
        }

        if (arr[firstSpaceIndex + 5] != '-') {
            int col = arr[firstSpaceIndex + 5] - 97;
            position[EN_PASSANT_INDEX] = col;
        } else {
            position[EN_PASSANT_INDEX] = 8;
        }

        if (whiteIndex + blackIndex < MAX_NON_KING_PIECES) { // so the return array does not have trailing 0 indices
            int newSize = DELIMITER_INDEX + whiteIndex + blackIndex + 1;

            return Arrays.copyOf(position, newSize);
        }

        return position;
    }

    public static String toFEN(int[] position) {

        FENBoard board = new FENBoard();

        if (!PositionCheck.piecesOnSameSquareCheck(position)) throw new InvalidBoardException();

        for (int i = 0; i < position.length; i++) {
            if (Constants.skipNonPositionIndex(i)) continue;
            boolean isWhite = i <= DELIMITER_INDEX + position[DELIMITER_INDEX];
            if (i == 2) isWhite = true;
            else if (i == 3) isWhite = false;

            int positionWithPieceInt = position[i];
            board.addToFENBoard((positionWithPieceInt % 100) / BOARD_LENGTH,
                    new FENBoard.FENPiece(positionWithPieceInt, isWhite));
        }

        StringBuilder FEN = new StringBuilder();

        for (int i = BOARD_LENGTH - 1; i >= 0; i--) {
            String s = toRowString(board.getFENboard().get(i));
            FEN.append(s);
            if (i != 0) FEN.append("/");
        }

        String turn = position[TURN_INDEX] == 1 ? " w - " : " b - ";
        FEN.append(turn);

        int enPassantRow = position[EN_PASSANT_INDEX];
        if (enPassantRow== 8) {
            FEN.append("-");
        } else {
            char rowChar = (char) ('a' + enPassantRow);
            String enPassantString = position[TURN_INDEX] == 1 ? rowChar + "6" : rowChar + "3";
            FEN.append(enPassantString);
        }

        FEN.append( " 0 1");

        return FEN.toString();
    }

    public static Board FENToBoard(String FEN) {
        return GaussFunction.inverse(GaussHelper.longFromArr(toIntArr(FEN)));
    }

    public static String toRowString(NavigableSet<FENBoard.FENPiece> set) {
        if (set == null || set.isEmpty()) return "8";

        StringBuilder rowString = new StringBuilder();

        int lastUsedIndex = 0;
        int firstPos = set.getFirst().getPositionWithPieceInt() % 100;
        if (firstPos % BOARD_LENGTH != 0) {
            rowString.append((firstPos % 100) % 8); // for example 234 gets a 2
        } else {
            lastUsedIndex--;
        }

        int lastPos = set.getLast().getPositionWithPieceInt() % 100;
        if (lastPos % BOARD_LENGTH != BOARD_LENGTH - 1) rowString.append((BOARD_LENGTH) - (lastPos % 100) % 8 - 1); // for example 234 gets a 5

        int lastUsedPos = 0;
        boolean firstPiece = true;
        for (FENBoard.FENPiece piece : set) {
            lastUsedIndex++;

            int fullPos = piece.getPositionWithPieceInt();
            boolean isWhite = piece.isWhite();
            String letter = switch (fullPos / 100) {
                case 0 -> "K";
                case 1 -> "Q";
                case 2 -> "R";
                case 3 -> "B";
                case 4 -> "N";
                case 5 -> "P";
                default -> null;
            };
            letter = isWhite ? letter : letter.toLowerCase();

            if (firstPiece) {
                rowString.insert(lastUsedIndex, letter);
                lastUsedPos = (fullPos % 100) % BOARD_LENGTH;
                firstPiece = false;
                continue;
            }

            int pos = (fullPos % 100) % BOARD_LENGTH;
            int between = pos - lastUsedPos - 1;
            if (between != 0) {
                rowString.insert(lastUsedIndex, between);
                lastUsedIndex++;
            }

            rowString.insert(lastUsedIndex, letter);

            lastUsedPos = pos;
        }

        return rowString.toString();
    }
}
