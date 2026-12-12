package dev.michalrelich.engine.frontend;

import dev.michalrelich.engine.boardconversions.FENConversion;

public class FrontendMain {

    static void main() {
        Board b = FENConversion.FENToBoard("8/8/8/k7/8/K7/4PPP1/8 b - - 0 1");
        b.launchApp();
    }
}
