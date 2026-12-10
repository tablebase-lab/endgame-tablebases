package dev.michalrelich.tablebase.benchmarks;

import dev.michalrelich.tablebase.shared.Helpers;
import dev.michalrelich.tablebase.three_piece.IndexPrecomputer;
import dev.michalrelich.tablebase.three_piece.ThreePieceAlgorithm;
import dev.michalrelich.tablebase.three_piece.ThreePieceConstants;
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;

import java.nio.MappedByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Benchmarks {

    public static final int DEFAULT_TEST_NUMBER = 10;
    public static final List<Double> fullTablebaseGeneration = new ArrayList<>(DEFAULT_TEST_NUMBER);
    public static final List<List<Double>> tablebaseGenerationPerEndgame
        = List.of(
            new ArrayList<>(DEFAULT_TEST_NUMBER),
            new ArrayList<>(DEFAULT_TEST_NUMBER),
            new ArrayList<>(DEFAULT_TEST_NUMBER)
        );

    public static final List<List<Double>> indexRetrievalComparison =
            List.of(
                    new ArrayList<>(DEFAULT_TEST_NUMBER),
                    new ArrayList<>(DEFAULT_TEST_NUMBER)
            );

    private static volatile int sink; // prevent DCE

    public static void warmedUpTablebaseBenchmarks() {
        int[] pieceInts = {1, 2, 5};

        // warmup
        for (int i = 0; i < DEFAULT_TEST_NUMBER; i++) {
            System.out.println("-".repeat(200));
            System.out.println("Warmup number " + i);
            System.out.println("-".repeat(200));
            resetTablebases();
            for (int pieceInt : pieceInts) {
                ThreePieceAlgorithm.KXKLoop(pieceInt);
            }
        }

        for (int i = 0; i < DEFAULT_TEST_NUMBER; i++) {
            System.out.println("-".repeat(200));
            System.out.println("Test number " + i);
            System.out.println("-".repeat(200));
            resetTablebases();
            double totalTime = 0;
            for (int j = 0; j < pieceInts.length; j++) {
                long start = System.nanoTime();
                ThreePieceAlgorithm.KXKLoop(pieceInts[j]);
                double result = (System.nanoTime() - start) / 1_000_000_000.0;
                tablebaseGenerationPerEndgame.get(j).add(result);
                totalTime += result;
            }
            fullTablebaseGeneration.add(totalTime);
        }

        System.out.println("Full tablebase generation (seconds): " + fullTablebaseGeneration);
        System.out.println("Tablebase generation per endgame (KQK, KRK, KPK; seconds): " + tablebaseGenerationPerEndgame);
    }

    public static void resetTablebases() {
        int[] pieceInts = {1, 2, 5};

        for (int pieceInt : pieceInts) {
            MappedByteBuffer MBB = ThreePieceAlgorithm.assignMBB(pieceInt);
            for (int i = 0; i < MBB.capacity(); i++) {
                MBB.put(i, (byte) 0);
            }
        }
    }

    public static void coldTablebaseBenchmark() {
        resetTablebases();

        int[] pieceInts = {1, 2, 5};

        List<Double> results = new ArrayList<>(3);

        double indexStart = System.nanoTime();
        int[][][][] arr = IndexPrecomputer.indexes;
        double indexResult = (System.nanoTime() - indexStart) / 1_000_000_000.0;

        double totalTime = 0;
        for (int pieceInt : pieceInts) {
            long start = System.nanoTime();
            ThreePieceAlgorithm.KXKLoop(pieceInt);
            double result = (System.nanoTime() - start) / 1_000_000_000.0;
            results.add(result);
            totalTime += result;
        }

        System.out.println("Index precomputing (seconds): " + indexResult);

        int i = 0;
        for (int pieceInt : pieceInts) {
            System.out.println(ThreePieceConstants.getEndgameString(pieceInt, 1) + " generation (seconds): " + results.get(i));
            i++;
        }

        System.out.println("Full tablebase generation (seconds): " + totalTime);
        System.out.println("Full tablebase generation with index precomputing (seconds): " + (totalTime + indexResult));
    }

    public static void measureIndexMethods() {
        Random r = new Random();

        // warmup
        for (int test = 1; test <= 5; test++) {
            System.out.println("-".repeat(200));
            System.out.println("WARMUP NUMBER " + test);
            System.out.println("-".repeat(200));
            for (int testNumber = 100; testNumber <= 100_000; testNumber *= 10) {
                int pieceType = -1;
                int[][] positions = new int[testNumber][];
                for (int i = 0; i < testNumber; i++) {
                    int turn = r.nextInt(1, 3);
                    int whiteKingPos;
                    do {
                        whiteKingPos = r.nextInt(0, 28);
                    } while (!Helpers.isEighthKingPosition(whiteKingPos));

                    int blackKingPos = r.nextInt(64);
                    int whitePieceNumber = r.nextInt(0, 2);
                    pieceType = new int[]{1, 2, 5}[r.nextInt(0, 3)];
                    int piecePos = r.nextInt(64);

                    int[] position = {turn, 8, whiteKingPos, blackKingPos, whitePieceNumber, pieceType * 100 + piecePos};
                    positions[i] = position;
                }

                for (int[] position : positions) {
                    sink = ThreePieceTablebaseLookup.retrievePrecomputedIndexByPosition(position, pieceType);
                }

                for (int[] position : positions) {
                    sink = ThreePieceTablebaseLookup.retrieveIndexByPosition(position, pieceType);
                }

            }
        }

        for (int test = 1; test <= 5; test++) {
            System.out.println("-".repeat(200));
            System.out.println("TEST NUMBER " + test);
            System.out.println("-".repeat(200));
            for (int testNumber = 100; testNumber <= 100_000; testNumber *= 10) {
                int pieceType = -1;
                int[][] positions = new int[testNumber][];
                for (int i = 0; i < testNumber; i++) {
                    int turn = r.nextInt(1, 3);
                    int whiteKingPos;
                    do {
                        whiteKingPos = r.nextInt(0, 28);
                    } while (!Helpers.isEighthKingPosition(whiteKingPos));

                    int blackKingPos = r.nextInt(64);
                    int whitePieceNumber = r.nextInt(0, 2);
                    pieceType = new int[]{1, 2, 5}[r.nextInt(0, 3)];
                    int piecePos = r.nextInt(64);

                    int[] position = {turn, 8, whiteKingPos, blackKingPos, whitePieceNumber, pieceType * 100 + piecePos};
                    positions[i] = position;
                }

                long start = System.nanoTime();
                for (int[] position : positions) {
                    sink = ThreePieceTablebaseLookup.retrievePrecomputedIndexByPosition(position, pieceType);
                }
                double result = (System.nanoTime() - start) / 1_000_000_000.0;
                System.out.println("Precomputed time (seconds) for " + testNumber + " random positions: " + result);

                start = System.nanoTime();
                for (int[] position : positions) {
                    sink = ThreePieceTablebaseLookup.retrieveIndexByPosition(position, pieceType);
                }
                result = (System.nanoTime() - start) / 1_000_000_000.0;
                System.out.println("Non-precomputed time (seconds) for " + testNumber + " random positions: " + result);
            }
        }
    }

}
