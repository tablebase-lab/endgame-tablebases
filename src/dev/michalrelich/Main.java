package dev.michalrelich;

import dev.michalrelich.tablebase.three_piece.ThreePieceAlgorithm;
import dev.michalrelich.verification.Verification;

public class Main {

    // todo: do not touch the two classes in main anymore, check other classes for outdated comments, then only focus on Main, Lookup, benchmarks, frontend

    static void main() {
        ThreePieceAlgorithm.fullThreePieceGenerator(); // creates the EGTB files, if the files are already there it empties them and creates them again
        Verification.gaviotaThreePieceCrossVerification(); // verifies the EGTB files
    }
}
