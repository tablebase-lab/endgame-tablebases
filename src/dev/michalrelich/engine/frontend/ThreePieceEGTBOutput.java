package dev.michalrelich.engine.frontend;

import dev.michalrelich.engine.backend.Constants;
import dev.michalrelich.engine.backend.helper.ExtractMoveThreePiece;
import dev.michalrelich.engine.backend.move.MoveGenerator;
import dev.michalrelich.engine.boardconversions.FENConversion;
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;

import java.util.*;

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

    public static Map<String, Integer> threeBestMoves(String FEN) {
        int[] arr = FENConversion.toIntArr(FEN);

        int[][] moves = MoveGenerator.generateMoves(arr);
        LinkedHashMap<String, Integer> bestMoves = new LinkedHashMap<>();

        int sideMultiplier = arr[Constants.TURN_INDEX] == 1 ? 1 : -1;

        int bestResult = -1000 * sideMultiplier; // arbitrary number
        for (int i = 0; i < moves.length; i++) {
            int[] position = moves[i];
            if (position[0] == 0) break;
            if (arr[Constants.TURN_INDEX] == 1) {

                if (Constants.skipNonPositionIndex(i)) continue;

                int pieceInt = position[Constants.DELIMITER_INDEX + 1] / 100;
                int result = ThreePieceTablebaseLookup.retrieveResultByPosition(position, pieceInt, false);

                if (result >= bestResult) {

                    bestMoves.putFirst(ExtractMoveThreePiece.extractMove(arr, position), result);

                    if (bestMoves.size() >= 4) {
                        String key = new ArrayList<>(bestMoves.keySet()).get(3);
                        bestMoves.remove(key);
                    }
                }
            }
        }
        return bestMoves;
    }
}
