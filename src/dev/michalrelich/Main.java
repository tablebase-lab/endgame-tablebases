package dev.michalrelich;

import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;

public class Main {

    // Every relevant method for this project is in this main class: the generation and verification of the tablebase, and position lookup.
    // Calling the methods triggers some information about them displayed in the console (along what they're built for).
    // Work is being done on a Swing application and a subsequent website based on it for a more interactive experience.

    // todo: do not touch the two classes in main anymore, only focus on Main, Lookup, benchmarks, frontend

    static void main() {
//        ThreePieceAlgorithm.fullThreePieceGenerator(); // creates the EGTB files, if the files are already there it empties them and creates them again
//        Verification.gaviotaThreePieceCrossVerification(); // verifies the EGTB files

        // System.out.println(EGTBConstants.three_piece_endgame_count());

        String FEN = "8/8/8/k7/8/K7/6P1/8 b - - 0 1"; // the EGTB ignores castling and move / half-move fields
        int result = ThreePieceTablebaseLookup.retrieveResultByFen(FEN);
        System.out.println(result);

        String FEN2 = "8/2P5/8/8/8/8/8/2K1k3 b - - 0 1";
        int result2 = ThreePieceTablebaseLookup.retrieveResultByFen(FEN2);
        System.out.println(result2);
    }
}
