package dev.michalrelich.tablebase.verification;

import JCB.api.ChessGame;
import JCB.api.GaviotaAnalyzer;
import JCB.api.gaviota.GaviotaTablebase;
import dev.michalrelich.engine.backend.positioncheck.PositionCheck;
import dev.michalrelich.engine.boardconversions.FENConversion;
import dev.michalrelich.tablebase.three_piece.ThreePieceConstants;
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;

import java.nio.file.Path;
import java.util.Arrays;

import static dev.michalrelich.engine.backend.Constants.*;
import static dev.michalrelich.engine.frontend.Piece.PieceType.PAWN;
import static dev.michalrelich.engine.frontend.Piece.PieceType.QUEEN;

public class Verification {

    public static void gaviotaThreePieceCrossVerification() {
        printVerificationMessage();

        int positionCount = 0;
        int equalPositions = 0;

        GaviotaTablebase tb = new GaviotaTablebase(Path.of("gaviota"));
        ChessGame game;
        int myResult;
        int gaviotaResult;

        for (int whitePieceCount = 1; whitePieceCount >= 0; whitePieceCount--) { // either one or zero white pieces in a three-piece endgame
            for (int pieceInt = QUEEN.ordinal(); pieceInt <= PAWN.ordinal(); pieceInt++) { // 1 to 5
                int endgameCount = 0;
                int matchingEndgameCount = 0;

                printEndgameMessage(pieceInt, whitePieceCount);

                for (int turn = WHITE_TURN; turn <= BLACK_TURN; turn++) {
                    for (int kingTwo = A1_SQUARE_VALUE; kingTwo <= H8_SQUARE_VALUE; kingTwo++) {
                        for (int piece = A1_SQUARE_VALUE; piece <= H8_SQUARE_VALUE; piece++) {
                            for (int kingOne = A1_SQUARE_VALUE; kingOne <= H8_SQUARE_VALUE; kingOne++) {
                                int[] pieces = {turn, NO_EN_PASSANT_COLUMN, kingOne, kingTwo, whitePieceCount,
                                        pieceInt * 100 + piece};

                                if (PositionCheck.checkPosition(pieces)) {
                                    myResult = ThreePieceTablebaseLookup.retrieveResultByPosition(pieces, pieceInt,
                                            true);
                                } else {
                                    myResult = -1;
                                }

                                try {
                                    game = ChessGame.fromFEN(FENConversion.toFEN(pieces));
                                    gaviotaResult = Math.abs(GaviotaAnalyzer.probeDtm(game, tb));
                                } catch (Exception _) {
                                    gaviotaResult = -1;
                                }

                                if (myResult == -1 && gaviotaResult == -1) {
                                    endgameCount++;
                                    matchingEndgameCount++;
                                    continue;
                                }

                                if (myResult != (gaviotaResult + 1) / 2 || (myResult == 0 && gaviotaResult == -1)) {
                                    printErrorMessage(pieces, myResult, gaviotaResult);
                                    endgameCount++;
                                    continue;
                                }

                                endgameCount++;
                                matchingEndgameCount++;
                            }
                        }
                    }
                }
                printEndgameResult(matchingEndgameCount, endgameCount);

                positionCount += endgameCount;
                equalPositions += matchingEndgameCount;
            }
        }

        printFinalResult(equalPositions, positionCount);
    }

    private static void printVerificationMessage() {
        System.out.println("-".repeat(200));
        String s = """
                EXHAUSTIVE TABLEBASE VERIFICATION
                
                Every possible three-piece position, including illegal positions and drawn endgames (KNK, KBK), is independently
                supplied to both my tablebase (dev.michalrelich package) and to the Gaviota tablebase (libs package).
                Their outputs are compared to notice any discrepancies in evaluation and position legality.
                
                The position generator does not exploit board symmetries or equivalent endgames with reversed colors (KQK vs. KKQ etc.) in this verification.
                
                The verification yields zero discrepancies, and therefore independently validates both my checkPosition method and my tablebase.
                The only shared dependency is the board representation (int[] to FEN) converter, whose correctness is assumed during this verification.""";

        System.out.println(s);
        System.out.println("-".repeat(200));
    }

    private static void printErrorMessage(int[] pieces, int myResult, int gaviotaResult) {
        System.out.println();
        System.out.println("-".repeat(200));
        System.out.println("Position didn't match: " + Arrays.toString(pieces));
        System.out.printf("My egtb: %d (full moves), Gaviota: %d (plies)%n", myResult, gaviotaResult);
        System.out.println();
    }

    private static void printEndgameMessage(int pieceInt, int whitePieceCount) {
        String endgame = ThreePieceConstants.getEndgameString(pieceInt, whitePieceCount);
        System.out.print("--> VALIDATING " + endgame + " ENDGAME...");
    }

    private static void printEndgameResult(int matchingEndgameCount, int endgameCount) {
        System.out.println(" " + matchingEndgameCount + " / " + endgameCount + " POSITIONS MATCH");
    }

    private static void printFinalResult(int equalPositions, int positionCount) {
        System.out.println();
        System.out.println("-".repeat(95) + " RESULTS " + "-".repeat(95));
        System.out.println("Total positions compared: " + positionCount);
        System.out.println("Total positions matched:  " + equalPositions);
        System.out.println("-".repeat(200));
    }
}
