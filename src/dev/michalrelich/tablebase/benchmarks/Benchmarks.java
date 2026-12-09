package dev.michalrelich.tablebase.benchmarks;

import dev.michalrelich.tablebase.three_piece.ThreePieceAlgorithm;

import java.util.ArrayList;
import java.util.List;

public class Benchmarks {

    public static final int DEFAULT_TEST_NUMBER = 5;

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

    public static void tablebaseBenchmark() {
        int[] pieceInts = {1, 2, 5};

        // warmup
        for (int i = 0; i <= 5; i++) {
            for (int pieceInt : pieceInts) {
                ThreePieceAlgorithm.KXKLoop(pieceInt);
            }
        }

        for (int i = 0; i <= 10; i++) {
            double totalTime = 0;
            for (int j = 0; j < pieceInts.length; j++) {
                double start = System.nanoTime();
                ThreePieceAlgorithm.KXKLoop(pieceInts[j]);
                double result = (System.nanoTime() - start) / 1_000_000_000.0;
                tablebaseGenerationPerEndgame.get(j).add(result);
                totalTime += result;
            }
            fullTablebaseGeneration.add(totalTime);
        }
    }
}
