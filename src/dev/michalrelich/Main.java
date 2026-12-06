package dev.michalrelich;

import dev.michalrelich.engine.backend.Constants;
import dev.michalrelich.tablebase.shared.Helpers;

public class Main {

    static void main() {
//        ThreePieceAlgorithm.fullThreePieceGenerator(); // creates the EGTB files, if the files are already there it empties them and creates them again
////        Verification.gaviotaThreePieceCrossVerification(); // verifies the EGTB files
//        System.out.println(Helpers.called);

        for (int i = 0; i <= 63; i++) {
            int turnedOne = Helpers.getFlippedPosByOne(i);
            int turnedTwo = Constants.BOARD_LENGTH * (1 + i % Constants.BOARD_LENGTH) - (i / Constants.BOARD_LENGTH + 1);
//            System.out.println(i + " turned: " + turnedOne);
//            System.out.println(i + " turned upgrade: " + (turnedTwo));

            if (turnedOne != turnedTwo) {
                System.out.println("Problem");
            }
        }
    }
}
