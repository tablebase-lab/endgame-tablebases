package dev.michalrelich;

import JCB.api.ChessGame;
import JCB.api.GaviotaAnalyzer;
import JCB.api.gaviota.GaviotaTablebase;
import dev.michalrelich.engine.backend.Constants;
import dev.michalrelich.engine.backend.positioncheck.PositionCheck;
import dev.michalrelich.engine.boardconversions.FENConversion;
import dev.michalrelich.engine.frontend.Board;
import dev.michalrelich.engine.frontend.Piece;
import dev.michalrelich.tablebase.code.Helpers;
import dev.michalrelich.tablebase.code.three_piece.ThreePieceConstants;
import dev.michalrelich.tablebase.code.three_piece.ThreePieceTablebaseLookup;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;

import static dev.michalrelich.engine.frontend.Piece.PieceColor.BLACK;
import static dev.michalrelich.engine.frontend.Piece.PieceColor.WHITE;
import static dev.michalrelich.engine.frontend.Piece.PieceType.KING;

public class Main {
    // TRANSFER JCB?

    // note for me: the int array's pieces are not sorted in fen conversion

    private static final Random random = new Random();
// after precomputing
//    result of [2, 8, 16, 32, 1, 514]: 28
//    Elapsed time: 0.0025167 seconds
//----------------------------------------
//    result of [2, 8, 16, 32, 1, 514]: 28
//    Elapsed time: 0.0230699 seconds

// before precomputing
//    result of [2, 8, 16, 32, 1, 514]: 28
//    Elapsed time: 49.5545686 seconds
//----------------------------------------
//    result of [2, 8, 16, 32, 1, 514]: 28
//    Elapsed time: 0.0152361 seconds

    static void main() {
//        ThreePieceAlgorithm.fullThreePieceGenerator();
        int[] arr = FENConversion.toIntArr("8/8/8/k7/5pR1/K7/8/3P4 b - g3 0 1"); // en passant not done yet
        System.out.println(Arrays.toString(arr));
        System.out.println(FENConversion.toFEN(arr));
//        System.out.println(Arrays.toString(arr));

        GaviotaTablebase tb =
                new GaviotaTablebase(Path.of("gaviota"));

        ChessGame game =
                ChessGame.fromFEN("8/8/8/8/k7/K7/6P1/8 b - - 0 1");

        System.out.println("WDL: " +
                GaviotaAnalyzer.probeWdl(game, tb));
    }

    public static void lookupMeasure() {
        int[] position = {2, 8, 16, 32, 1, 514};

        long start = System.nanoTime();
        int result = ThreePieceTablebaseLookup.retrieveResultByPosition(position, 5, true);
        System.out.println("result of " + Arrays.toString(position) + ": " + result);
        long end = System.nanoTime();

        double seconds = (end - start) / 1_000_000_000.0;

        System.out.println("Elapsed time: " + seconds + " seconds");

        System.out.println("-".repeat(40));

        long startTwo = System.nanoTime();
        int resultTwo = ThreePieceTablebaseLookup.retrieveResultByPosition(position, 5, false);
        System.out.println("result of " + Arrays.toString(position) + ": " + resultTwo);
        long endTwo = System.nanoTime();

        double secondsTwo = (endTwo - startTwo) / 1_000_000_000.0;

        System.out.println("Elapsed time: " + secondsTwo + " seconds");
    }

    // will probably take some time as it is, like a few days
    public static void fivePieceCounter() {
        long count = 0;
        int[] pos;
        for (int pieceOne = 1; pieceOne <= 5; pieceOne++) {
            for (int pieceTwo = 1; pieceTwo <= 5; pieceTwo++) {
                for (int pieceThree = 1; pieceThree <= 5; pieceThree++) {
                    for (int whitePieces = 0; whitePieces <= 3; whitePieces++) {
                        for (int turn = 1; turn <= 2; turn++) {
                            for (int whiteKing = 0; whiteKing <= 63; whiteKing++) {
                                boolean proceed = pieceOne == 5 || pieceTwo == 5 || pieceThree == 5 ? Helpers.isLeftHalfKingPosition(whiteKing) :
                                        Helpers.isEighthKingPosition(whiteKing);
                                if (!proceed) continue;
                                for (int blackKing = 0; blackKing <= 63; blackKing++) {
                                    for (int onePos = 0; onePos <= 63; onePos++) {
                                        for (int twoPos = 0; twoPos <= 63; twoPos++) {
                                            for (int threePos = 0; threePos <= 63; threePos++) {
                                                if ((pieceOne == 5 && pieceTwo == 5) || (pieceOne == 5 && pieceThree == 5) || (pieceTwo == 5 && pieceThree == 5)) {
                                                    for (int enPas = 0; enPas <= 8; enPas++) {
                                                        pos = new int[]{turn, enPas, whiteKing, blackKing, whitePieces, pieceOne * 100 + onePos, pieceTwo * 100 + twoPos, pieceThree * 100 + threePos};
                                                        if (PositionCheck.checkPosition(pos)) {
                                                            count++;
                                                            if (count % 1_000_000_000 == 0)
                                                                System.out.println(count / 1_000_000_000 + " billion");
                                                        }
                                                    }
                                                } else {
                                                    pos = new int[]{turn, 8, whiteKing, blackKing, whitePieces, pieceOne * 100 + onePos, pieceTwo * 100 + twoPos, pieceThree * 100 + threePos};
                                                    if (PositionCheck.checkPosition(pos)) {
                                                        count++;
                                                        if (count % 1_000_000_000 == 0)
                                                            System.out.println(count / 1_000_000_000 + " billion");
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static void methodMeasure() {
        System.out.println(ThreePieceConstants.returnIndexFromArray(2, 2, 12, 209));

        long start = System.nanoTime();

        System.out.println(ThreePieceConstants.returnIndexFromArray(2, 1, 53, 230));

        long end = System.nanoTime();

        double seconds = (end - start) / 1_000_000_000.0;

        System.out.println("Elapsed time: " + seconds + " seconds");


        long start2 = System.nanoTime();

        int pieceInt = 2;
        int count = 0;
        boolean flag = true;
        for (int turn = 1; turn <= 2; turn++) {
            for (int kingOne = 0; kingOne <= 63; kingOne++) {
                boolean proceed = pieceInt == 5 ? Helpers.isLeftHalfKingPosition(kingOne) :
                        Helpers.isEighthKingPosition(kingOne);

                if (!proceed) continue;

                for (int kingTwo = 0; kingTwo <= 63; kingTwo++) {
                    for (int piece = 0; piece <= 63; piece++) {
                        int[] arr = {turn, 8, kingOne, kingTwo, 1, pieceInt * 100 + piece};
                        if (PositionCheck.checkPosition(arr)) {
                            if (turn == 2 && kingTwo == 12 && flag) {
                                flag = false;
                                System.out.println(count);
                            }
                            count++;
                        }
                    }
                }
            }
        }

        long end2 = System.nanoTime();

        double seconds2 = (end2 - start2) / 1_000_000_000.0;

        System.out.println("Elapsed time: " + seconds2 + " seconds");

    }

    public static void addRandomPieces(Board board) {
        for (int i = 0; i < Constants.MAX_NON_KING_PIECES; i++) {
            Piece piece = new Piece(
                    Piece.PieceType.values()[random.nextInt(1, Piece.PieceType.values().length)],
                    Piece.PieceColor.values()[random.nextInt(2)]);
            int random1 = random.nextInt(Constants.BOARD_LENGTH) + 1;
            int random2 = random.nextInt(Constants.BOARD_LENGTH) + 1;
            System.out.println(piece + " row: " + random1 + ", col: " + random2);

            board.addToBoard(piece, random1, random2);
        }
    }

    public static void addRandomKings(Board board) {
        for (int i = 0; i <= 1; i++) {
            Piece.PieceColor color = i == 0 ? WHITE : BLACK;
            int row = random.nextInt(8) + 1;
            int col = random.nextInt(8) + 1;
            Piece piece = new Piece(KING, color);

            System.out.println(piece + ", row: " + row + ", col: " + col);
            board.addToBoard(piece, row, col);
        }
    }
}
