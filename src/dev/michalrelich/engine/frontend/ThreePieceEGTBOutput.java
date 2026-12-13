package dev.michalrelich.engine.frontend;

import dev.michalrelich.engine.backend.Constants;
import dev.michalrelich.engine.backend.move.MoveGenerator;
import dev.michalrelich.engine.boardconversions.FENConversion;
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ThreePieceEGTBOutput {

    public static String result(String FEN) {
        int[] arr = FENConversion.toIntArr(FEN);
        int result = ThreePieceTablebaseLookup.retrieveResultByPosition(arr,
                arr[Constants.DELIMITER_INDEX + 1] / 100, false);

        if (result == 0) {
            return "Draw";
        }

        return switch (arr[Constants.TURN_INDEX]) {
            case 1 -> "Win in ";
            case 2 -> "Loss in ";
            default -> throw new RuntimeException();
        } + result + " moves";
    }

    public static String sideToMove(String FEN) {
        char[] chars = FEN.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            if (chars[i] == ' ') {
                if (chars[i + 1] == 'w') return "White to play";
                else return "Black to play";
            }
        }

        throw new RuntimeException();
    }

    public static Map<String, String> threeBestMoves(String FEN) {
        int[] arr = FENConversion.toIntArr(FEN);

        int[][] moves = MoveGenerator.generateMoves(arr);
        List<int[]> bestPositions = new ArrayList<>(4);

        int sideMultiplier = arr[Constants.TURN_INDEX] == 1 ? 1 : -1;

        int bestResult = -1000 * sideMultiplier; // arbitrary number
        for (int[] position : moves) {
            if (arr[Constants.TURN_INDEX] == 1) {
                if (ThreePieceTablebaseLookup.retrieveResultByPosition(position,
                        position[Constants.DELIMITER_INDEX + 1] / 100, false) >= bestResult) {
//                    bestPositions.
                }
            }
        }
        return null;
    }
}
