package dev.michalrelich.engine.backend.helper;

import static dev.michalrelich.engine.backend.Constants.*;

public class GaussHelper {

    public static final long[] POW10 = {
            1L, 10L, 100L, 1000L, 10000L, 100000L, 1000000L, 10000000L,
            100000000L, 1000000000L, 10000000000L, 100000000000L, 1000000000000L,
            10000000000000L, 100000000000000L, 1000000000000000L, 10000000000000000L,
            100000000000000000L, 1000000000000000000L
    };
    // helpers designed for the chess tablebase. used for POSITIVE + ZERO longs only.

    public static long getLongByIndex(long number, int beginIndex, int endIndex) { // end is non-inclusive
        int length = getLongLength(number);

        assert !(beginIndex < 0 || beginIndex >= endIndex || endIndex > length + 1):
                "Invalid index: " + beginIndex + ", " + endIndex;

        number = number % (POW10[length - beginIndex]);
        number = number / (POW10[length - endIndex]);

        return number;
    }

    public static long getLongByIndex(long number, int beginIndex) {
        return getLongByIndex(number, beginIndex, getLongLength(number));
    }

    public static int getLongLength(long number) {
        assert number >= 0: "Negative number: " + number;

        int digitCount = 1;

        while (true) {
            number /= 10;
            if (number == 0) break;

            digitCount++;
        }

        return digitCount;
    }

    // methods below work for backend created longs and int[] from those - NO validation

    public static int[] getPiecesArr(long number) {
        int length = getLongLength(number);

        int[] arr = new int[LEAST_POSSIBLE_ARRAY_SIZE + (length - LEAST_POSSIBLE_ARRAY_SIZE) / ADDITIONAL_PIECE_LENGTH];
        // 2 kings + turn + en passant col + delimiter + the optional pieces
        // for fewer pieces is a smaller array because a larger array won't ever occur from the position anyway (can't spawn pieces)

        arr[TURN_INDEX] = (int) GaussHelper.getLongByIndex(number, TURN_BEGIN, TURN_END);
        arr[EN_PASSANT_INDEX] = (int) GaussHelper.getLongByIndex(number, EN_PASSANT_BEGIN, EN_PASSANT_END);
        arr[WHITE_KING_INDEX] = (int) GaussHelper.getLongByIndex(number, WHITE_KING_BEGIN, WHITE_KING_END);
        arr[BLACK_KING_INDEX] = (int) GaussHelper.getLongByIndex(number, BLACK_KING_BEGIN, BLACK_KING_END);
        arr[DELIMITER_INDEX] = (int) GaussHelper.getLongByIndex(number, DELIMITER_BEGIN, DELIMITER_END);

        int j = DELIMITER_INDEX + 1;
        for (int i = DELIMITER_END; i < length; i += ADDITIONAL_PIECE_LENGTH) {
            arr[j] = (int) GaussHelper.getLongByIndex(number, i, i + ADDITIONAL_PIECE_LENGTH);
            j++;
        }

        return arr;
    }

    public static long longFromArr(int[] pieces) {
        long gauss = 0;
        gauss += pieces[TURN_INDEX];

        gauss *= POW10[EN_PASSANT_END - EN_PASSANT_BEGIN];
        gauss += pieces[EN_PASSANT_INDEX];

        gauss *= POW10[WHITE_KING_END - WHITE_KING_BEGIN];
        gauss += pieces[WHITE_KING_INDEX];

        gauss *= POW10[BLACK_KING_END - BLACK_KING_BEGIN];
        gauss += pieces[BLACK_KING_INDEX];

        gauss *= POW10[DELIMITER_END - DELIMITER_BEGIN];
        gauss += pieces[DELIMITER_INDEX];

        for (int i = DELIMITER_INDEX + 1; i < pieces.length; i++) {

            int piece = pieces[i];
            if (piece == 0) continue;

            int length = GaussHelper.getLongLength(piece);

            gauss *= POW10[length];
            gauss += piece;
        }

        return gauss;
    }

}
