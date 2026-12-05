package dev.michalrelich.engine.backend.positioncheck;

// GaussGenerator will generate a number with the correct digits (INCLUDING REPEATING ONES)
// CLASS DOESN'T VALIDATE EN PASSANTS


import dev.michalrelich.engine.backend.Constants;
import dev.michalrelich.engine.backend.helper.Check;

public class PositionCheck {

    public static boolean checkPosition(int[] pieces) {
        return kingsCheck(pieces) && pawnsCheck(pieces) &&  piecesOnSameSquareCheck(pieces) && checkCheck(pieces);
    }

    // checks for pieces on same square
    public static boolean piecesOnSameSquareCheck(int[] pieces) {
        for (int i = Constants.WHITE_KING_INDEX; i < pieces.length; i++) {
            if (Constants.skipNonPositionIndex(i)) continue;
            for (int j = Constants.BLACK_KING_INDEX; j < pieces.length; j++) {
                if (Constants.skipNonPositionIndex(j)) continue;
                if (pieces[i] % 100 == pieces[j] % 100 && i != j) return false;
            }
        }

        return true;
    }

    private static boolean kingsCheck(int[] pieces) {
        int kingOne = pieces[Constants.WHITE_KING_INDEX];
        int kingTwo = pieces[Constants.BLACK_KING_INDEX];

        return !DirectionCheck.king(kingOne, kingTwo);
    }

    private static boolean pawnsCheck(int[] pieces) {
        for (int i = Constants.DELIMITER_INDEX + 1; i < pieces.length; i++) {
            if ((pieces[i] / 100) != 5) {
                continue;
            }

            if (pieces[i] % 100 < 8 || pieces[i] % 100 >= 56) return false;
        }

        return true;
    }

    private static boolean checkCheck(int[] pieces) {
        return Check.isInCheck(pieces) != -1;
    }
}
