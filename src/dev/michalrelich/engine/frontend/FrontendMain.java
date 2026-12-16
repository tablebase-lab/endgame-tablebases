package dev.michalrelich.engine.frontend;

public class FrontendMain {

    static void main() {
//        System.out.println(ThreePieceEGTBOutput.result("8/8/8/k7/8/K7/6P1/8 b - - 0 1"));
//        System.out.println(ThreePieceEGTBOutput.sideToMove("8/8/8/k7/8/K7/6P1/8 w - - 0 1"));

//        App app = new App();
//        app.launch();

        System.out.println(ThreePieceEGTBOutput.threeBestMoves("8/8/8/8/k7/3KQ3/8/8 w - - 0 1"));
    }
}
