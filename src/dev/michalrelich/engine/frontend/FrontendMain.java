package dev.michalrelich.engine.frontend;

import dev.michalrelich.engine.frontend.ThreePieceEGTBOutput.MoveDTM;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;


public class FrontendMain {

    static void main() {
//        System.out.println(ThreePieceEGTBOutput.result("8/8/8/k7/8/K7/6P1/8 b - - 0 1"));
//        System.out.println(ThreePieceEGTBOutput.sideToMove("8/8/8/k7/8/K7/6P1/8 w - - 0 1"));

//        App app = new App();
//        app.launch();

//        int[] arr = {1,8,19,24,1,120};
//        int[] pos = {2,8,18,24,1,120};
//
//        String move = ExtractMoveThreePiece.extractMove(arr, pos);
//
//        System.out.println(move);

//        ThreePieceEGTBOutput.threeBestMoves("8/8/8/8/k7/3KQ3/8/8 w - - 0 1");

        Random random = new Random();
        ArrayList<MoveDTM> moves = new ArrayList<>();

        String pieces = "QK";

        for (int i = 0; i < 40; i++) {
            char piece = pieces.charAt(random.nextInt(pieces.length()));
            char file = (char) ('a' + random.nextInt(8));
            int rank = random.nextInt(8) + 1;
            int dtm = random.nextInt(31) - 15;

            moves.add(new MoveDTM("" + piece + file + rank, dtm));
        }

        moves.sort(Comparator.reverseOrder());

        for (MoveDTM m : moves) {
            System.out.println(m.move() + " = " + m.result());
        }
    }
}
