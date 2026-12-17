package dev.michalrelich.engine.frontend;

import dev.michalrelich.engine.backend.Constants;
import dev.michalrelich.engine.backend.helper.ExtractMoveThreePiece;
import dev.michalrelich.engine.backend.move.MoveGenerator;
import dev.michalrelich.engine.boardconversions.FENConversion;
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;

import java.util.*;

import static dev.michalrelich.engine.backend.Constants.*;

public class ThreePieceEGTBOutput {

    public static String result(String FEN) {
        int[] arr = FENConversion.toIntArr(FEN);
        int result = ThreePieceTablebaseLookup.retrieveResultByPosition(arr,
                arr[Constants.DELIMITER_INDEX + 1] / 100, false);

        if (result == 0) {
            return "Draw";
        }

        return switch (arr[TURN_INDEX]) {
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

    // doesn't work for checkmates in one
    public static Map<String, Integer> threeBestMoves(String FEN) {
        record MoveDTM(String move, int result) implements Comparable<MoveDTM> {

            @Override
            public int compareTo(MoveDTM o) {
                if (o.result == this.result) return 0;

                if (move.charAt(0) >= 'A' && move.charAt(0) <= 'Z') { // white moved

                    if (this.result == 0) {
                        return Integer.compare(0, o.result);
                    } else if (this.result > 0) {
                        if (o.result > 0) return Integer.compare(o.result, this.result);
                        return 1; // o.result <= 0
                    } else {
                        if (o.result >= 0) return -1;
                        return Integer.compare(o.result, this.result);
                    }

                } else if (move.charAt(0) >= 'a' && move.charAt(0) <= 'z') { // black moved
                    if (this.result == 0) {
                        return Integer.compare(o.result, 0);
                    } else if (this.result < 0) {
                        if (o.result < 0) return Integer.compare(this.result, o.result);
                        return 1; // o.result >= 0
                    } else {
                        if (o.result <= 0) return -1;
                        return Integer.compare(this.result, o.result);
                    }
                }

                return 0;
            }
        }

        int[] arr = FENConversion.toIntArr(FEN);

        int[][] moves = MoveGenerator.generateMoves(arr);
        List<MoveDTM> movesList = new ArrayList<>();

        for (int[] position : moves) {
            if (position[0] == 0) break;

            int pieceInt = position[Constants.DELIMITER_INDEX + 1] / 100;
            int result = ThreePieceTablebaseLookup.retrieveResultByPosition(position, pieceInt, false);

            if (result != 0) {
                if ((arr[TURN_INDEX] == WHITE_TURN && result > 0) || arr[TURN_INDEX] == BLACK_TURN && result < 0) {
                    result += 1; // always odd plies to mate, if even plies we do not need to add anything
                }
            }

            String move = ExtractMoveThreePiece.extractMove(arr, position);
            movesList.addFirst(new MoveDTM(move, result));

        }

        movesList.sort(Comparator.reverseOrder());



        System.out.println(movesList);

        return null;
    }
}
