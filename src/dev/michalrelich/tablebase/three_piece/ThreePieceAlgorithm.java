package dev.michalrelich.tablebase.three_piece;

import dev.michalrelich.engine.backend.Constants;
import dev.michalrelich.engine.backend.helper.Check;
import dev.michalrelich.engine.backend.move.MoveGenerator;
import dev.michalrelich.engine.backend.positioncheck.PositionCheck;
import dev.michalrelich.tablebase.shared.Helpers;

import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static dev.michalrelich.engine.backend.Constants.*;
import static dev.michalrelich.engine.frontend.Piece.PieceType.*;

public class ThreePieceAlgorithm {

    private static MappedByteBuffer KQK_MBB;
    private static MappedByteBuffer KRK_MBB;
    private static MappedByteBuffer KPK_MBB;

    public static void fullThreePieceGenerator() {
        printIntroMessage();

        FileZeroPopulator.fullThreePiece();

        KQK_MBB = initializeMBB(QUEEN.ordinal());
        KRK_MBB = initializeMBB(ROOK.ordinal());
        KPK_MBB = initializeMBB(PAWN.ordinal());

        int[] endgames = {QUEEN.ordinal(), ROOK.ordinal(), PAWN.ordinal()};

        for (int endgamePiece : endgames) {
            printEndgameMessage(endgamePiece);
            ThreePieceAlgorithm.KXKLoop(endgamePiece);
        }

        finalMessage();
    }

    public static void KXKLoop(int pieceInt) {
        MappedByteBuffer mappedByteBuffer = assignMBB(pieceInt);

        firstIteration(pieceInt, mappedByteBuffer);
        mainIteration(pieceInt, mappedByteBuffer);
    }

    // for some 4 piece endgames the iteration has to search for both white and black wins, right now it only searches for white wins
    public static void mainIteration(int pieceInt, MappedByteBuffer mappedByteBuffer) {

        for (int mateInXPlies = 2; mateInXPlies <= 64; mateInXPlies++) {
            printSearchMessage(mateInXPlies);
            int index = 0;
            for (int turn = WHITE_TURN; turn <= BLACK_TURN; turn++) {
                for (int kingTwo = A1_SQUARE_VALUE; kingTwo <= H8_SQUARE_VALUE; kingTwo++) {
                    for (int piece = A1_SQUARE_VALUE; piece <= H8_SQUARE_VALUE; piece++) {
                        for (int kingOne = A1_SQUARE_VALUE; kingOne <= H8_SQUARE_VALUE; kingOne++) { // king HAS to be here cuz of cached indexes
                            boolean proceed = pieceInt == PAWN.ordinal() ? Helpers.isLeftHalfKingPosition(kingOne) :
                                    Helpers.isEighthKingPosition(kingOne);

                            if (!proceed) continue;
                            int[] pieces = {turn, NO_EN_PASSANT_COLUMN, kingOne, kingTwo, 1, pieceInt * 100 + piece};

                            if (PositionCheck.checkPosition(pieces)) {
                                if (mappedByteBuffer.get(index) != 0 || turn % 2 != mateInXPlies % 2) {
                                    index++;
                                    continue;
                                }

                                if (searchForSolvedPlies(mateInXPlies, pieces, pieceInt, mappedByteBuffer)) {
                                    mappedByteBuffer.put(index, (byte) ((mateInXPlies + 1) / 2));
                                }

                                index++;
                            }
                        }
                    }
                }
            }
        }
    }

    public static boolean searchForSolvedPlies(int mateInXPlies, int[] pieces, int pieceInt, MappedByteBuffer mappedByteBuffer) {
        int[][] pieceMoves = dev.michalrelich.engine.backend.move.MoveGenerator.generateMoves(pieces);
        if (isACheckmateOrStalemate(pieceMoves)) return false;

        boolean isEven = mateInXPlies % 2 == 0;

        // the method calls for isOdd are about 100x more than for is even, around 6 million per ply
        if (isEven) {
            for (int[] movePos : pieceMoves) {
                if (movePos[0] == 0) break;

                movePos = Helpers.flipPos(movePos, pieceInt == PAWN.ordinal());

                int result = retrieveValueByPosition(movePos, pieceInt, mappedByteBuffer);
                if (result == -1) continue;

                boolean cantContinue = result == 0; // can't be even one 0 move we don't know
                if (cantContinue) return false;
            }
            return true;

        } else {
            if (pieces[TURN_INDEX] != Constants.WHITE_TURN) return false;
            for (int[] movePos : pieceMoves) {
                if (movePos[0] == 0) break;

                int result;
                boolean pawnPromotion = pieceInt == PAWN.ordinal() && movePos[Constants.DELIMITER_INDEX + 1] / 100 != PAWN.ordinal();
                int newPieceInt = pawnPromotion ? movePos[Constants.DELIMITER_INDEX + 1] / 100 : pieceInt;

                movePos = Helpers.flipPos(movePos, newPieceInt == 5);
                if (pawnPromotion) {
                    if (newPieceInt == BISHOP.ordinal() || newPieceInt == KNIGHT.ordinal()) continue; // draw

                    movePos = Helpers.flipPos(movePos, false);
                    MappedByteBuffer newMBB = assignMBB(newPieceInt);
                    result = retrieveValueByPosition(movePos, newPieceInt, newMBB);
                } else {
                    result = retrieveValueByPosition(movePos, pieceInt, mappedByteBuffer);
                }

                if (result == -1) continue;
                if (result == (mateInXPlies + 1) / 2 - 1) {
                    return true;
                }
            }
            return false;
        }
    }

    public static int retrieveValueByPosition(int[] position, int pieceInt, MappedByteBuffer mappedByteBuffer) {

        if (position[0] == 0) return 0; // stalemate, checkmate
        if (position.length <= 5) return 0; //  only two kings

        int index = ThreePieceTablebaseLookup.retrievePrecomputedIndexByPosition(position, pieceInt);
        if (index == -1) return 0;
        return retrieveResultByIndex(index, mappedByteBuffer);

    }

    public static int retrieveResultByIndex(int index, MappedByteBuffer mappedByteBuffer) {
        return mappedByteBuffer.get(index);
    }

    public static void firstIteration(int pieceInt, MappedByteBuffer mappedByteBuffer) {
        int index = 0;

        for (int turn = WHITE_TURN; turn <= BLACK_TURN; turn++) {
            for (int kingTwo = A1_SQUARE_VALUE; kingTwo <= H8_SQUARE_VALUE; kingTwo++) {
                for (int piece = A1_SQUARE_VALUE; piece <= H8_SQUARE_VALUE; piece++) {
                    for (int kingOne = A1_SQUARE_VALUE; kingOne <= H8_SQUARE_VALUE; kingOne++) {

                        boolean proceed = pieceInt == PAWN.ordinal() ? Helpers.isLeftHalfKingPosition(kingOne) :
                                Helpers.isEighthKingPosition(kingOne);
                        if (!proceed) continue;

                        int[] pieces = {turn, NO_EN_PASSANT_COLUMN, kingOne, kingTwo, 1, pieceInt * 100 + piece};
                        try {
                            if (PositionCheck.checkPosition(pieces)) {
                                writerForFirstIteration(pieces, index, mappedByteBuffer);
                                index++;
                            }
                        } catch (Exception _) {
                            System.out.println();
                        }
                    }
                }
            }
        }
    }

    public static void writerForFirstIteration(int[] pieces, int index, MappedByteBuffer mappedByteBuffer) {
        int[][] moves = MoveGenerator.generateMoves(pieces);

        if (isACheckmateOrStalemate(moves)) return; // would mean the position itself is a checkmate or stalemate

        for (int[] move : moves) {
            if (move[0] == 0) break;
            int[][] movesOfMoves = MoveGenerator.generateMoves(move); // we get 2 ply deep here

            if (isACheckmateOrStalemate(movesOfMoves) && Check.isInCheck(move) >= 1) { // runs isInCheck twice incl. in checkPosition
                mappedByteBuffer.put(index, (byte) 1);
                return;
            }
        }
    }

    public static boolean isACheckmateOrStalemate(int[][] moves) {
        return moves[0][0] == 0;
    }

    public static MappedByteBuffer initializeMBB(int pieceInt) {
        String name = ThreePieceConstants.getWhitePieceEndgameString(pieceInt);
        Path path = Path.of("data", "three_piece", name, name + ".bin");

        MappedByteBuffer mappedByteBuffer;

        try (FileChannel channel = FileChannel.open(path, StandardOpenOption.READ, StandardOpenOption.WRITE)) {
            mappedByteBuffer = channel.map(
                    FileChannel.MapMode.READ_WRITE, 0, 5 * 1024 * 1024) // 5 MiB
                    .load();
        } catch (IOException e) {
            throw new RuntimeException();
        }

        return mappedByteBuffer;
    }

    public static MappedByteBuffer assignMBB(int pieceInt) {
        MappedByteBuffer MBB = getMBB(pieceInt);

        if (MBB == null) {
            KQK_MBB = initializeMBB(QUEEN.ordinal());
            KRK_MBB = initializeMBB(ROOK.ordinal());
            KPK_MBB = initializeMBB(PAWN.ordinal());
        }

        MBB = getMBB(pieceInt);
        return MBB;
    }

    public static MappedByteBuffer getMBB(int pieceInt) {
        return switch (pieceInt) {
            case 1 -> KQK_MBB;
            case 2 -> KRK_MBB;
            case 5 -> KPK_MBB;
            default -> null;
        };
    }

    private static void printIntroMessage() {
        System.out.println("-".repeat(200));
        String s = """
                The endgame tablebase generator solves all three-piece positions by computing a necessary fraction of them.
                It stores the results in three binary (.bin) files in data.three_piece.(endgame).
                It works with a unique representation of the chess board through an integer array.
                
                The generator exploits eightfold symmetry for non-pawn endgames, twofold symmetry for pawn endgames and endgame symmetry
                (counting KQK and KKQ as the same endgame etc.). It only searches through endgames which are not automatic draws (KQK, KRK, KPK),
                and also searches only for white wins, since all three of the searched endgames can only be won with white.
                
                It searches for mates in up to 64 plies (longest forced checkmate in a three-piece endgame is 56 plies in KPK).
                
                These results (stored as DTM in full moves) can be retrieved by accessing the byte at offset n byte
                in the corresponding file, where n is the index of the position as determined by the generator's indexing function.
                Position retrieval (for every legal three-piece position in the game) is handled by the ThreePieceTablebaseLookup class.
                
                The total position count actually evaluated within each endgame:
                KQK --> %s
                KRK --> %s
                KPK --> %s
                """.formatted(ThreePieceConstants.KQK_POSITIONS_AFTER_SYMMETRY,
                ThreePieceConstants.KRK_POSITIONS_AFTER_SYMMETRY, ThreePieceConstants.KPK_POSITIONS_AFTER_SYMMETRY);

        System.out.println(s);
    }

    private static void printEndgameMessage(int pieceInt) {
        System.out.println("-".repeat(200));
        String endgame = ThreePieceConstants.getWhitePieceEndgameString(pieceInt);
        System.out.println("NOW GENERATING " + endgame + " ENDGAME");
        System.out.println("-".repeat(200));
    }

    private static void printSearchMessage(int mateInXPlies) {
        System.out.println("Searching for mate in " + mateInXPlies + " plies...");
    }

    private static void finalMessage() {
        System.out.println("-".repeat(200));
        System.out.println("FINISHED GENERATING THE TABLEBASE");
        System.out.println("-".repeat(200));
    }
}