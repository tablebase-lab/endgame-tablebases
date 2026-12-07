package dev.michalrelich.tablebase.benchmarks;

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
}
