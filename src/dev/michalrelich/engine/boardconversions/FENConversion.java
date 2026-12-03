package dev.michalrelich.engine.boardconversions;

import dev.michalrelich.engine.backend.Constants;

import static dev.michalrelich.engine.backend.Constants.*;

public class FENConversion {

    // doesn't have validation
    // built for up to 5 piece endgames for EGTBs -> doesn't work with castling info and half moves / full moves
    // (the inputted  FEN should NOT have them)

    public static int[] toIntArr(String FEN) {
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

            if (index == '/') {
                start -= Constants.BOARD_LENGTH;
                offset = start;
                continue;
            }

            if (index >= 48 && index <= 57) {
                offset += index - 48;
                continue;
            }

            final boolean addOne = i + 1 < arr.length && arr[i + 1] > 58;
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
            if (i + DELIMITER_INDEX + 1 + whiteIndex >= 8) {
                System.out.println();
            }
            position[i + DELIMITER_INDEX + 1 + whiteIndex] = blackPieces[i];
        }

        if (arr[firstSpaceIndex + 4] != ' ') {
            int col = arr[firstSpaceIndex + 4] - 97;
            position[EN_PASSANT_INDEX] = col;
        } else {
            position[EN_PASSANT_INDEX] = 8;
        }

        if (whiteIndex + blackIndex < MAX_NON_KING_PIECES) {
            int newSize = DELIMITER_INDEX + whiteIndex + blackIndex;
            int[] newArr = new int[newSize];
            for (int i = 0; i < newSize; i++) {
                newArr[i] = position[i];
            }

            return newArr;
        }

        return position;
    }

    public static String toFEN(int[] position) {

        for (int i = 0; i < position.length; i++) {
            if (Constants.skipNonPositionIndex(i)) continue;


        }

        return null;
    }
}
