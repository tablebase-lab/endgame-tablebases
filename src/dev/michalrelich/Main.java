package dev.michalrelich;

import dev.michalrelich.tablebase.three_piece.ThreePieceAlgorithm;
import dev.michalrelich.tablebase.three_piece.ThreePieceConstants;
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;
import dev.michalrelich.tablebase.verification.Verification;

public class Main {

    // Every relevant method for this project is in this main class: the generation and verification of the tablebase, and position lookup.
    // Calling the methods triggers some information about them displayed in the console (along what they're built for).
    // Work is being done on a Swing application and a subsequent website based on it for a more interactive experience.

    /* Notes for the position lookup:
     -the EGTB ignores castling and move / half-move fields. Different values for these will not affect the result.
     -the result is DTM (in full moves), which is a positive number if it's a forced win for white, negative if for black (the turn doesn't matter)
     -depth to mate (DTM) is the exact number of moves needed to force checkmate from a given position with optimal play from both sides
    */

    // todo: implement benchmarks, frontend

    static void main() {
        ThreePieceAlgorithm.fullThreePieceGenerator(); // creates the EGTB files, if the files are already there it empties them and creates them again
        Verification.gaviotaThreePieceCrossVerification(); // verifies the EGTB files

        ThreePieceConstants.displayTablebaseStatistics(); // displays info about the endgames

        // Examples of position lookups

        String FEN = "8/8/8/k7/8/K7/6P1/8 b - - 0 1"; // longest KPK checkmate
        int result = ThreePieceTablebaseLookup.retrieveResultByFen(FEN);
        System.out.println(FEN + " --> mate in " + result + " moves (for white).");

        String FEN2 = "8/8/8/8/8/2k5/1R6/K7 w - - 0 1"; // longest KRK checkmate
        int result2 = ThreePieceTablebaseLookup.retrieveResultByFen(FEN2);
        System.out.println(FEN2 + " --> mate in " + result2 + " moves (for white).");

        String FEN3 = "8/8/3k4/8/8/8/6Q1/7K w - - 0 1"; // longest KQK checkmate
        int result3 = ThreePieceTablebaseLookup.retrieveResultByFen(FEN3);
        System.out.println(FEN3 + " --> mate in " + result3 + " moves (for white).");

//        Benchmarks.tablebaseBenchmark();
//
//        System.out.println(Benchmarks.fullTablebaseGeneration);
//        System.out.println(Benchmarks.tablebaseGenerationPerEndgame);
    }
}