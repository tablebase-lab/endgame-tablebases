package dev.michalrelich.verification;

import JCB.api.ChessGame;
import JCB.api.GaviotaAnalyzer;
import JCB.api.gaviota.GaviotaTablebase;
import dev.michalrelich.engine.backend.positioncheck.PositionCheck;
import dev.michalrelich.engine.boardconversions.FENConversion;
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;

import java.nio.file.Path;
import java.util.Arrays;

public class Verification {

    public static void gaviotaThreePieceCrossVerification() {
        System.out.println("-".repeat(200));
        String s = """
                Exhaustive tablebase verification
                
                Every possible three-piece position, including illegal positions and drawn endgames (KNK, KBK), is independently
                supplied to both my tablebase (dev.michalrelich package) and to the Gaviota tablebase (libs package).
                Their outputs are compared to notice any discrepancies in evaluation and position legality.
                
                The position generator does not exploit board symmetries or equivalent endgames with reversed colors (KQK vs. KKQ etc.) in this verification.
                
                The verification yields zero discrepancies, and therefore independently validates both my checkPosition method and my tablebase.
                The only shared dependency is the board representation (int[] to FEN) converter, whose correctness is assumed during this verification.""";

        System.out.println(s);

        int positionCount = 0;
        int equalPositions = 0;

        GaviotaTablebase tb = new GaviotaTablebase(Path.of("gaviota"));
        ChessGame game;
        int myResult;
        int gaviotaResult;

        for (int whitePieceCount = 0; whitePieceCount <= 1; whitePieceCount++) {
            for (int pieceInt = 1; pieceInt <= 5; pieceInt++) {
                for (int turn = 1; turn <= 2; turn++) {
                    for (int kingTwo = 0; kingTwo <= 63; kingTwo++) {
                        for (int piece = 0; piece <= 63; piece++) {
                            for (int kingOne = 0; kingOne <= 63; kingOne++) {
                                int[] pieces = {turn, 8, kingOne, kingTwo, whitePieceCount, pieceInt * 100 + piece};

                                if (PositionCheck.checkPosition(pieces)) {
                                    myResult = ThreePieceTablebaseLookup.retrieveResultByPosition(pieces, pieceInt, true);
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
                                    positionCount++;
                                    equalPositions++;
                                    continue;
                                }

                                if (myResult != (gaviotaResult + 1) / 2) {
                                    System.out.println("-".repeat(200));
                                    System.out.println("Position didn't match: " + Arrays.toString(pieces));
                                    System.out.printf("My egtb: %d, Gaviota: %d%n", myResult, gaviotaResult);
                                    positionCount++;
                                    continue;
                                }
                                positionCount++;
                                equalPositions++;
                            }
                        }
                    }
                }
            }
        }

        System.out.println();
        System.out.println("-".repeat(95) + " RESULTS " + "-".repeat(95));
        System.out.println("Total positions compared: " + positionCount);
        System.out.println("Total positions matched: " + equalPositions);
        System.out.println("-".repeat(200));
    }
}
