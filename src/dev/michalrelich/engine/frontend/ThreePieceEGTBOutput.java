package dev.michalrelich.engine.frontend;

import dev.michalrelich.engine.backend.Constants;
import dev.michalrelich.engine.backend.helper.Check;
import dev.michalrelich.engine.backend.helper.ExtractMoveThreePiece;
import dev.michalrelich.engine.backend.move.MoveGenerator;
import dev.michalrelich.engine.boardconversions.FENConversion;
import dev.michalrelich.tablebase.three_piece.ThreePieceAlgorithm;
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static dev.michalrelich.engine.backend.Constants.*;

public class ThreePieceEGTBOutput {

    // the sorting is expected for only moves by the same color (so no color mix-up)
    public record MoveDTM(String move, int result, Piece.PieceColor pieceColor) implements Comparable<MoveDTM> {

        @Override
        public int compareTo(MoveDTM o) {
            if (o.result == this.result) return 0;

            if (pieceColor == Piece.PieceColor.WHITE) { // white moved

                if (this.result == 0) {
                    return Integer.compare(0, o.result);
                } else if (this.result > 0) {
                    if (o.result > 0) return Integer.compare(o.result, this.result);
                    return 1; // o.result <= 0
                } else {
                    if (o.result >= 0) return -1;
                    return Integer.compare(o.result, this.result);
                }

            } else { // black moved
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
        }
    }

    public static String result(String FEN) {
        int[] arr = FENConversion.toIntArr(FEN);
        int result = ThreePieceTablebaseLookup.retrieveResultByPosition(arr,
                arr[Constants.DELIMITER_INDEX + 1] / 100, false);

        if (result == 0) {
            return "Draw";
        }


        String move = Math.abs(result) == 1 ? " move" : " moves";
        return switch (arr[TURN_INDEX]) {
            case 1 -> "Win in ";
            case 2 -> "Loss in ";
            default -> throw new RuntimeException();
        } + Math.abs(result) + move;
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

    // output
    private static List<MoveDTM> bestMoves(String FEN) {

        int[] arr = FENConversion.toIntArr(FEN);

        int[][] moves = MoveGenerator.generateMoves(arr);
        List<MoveDTM> movesList = new ArrayList<>();

        for (int[] position : moves) {
            if (position[0] == 0) break;
            String move = ExtractMoveThreePiece.extractMove(arr, position);
            Piece.PieceColor color = arr[TURN_INDEX] == WHITE_TURN ? Piece.PieceColor.WHITE : Piece.PieceColor.BLACK;

            if (position.length == 5) {
                assert move != null;
                move = move.charAt(0) + "x" + move.substring(1);

                movesList.addFirst(new MoveDTM(move, 0, color));
                continue;
            }

            int pieceInt = position[Constants.DELIMITER_INDEX + 1] / 100;
            int result = ThreePieceTablebaseLookup.retrieveResultByPosition(position, pieceInt, false);

            if (result != 0) {
                if ((arr[TURN_INDEX] == WHITE_TURN && result > 0) || arr[TURN_INDEX] == BLACK_TURN && result < 0) {
                    if (result > 0) result += 1; // always odd plies to mate, if even plies we do not need to add anything
                    else result -= 1;
                }
            } else { // result == 0
                int[][] movesOfMoves = MoveGenerator.generateMoves(position); // we get 2 ply deep here

                if (ThreePieceAlgorithm.isACheckmateOrStalemate(movesOfMoves) && Check.isInCheck(position) >= 1) { // runs isInCheck twice incl. in checkPosition
                    movesList.addFirst(new MoveDTM(move + "#", arr[TURN_INDEX] == WHITE_TURN ? 1 : -1, color)); // adds mates in 1 ply (0 moves)
                    continue;
                }
            }

            String check = Check.isInCheck(position) >= 1 ? "+" : "";
            movesList.addFirst(new MoveDTM(move + check, result, color));
        }

        movesList.sort(Comparator.reverseOrder());

        return movesList;
    }

    public static List<String> threeMoves(String FEN, boolean best) {
        List<MoveDTM> moves = bestMoves(FEN);
        moves = best ? moves.subList(0, Math.min(3, moves.size())) : moves.subList(Math.max(0, moves.size() - 3), moves.size());

        List<String> output = new ArrayList<>();

        String turn = FEN.split(" ")[1];

        for (MoveDTM move : moves) {
            String fullResult = getString(move, turn);

            String s = move.move + " " + fullResult;
            output.add(s);
        }

        return output;
    }

    private static String getString(MoveDTM move, String turn) {
        String fullResult = "";
        int result = Math.abs(move.result);
        if (move.move.contains("#")) fullResult = "Checkmate";
        else if (move.result > 0) {
            if (turn.equals("w")) fullResult = "Win in " + result;
            else fullResult = "Loss in " + result;
        } else if (move.result < 0) {
            if (turn.equals("b")) fullResult = "Win in " + result;
            else fullResult = "Loss in " + result;
        } else {
            fullResult = "Draw";
        }
        return fullResult;
    }
}
