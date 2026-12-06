package dev.michalrelich.tablebase.three_piece;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class FileZeroPopulator {

    public static void threePiece(int pieceInt) {

        String fileName = ThreePieceConstants.getWhitePieceEndgameString(pieceInt);

        int totalBytes = ThreePieceConstants.KXKPositions(pieceInt);
        int bufferSize = 5*1024; // 5 KiB
        int iterations = totalBytes / bufferSize;

        int remainder = totalBytes % bufferSize;
        byte[] byteArr = new byte[bufferSize];

        try (FileOutputStream fileOut = new FileOutputStream(String.format("%1$s/%2$s/%2$s.bin",
                ThreePieceConstants.THREE_PIECE_PATH, fileName))) {

            BufferedOutputStream bufferedOut = new BufferedOutputStream(fileOut);

            for (int i = 0; i < iterations; i++) {
                bufferedOut.write(byteArr);
            }

            byte[] remainderArr = new byte[remainder];
            bufferedOut.write(remainderArr);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void fullThreePiece() {
        int[] pieceInts = {1, 2, 5};

        for (int pieceInt : pieceInts) {
            threePiece(pieceInt);
        }
    }
}
