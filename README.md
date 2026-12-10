
# Endgame Tablebases

An independent Java project exploring **endgame tablebases, retrograde analysis, efficient position indexing, computational optimization, and the mathematical structure of endgames across the chess family**.

I developed the chess logic and tablebase generator from scratch, without relying on an existing chess engine or tablebase generation library. The resulting three-piece chess tablebase has been exhaustively cross-verified against Gaviota, an independent reference tablebase.

**Current status (December 2026):** I consider the three-piece Western chess tablebase backend finished. Generation, position lookup, exhaustive verification, and performance benchmarking are complete. The remaining work for this part of the project is the implementation of an interactive graphical interface in Java Swing and its subsequent adaptation into a website. Afterward, I intend to move on to three-piece endgames in chaturanga.

## Results at a Glance

| Metric | Result |
| --- | ---: |
| Three-piece position configurations considered | 5,242,880 |
| Legal positions | 3,891,168 |
| Illegal positions | 1,351,712 |
| Positions explicitly computed and stored | 285,553 |
| Reduction relative to all candidate positions | 94.55% |
| Reduction relative to legal positions | 92.66% |
| Candidate position space reduction factor | 18.36× |
| Gaviota cross-verification agreement | **100%** |
| Verification discrepancies | **0** |
| Longest forced checkmate | 28 moves (KPK) |
| Logical tablebase payload | 278.86 KiB |
| Logical storage per indexed position | 1 byte |
| Median index precomputation time | 37.425 s |
| Median generation time excluding precomputation | 30.130 s |
| Median generation time including precomputation | **67.330 s** |
| Measured indexing speedup (100,000 positions) | **6,448×** |
| Precomputed indexing latency | Approximately 273 ns |
| Equivalent precomputed indexing throughput | 3.66 million operations/s |
| Indexing calls during complete generation | 23,390,981 |
| Raw precomputed index array payload | 96 KiB |
| Estimated precomputation break-even point | 21,255 operations |
| Historical estimated generation speedup | **Approximately 18,600×** |

The historical generation speedup compares an estimated runtime of approximately 348 hours for the original implementation with the current measured median runtime of 67.330 seconds, including index precomputation.

Although the historical speedup remains speculative, the experimentally measured indexing speedup of approximately 6,448×, together with other optimizations introduced throughout development, provides evidence that an overall improvement of this magnitude is computationally plausible.

The historical speedup and the directly measured indexing speedup are distinct metrics. Their methodology and limitations are discussed in the performance section.

## Contents

- [What Is an Endgame Tablebase?](#what-is-an-endgame-tablebase)
- [Scope and Features](#scope-and-features)
- [Position Space and Symmetry](#position-space-and-symmetry)
- [Retrograde Analysis](#retrograde-analysis)
- [Position Representation and Indexing](#position-representation-and-indexing)
- [Binary Storage](#binary-storage)
- [Distance-to-Mate Statistics](#distance-to-mate-statistics)
- [Exhaustive Verification](#exhaustive-verification)
- [Performance and Benchmarking](#performance-and-benchmarking)
- [Getting Started](#getting-started)
- [Tutorial: Using Main.java](#tutorial-using-mainjava)
- [Repository Structure](#repository-structure)
- [Roadmap and Research Goals](#roadmap-and-research-goals)
- [Acknowledgements and License](#acknowledgements-and-license)

## What Is an Endgame Tablebase?

An **endgame tablebase (EGTB)** is a database containing precomputed results for chess positions with a limited number of pieces.

Rather than estimating which side is better, as a conventional chess evaluation function would, a tablebase records the outcome of a position under optimal play within its ruleset and evaluation metric.

This project uses **distance to mate (DTM)**: the number of moves required to force checkmate when the winning side attempts to achieve the shortest possible mate and the defending side attempts to delay it as long as possible.

A *ply* represents one move by one player, whereas a full move consists of two plies. Internally, the generation algorithm searches through increasing mate distances in plies, while the tablebase stores DTM values in full moves using:

```java
(plies + 1) / 2
```

The number of possible chess positions grows rapidly as additional pieces are introduced. Consequently, generating and storing complete tablebases becomes a computational challenge involving several areas of computer science:

- Exhaustive enumeration.
- Graph-based and retrograde algorithms.
- Minimax reasoning.
- Combinatorics.
- Symmetry reduction.
- Efficient data representation.
- Position indexing.
- Memory and file-access optimization.

This project investigates how these techniques can be combined to make exhaustive endgame computation more practical, while also providing a foundation for comparative research across games in the chess family.

## Scope and Features

The completed tablebase covers Western chess positions containing exactly three pieces: a white king, a black king, and one additional piece of either color.

| Endgame | Material | Treatment |
| --- | --- | --- |
| KQK / KKQ | King and queen against king | Explicitly generated |
| KRK / KKR | King and rook against king | Explicitly generated |
| KPK / KKP | King and pawn against king | Explicitly generated, including promotion |
| KBK / KKB | King and bishop against king | Automatically drawn |
| KNK / KKN | King and knight against king | Automatically drawn |

The project currently includes:

- **Chess backend:** Custom position representation, legality checking, legal move generation, check detection, pawn promotion, and en passant logic.
- **FEN conversion:** Conversion between standard Forsyth–Edwards Notation and the internal integer-array representation.
- **Retrograde analysis:** Exhaustive generation of queen, rook, and pawn endgame tablebases.
- **Symmetry reduction:** Board rotations, reflections, and color equivalence to eliminate redundant computation and storage.
- **Position indexing:** Conventional sequential indexing and an optimized precomputed indexing approach.
- **Binary storage:** Tablebase files accessed using Java's memory-mapped file functionality.
- **Exhaustive verification:** Independent comparison of all 5,242,880 candidate configurations against Gaviota.
- **Performance benchmarking:** Empirical measurement of generation time, indexing performance, and precomputation costs.
- **Graphical interface:** An initial Java Swing chessboard viewer, with a complete interactive tablebase frontend planned.

The tablebase uses DTM rather than DTZ (distance to zeroing move). Castling rights and the half-move and full-move counters supplied in FEN are ignored.

The project is not intended to serve as a general-purpose chess engine or a complete tablebase for positions containing four or more pieces at its current stage.

## Position Space and Symmetry

### Counting Candidate Positions

Before legality filtering or symmetry reduction, a three-piece chess position can be described by:

- 64 possible squares for the white king.
- 64 possible squares for the black king.
- 64 possible squares for the additional piece.
- Five possible additional piece types: queen, rook, bishop, knight, or pawn.
- Two possible colors for the additional piece.
- Two possible sides to move.

The resulting candidate position space is:

```text
64³ × 5 × 2 × 2 = 5,242,880
```

This intentionally includes illegal configurations, such as overlapping pieces, adjacent kings, and positions violating other chess legality constraints.

After legality filtering, the position space contains **3,891,168 legal configurations**.

### Symmetry Reduction

A considerable portion of the position space consists of configurations that are mathematically equivalent under transformations of the chessboard.

The tablebase exploits these equivalences rather than independently computing and storing their results.

#### Eightfold Symmetry in Pawnless Endgames

In queen and rook endgames, rotations and reflections preserve the relevant movement rules.

The stronger side's king can therefore be restricted to a ten-square triangular representative region:

```text
8  . . . . . . . .
7  . . . . . . . .
6  . . . . . . . .
5  . . . . . . . .
4  . . . X . . . .
3  . . X X . . . .
2  . X X X . . . .
1  X X X X . . . .

   a b c d e f g h
```

Positions outside this region are transformed into their corresponding representative positions before indexing and lookup.

#### Twofold Symmetry in Pawn Endgames

Pawn movement is directional, so arbitrary rotations and reflections do not preserve equivalent pawn positions.

For same-color pawn endgames, the stronger side's king is restricted to the left half of the chessboard, using horizontal reflection across the central vertical axis.

```text
8  X X X X . . . .
7  X X X X . . . .
6  X X X X . . . .
5  X X X X . . . .
4  X X X X . . . .
3  X X X X . . . .
2  X X X X . . . .
1  X X X X . . . .

   a b c d e f g h
```

#### Color Equivalence

Positions containing an additional black piece are transformed into corresponding white-extra-piece positions through color reversal and the appropriate board transformation.

This removes the need to maintain separate tablebases for both colors.

#### Automatically Drawn Material Classes

King and bishop against king and king and knight against king cannot produce forced checkmate.

Consequently, these endgames are handled directly as draws and do not require explicit tablebase storage.

### Final Position Space

| Position-space stage | Count | Share of original candidates |
| --- | ---: | ---: |
| Original candidate configurations | 5,242,880 | 100.00% |
| Legal configurations | 3,891,168 | 74.22% |
| Illegal configurations | 1,351,712 | 25.78% |
| Explicitly stored configurations | 285,553 | 5.45% |

The explicitly generated tablebases contain:

| Endgame | Stored positions |
| --- | ---: |
| KQK | 57,557 |
| KRK | 62,320 |
| KPK | 165,676 |
| **Total** | **285,553** |

Through the combined effects of legality filtering, board symmetry, color equivalence, and the exclusion of automatically drawn material classes, only **5.45% of the original candidate position space** requires explicit computation and storage.

This corresponds to:

- **94.55% reduction** relative to the original candidate position space.
- **92.66% reduction** relative to the legal position space.
- Approximately **18.36× fewer entries** than the original candidate count.
- Approximately **13.63× fewer entries** than the legal position count.

These reductions describe the combined effects of the techniques above, rather than the effect of board symmetry alone.

The symmetry transformations are implemented in [`Helpers.java`](src/dev/michalrelich/tablebase/shared/Helpers.java).

The position counts and statistical methods are contained in [`ThreePieceConstants.java`](src/dev/michalrelich/tablebase/three_piece/ThreePieceConstants.java).

## Retrograde Analysis

Retrograde analysis solves positions by working backward from known outcomes.

Rather than independently searching forward from every possible position until checkmate is reached, the generator uses already-solved successor positions to determine the results of additional positions.

The implementation is contained in [`ThreePieceAlgorithm.java`](src/dev/michalrelich/tablebase/three_piece/ThreePieceAlgorithm.java).

The generation process consists of the following stages:

1. Prepare zero-initialized binary tablebase files.
2. Initialize the necessary position-indexing data.
3. Enumerate legal, symmetry-reduced positions.
4. Identify positions in which checkmate can be delivered in one ply.
5. Iterate through increasing mate distances.
6. Determine additional solved positions using previously computed results.
7. Store the resulting DTM values at their corresponding position indices.

The algorithm follows the minimax principle underlying distance-to-mate computation:

- The winning side attempts to minimize the distance to checkmate.
- The defending side attempts to maximize the distance to checkmate or escape into a drawn position.

The generator searches through mate distances up to **64 plies**.

The longest forced checkmate encountered in the three-piece tablebase is **28 full moves**, occurring in KPK.

### Generation Dependencies

The endgames are generated in the following order:

```text
KQK → KRK → KPK
```

Queen and rook endgames are generated first because the pawn endgame depends on their results when a pawn promotes.

Promotion to a queen or rook allows the generator to retrieve the corresponding result from an already-generated tablebase. Promotion to a bishop or knight is treated as drawn within the three-piece setting.

## Position Representation and Indexing

### Internal Position Representation

The chess backend uses a custom integer-array representation.

For a three-piece position, the array has the following structure:

```text
[
    sideToMove,
    enPassantColumn,
    whiteKingPosition,
    blackKingPosition,
    whiteExtraPieceCount,
    encodedExtraPiece
]
```

| Field | Encoding |
| --- | --- |
| Side to move | `1` for White, `2` for Black |
| En passant column | `0`–`7` for files a–h, `8` for none |
| Square | `0` for a1 through `63` for h8 |
| White extra-piece count | `1` if the additional piece is white, `0` otherwise |
| Encoded additional piece | `100 × pieceType + square` |

Piece types are encoded as follows:

| Piece | Integer identifier |
| --- | ---: |
| Queen | 1 |
| Rook | 2 |
| Bishop | 3 |
| Knight | 4 |
| Pawn | 5 |

For example, the following FEN:

```text
8/8/8/k7/8/K7/6P1/8 b - - 0 1
```

is represented internally as:

```java
int[] position = {2, 8, 16, 32, 1, 514};
```

This describes Black to move, no en passant square, a white king on a3, a black king on a5, and a white pawn on g2.

FEN parsing and serialization are implemented in [`FENConversion.java`](src/dev/michalrelich/engine/boardconversions/FENConversion.java).

### Conventional Position Indexing

The conventional indexing method is:

```java
retrieveIndexByPosition(position, pieceInt);
```

It enumerates legal representative positions in a deterministic order until the requested position is reached.

The resulting index corresponds to the number of valid positions preceding the requested position.

Although this approach allows positions to be represented by contiguous indices without storing every position explicitly, repeatedly enumerating the preceding position space is computationally expensive.

This becomes particularly significant during retrograde analysis, where millions of successor-position index calculations are required.

### Precomputed Position Indexing

To eliminate most of the redundant enumeration, I implemented a precomputed position-indexing method:

```java
retrievePrecomputedIndexByPosition(position, pieceInt);
```

The implementation precomputes starting index offsets for each combination of:

- Generated endgame type.
- Side to move.
- Black king position.
- Additional piece position.

The resulting multidimensional array has the following dimensions:

```java
int[3][2][64][64]
```

It contains:

```text
3 × 2 × 64 × 64 = 24,576 integer entries
```

Since each Java integer occupies four bytes:

```text
24,576 × 4 = 98,304 bytes = 96 KiB
```

The raw integer payload of the precomputed array is therefore **96 KiB**, excluding Java array and object overhead.

Instead of enumerating all preceding positions, the precomputed method retrieves the relevant starting offset and searches only the remaining possible white king positions.

| Property | Conventional indexing | Precomputed indexing |
| --- | --- | --- |
| Initial precomputation | Not required | Required |
| Search starting point | Beginning of the position space | Precomputed offset |
| Remaining enumeration | Depends on target position | Bounded local search |
| Additional index storage | None | 96 KiB raw payload |
| Measured latency (largest benchmark) | 1.761 ms | 273.1 ns |

This represents a **time–space trade-off**: a relatively small additional memory requirement and a one-time initialization cost are exchanged for substantially faster subsequent index calculations.

The precomputation logic is contained in [`IndexPrecomputer.java`](src/dev/michalrelich/tablebase/three_piece/IndexPrecomputer.java).

Both indexing implementations remain available in [`ThreePieceTablebaseLookup.java`](src/dev/michalrelich/tablebase/three_piece/ThreePieceTablebaseLookup.java), allowing their performance to be compared directly.

## Binary Storage

Each explicitly stored position occupies one byte at its calculated tablebase index.

The data files are accessed using Java's `MappedByteBuffer` and `FileChannel` APIs, allowing indexed access to the binary tablebase contents.

| Endgame | Logical DTM payload | Actual mapped file length |
| --- | ---: | ---: |
| KQK | 57,557 bytes | 200 KiB |
| KRK | 62,320 bytes | 200 KiB |
| KPK | 165,676 bytes | 200 KiB |
| **Total** | **285,553 bytes** | **600 KiB** |

The total logical tablebase payload is:

```text
285,553 bytes ≈ 278.86 KiB
```

The actual binary files are larger because the implementation uses fixed-size memory-mapped regions of 200 KiB per endgame.

The logical tablebase payload and actual file length are therefore distinct measurements.

The generated files are available in:

- [`data/three_piece/KQK/`](data/three_piece/KQK/)
- [`data/three_piece/KRK/`](data/three_piece/KRK/)
- [`data/three_piece/KPK/`](data/three_piece/KPK/)

The distributed tablebase files can be queried without regenerating them.

## Distance-to-Mate Statistics

The following statistics were extracted from the populated portions of the three generated binary tablebase files. Trailing bytes outside the indexed position ranges are excluded.

| Statistic | KQK | KRK | KPK |
| --- | ---: | ---: | ---: |
| Indexed positions | 57,557 | 62,320 | 165,676 |
| Positive DTM entries | 53,912 | 58,821 | 111,282 |
| Zero-valued entries | 3,645 | 3,499 | 54,394 |
| Mean positive DTM | 6.05 | 10.71 | 11.26 |
| Most frequent positive DTM | 7 | 14 | 10 |
| Maximum DTM | 10 | 16 | 28 |
| Entries at maximum DTM | 16 | 851 | 5 |

All DTM values are expressed in full moves.

KPK contains both the largest number of explicitly stored positions and the longest forced mate among the three generated endgames.

These statistics describe the symmetry-reduced stored position set, rather than the complete legal position space. Consequently, their distributions should not be interpreted as symmetry-weighted distributions of all legal chess positions.

Zero-valued entries include drawn and already-terminal positions and should not be interpreted directly as a count of drawn positions.

A future comparative study of Western chess and chaturanga will explicitly classify outcomes across the complete legal position space.

<details>
<summary><strong>Full Distance-to-Mate Frequency Distribution</strong></summary>

| DTM | KQK | KRK | KPK |
| ---: | ---: | ---: | ---: |
| 0 | 3,645 | 3,499 | 54,394 |
| 1 | 581 | 314 | 49 |
| 2 | 1,324 | 1,087 | 120 |
| 3 | 2,567 | 750 | 283 |
| 4 | 5,648 | 493 | 575 |
| 5 | 8,334 | 1,204 | 1,247 |
| 6 | 11,094 | 2,005 | 2,448 |
| 7 | 13,035 | 2,682 | 5,210 |
| 8 | 8,822 | 4,711 | 9,873 |
| 9 | 2,491 | 5,756 | 14,721 |
| 10 | 16 | 5,651 | 16,252 |
| 11 | 0 | 6,832 | 15,816 |
| 12 | 0 | 7,608 | 14,021 |
| 13 | 0 | 7,531 | 10,904 |
| 14 | 0 | 7,706 | 6,330 |
| 15 | 0 | 3,640 | 2,091 |
| 16 | 0 | 851 | 2,348 |
| 17 | 0 | 0 | 1,968 |
| 18 | 0 | 0 | 1,582 |
| 19 | 0 | 0 | 1,255 |
| 20 | 0 | 0 | 994 |
| 21 | 0 | 0 | 1,171 |
| 22 | 0 | 0 | 992 |
| 23 | 0 | 0 | 635 |
| 24 | 0 | 0 | 253 |
| 25 | 0 | 0 | 95 |
| 26 | 0 | 0 | 33 |
| 27 | 0 | 0 | 11 |
| 28 | 0 | 0 | 5 |

</details>

## Exhaustive Verification

Correctness is particularly important for endgame tablebases because a tablebase is intended to provide exact results rather than heuristic evaluations.

Instead of relying exclusively on internal testing or selected example positions, I exhaustively cross-verified the three-piece tablebase against **Gaviota**, an independent endgame tablebase.

The reference tablebase is accessed through the Java Chess Base (JCB) library.

Neither Gaviota nor JCB is used to generate the results contained in my tablebase. They are used exclusively for independent verification.

The verification implementation is contained in [`Verification.java`](src/dev/michalrelich/verification/Verification.java).

### Verification Methodology

The verification enumerates the original candidate position space without applying the symmetry reductions used during generation.

It therefore considers:

- All five additional piece types.
- Both possible colors of the additional piece.
- Both possible sides to move.
- All possible square combinations.
- Legal and illegal candidate positions.
- Positions outside the explicitly stored symmetry-reduced representation.

Gaviota's ply-based DTM values are converted to full moves before comparison. The absolute reference value is used for the distance comparison, independently of Gaviota's sign convention.

The verification also checks agreement concerning the acceptance or rejection of candidate configurations.

### Verification Results

| Metric | Result |
| --- | ---: |
| Candidate configurations compared | 5,242,880 |
| Legal configurations | 3,891,168 |
| Illegal configurations | 1,351,712 |
| Material/color combinations | 10 |
| Matching results | 5,242,880 |
| Discrepancies | **0** |
| Agreement | **100%** |

The entire three-piece candidate position space was successfully cross-verified with zero discrepancies under the implemented legality and full-move DTM comparison criteria.

The comparison assumes the correctness of the position-to-FEN conversion used to supply positions to the reference implementation.

The verification provides independent evidence that the generator, position indexing, symmetry transformations, promotion handling, and tablebase lookup produce results consistent with Gaviota under the tested metric.

## Performance and Benchmarking

The performance benchmarking phase of the three-piece Western chess tablebase is complete.

The experiments investigate:

1. Complete tablebase generation time.
2. Generation time for individual endgames.
3. Index precomputation time.
4. Conventional versus precomputed position indexing.
5. The practical significance of precomputation during retrograde analysis.

The generation and indexing experiments were conducted separately.

### Benchmark Environment

| Component | Specification |
| --- | --- |
| Processor | AMD Ryzen 7 8840HS |
| Reported processor frequency | 3.30 GHz |
| Installed RAM | 16 GB |
| Usable RAM | 13.8 GB |
| Graphics | Integrated AMD Radeon 780M |
| Reported graphics memory | 2 GB |
| Storage capacity | 954 GB |
| Operating system | Windows, 64-bit |
| System architecture | x64 |
| Java distribution | Eclipse Temurin |
| Java version | 25.0.3 |
| IDE | IntelliJ IDEA Community Edition 2024.2.0.2 |

The primary generation measurements were collected through IntelliJ IDEA on a laptop connected to AC power with adequate cooling.

Preliminary executions were performed before the measured runs to bring the hardware into a warmed operating state.

Each measured generation was executed in a new JVM process.

Consequently, the benchmark is described as a **fresh-JVM generation benchmark**, rather than a cold-hardware or cold-operating-system-cache benchmark.

### Fresh-JVM Generation Benchmark

Five independent generation runs were conducted.

Each run began with uninitialized precomputed indices and a fresh JVM process. No deliberate JVM warmup was performed within the measured process before index initialization.

Index precomputation was timed separately from the individual generation stages.

All five measurements were retained without outlier exclusion.

The reported combined runtime is the sum of the explicitly timed index precomputation and generation stages. It does not claim to include JVM launch time, file preparation, or other potentially untimed setup operations.

#### Generation Results

| Generation stage | Mean (s) | Median (s) | Minimum (s) | Maximum (s) | Sample SD (s) |
| --- | ---: | ---: | ---: | ---: | ---: |
| Index precomputation | 37.363 | 37.425 | 36.894 | 37.842 | 0.345 |
| KQK | 4.599 | 4.630 | 4.511 | 4.652 | 0.061 |
| KRK | 4.825 | 4.805 | 4.720 | 4.977 | 0.094 |
| KPK | 20.773 | 20.699 | 20.549 | 21.238 | 0.272 |
| Generation excluding precomputation | 30.197 | 30.130 | 29.885 | 30.696 | 0.342 |
| **Generation including precomputation** | **67.560** | **67.330** | **67.023** | **68.538** | **0.623** |

The complete measured generation process, including index precomputation, takes a median of **67.330 seconds**.

The combined runtime exhibited a sample coefficient of variation of approximately **0.923%**, indicating consistent performance across the five independent measurements.

Index precomputation accounts for approximately 55.3% of the mean combined runtime.

KPK generation accounts for approximately 68.8% of the mean generation runtime when precomputation is excluded.

<details>
<summary><strong>Raw Fresh-JVM Generation Measurements</strong></summary>

All values are in seconds.

| Run | Precomputation | KQK | KRK | KPK | Generation only | Combined |
| ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 1 | 37.8417421 | 4.6521995 | 4.8053110 | 21.2382942 | 30.6958047 | 68.5375468 |
| 2 | 36.8935057 | 4.6304325 | 4.7999269 | 20.6994041 | 30.1297635 | 67.0232692 |
| 3 | 37.2264478 | 4.5105459 | 4.8252598 | 20.5487746 | 29.8845803 | 67.1110281 |
| 4 | 37.4273593 | 4.5607566 | 4.7195541 | 20.6227963 | 29.9031070 | 67.3304663 |
| 5 | 37.4247301 | 4.6416811 | 4.9771659 | 20.7542079 | 30.3730549 | 67.7977850 |

</details>

### Conventional vs. Precomputed Position Indexing

One of the most significant computational optimizations introduced during development was the implementation of precomputed position indexing.

To quantify its effect, I compared the performance of:

```java
ThreePieceTablebaseLookup.retrieveIndexByPosition()
```

and:

```java
ThreePieceTablebaseLookup.retrievePrecomputedIndexByPosition()
```

The experiment was conducted using workloads of 100, 1,000, 10,000, and 100,000 randomly generated positions.

Five measurement rounds were performed for each workload size. All five rounds were retained without outlier exclusion.

Index precomputation was excluded from the timed indexing operations and measured separately in the generation experiment.

The speedup is calculated as:

```text
Speedup = Median conventional runtime / Median precomputed runtime
```

#### Indexing Benchmark Results

| Number of positions | Median precomputed time (s) | Median conventional time (s) | Speedup |
| ---: | ---: | ---: | ---: |
| 100 | 0.0000416 | 0.1739069 | 4,180× |
| 1,000 | 0.0003864 | 2.3961994 | 6,201× |
| 10,000 | 0.0026711 | 17.6387193 | 6,604× |
| 100,000 | 0.0273121 | 176.1044325 | **6,448×** |

For the largest workload, conventional indexing required approximately 176.104 seconds, whereas precomputed indexing required approximately 27.312 milliseconds.

This corresponds to a directly measured indexing speedup of approximately **6,448×**, excluding the one-time initialization cost.

#### Per-Operation Performance

Based on the median measurements for the 100,000-position workload:

| Metric | Conventional | Precomputed |
| --- | ---: | ---: |
| Measured average latency | 1.761 ms | 273.1 ns |
| Equivalent operations per second | 568 | 3.66 million |

The precomputed indexing method therefore increases the equivalent indexing throughput from hundreds to millions of operations per second under the measured conditions.

These per-operation values are derived from the recorded workload timings and may include benchmark measurement overhead. They should not be interpreted as isolated CPU instruction latencies.

<details>
<summary><strong>Raw Indexing Benchmark Measurements</strong></summary>

All values are in seconds.

#### 100 Random Positions

| Test | Precomputed | Conventional |
| ---: | ---: | ---: |
| 1 | 0.0000416 | 0.1721865 |
| 2 | 0.0000577 | 0.2465149 |
| 3 | 0.0000453 | 0.2474071 |
| 4 | 0.0000405 | 0.1739069 |
| 5 | 0.0000320 | 0.1161375 |

#### 1,000 Random Positions

| Test | Precomputed | Conventional |
| ---: | ---: | ---: |
| 1 | 0.0002810 | 1.1435083 |
| 2 | 0.0003900 | 2.4204483 |
| 3 | 0.0004174 | 2.4968548 |
| 4 | 0.0002127 | 1.2413034 |
| 5 | 0.0003864 | 2.3961994 |

#### 10,000 Random Positions

| Test | Precomputed | Conventional |
| ---: | ---: | ---: |
| 1 | 0.0033244 | 23.0908102 |
| 2 | 0.0026246 | 17.6387193 |
| 3 | 0.0027004 | 17.6584597 |
| 4 | 0.0026711 | 17.5995055 |
| 5 | 0.0016877 | 12.1704171 |

#### 100,000 Random Positions

| Test | Precomputed | Conventional |
| ---: | ---: | ---: |
| 1 | 0.0242418 | 176.0123930 |
| 2 | 0.0327649 | 244.6943174 |
| 3 | 0.0273121 | 176.1044325 |
| 4 | 0.0261710 | 256.8885556 |
| 5 | 0.0289493 | 174.6241757 |

</details>

#### Benchmark Variability

The conventional indexing measurements exhibited noticeable variation between experimental rounds.

For the 100,000-position workload, conventional indexing times ranged from approximately 174.624 seconds to 256.889 seconds.

Possible contributing factors include:

- Differences in randomly generated workloads.
- CPU temperature and sustained clock frequency.
- Operating-system scheduling.
- Garbage collection.
- JVM optimization state.
- Other hardware and software operating conditions.

The exact contributions of these factors were not independently isolated.

Rather than selectively excluding slower measurements, all five final experimental rounds are reported, and medians are used as the primary performance statistic.

The reported speedups are therefore empirical measurements under the specified experimental conditions, rather than hardware-independent performance guarantees.

### Indexing Frequency During Generation

To determine how frequently the precomputed indexing method is utilized during actual tablebase generation, I temporarily instrumented the method with a call counter.

A separate complete generation recorded:

```text
23,390,981 calls
```

to the precomputed indexing method.

Given the 285,553 explicitly stored positions, this corresponds to approximately:

```text
23,390,981 / 285,553 ≈ 81.91 indexing calls per stored entry
```

| Metric | Result |
| --- | ---: |
| Explicitly stored tablebase entries | 285,553 |
| Precomputed indexing calls | 23,390,981 |
| Average indexing calls per stored entry | 81.91 |

The instrumentation was performed separately from the timed benchmarks to avoid introducing counting overhead into the performance measurements.

This experiment demonstrates that position indexing is not merely an occasional operation during generation, but a frequently executed component of the retrograde analysis process.

### Time–Space Trade-off and Precomputation Break-Even Point

The precomputed indexing approach introduces two primary costs:

- A raw integer-array payload of 96 KiB.
- A median one-time initialization time of approximately 37.425 seconds.

These costs must be considered when evaluating the practical benefit of the indexing optimization.

The break-even point is the number of indexing operations required for the accumulated time savings to offset the initialization cost.

It can be estimated using:

```text
N = T_initialization / (T_conventional - T_precomputed)
```

Using the median measurements for the 100,000-position workload:

```text
T_initialization = 37.4247301 seconds

T_conventional = 176.1044325 / 100,000
               = 0.001761044325 seconds

T_precomputed = 0.0273121 / 100,000
              = 0.000000273121 seconds
```

The resulting break-even point is approximately:

```text
N ≈ 21,255 indexing operations
```

| Metric | Result |
| --- | ---: |
| Raw index array payload | 96 KiB |
| Median initialization cost | 37.425 s |
| Estimated break-even point | 21,255 operations |
| Actual indexing calls during generation | 23,390,981 |
| Actual call count relative to break-even | Approximately 1,100× |

The actual number of indexing calls during generation exceeds the estimated break-even point by approximately **1,100 times**.

This provides a quantitative explanation of why index precomputation is beneficial despite its relatively substantial initialization cost.

### Estimated Cumulative Indexing Cost

Using the measured average indexing latencies, it is possible to estimate the cumulative cost of performing the 23,390,981 indexing operations observed during generation.

| Cost | Conventional indexing | Precomputed indexing |
| --- | ---: | ---: |
| Indexing operations | Approximately 41,193 s | 6.389 s |
| Initialization | Not required | 37.425 s |
| Combined indexing cost | Approximately 11.44 hours | 43.81 s |

The estimated cumulative indexing speedup, when the one-time initialization cost is included, is approximately:

```text
41,192.55 / 43.81 ≈ 940×
```

Without the initialization cost, the corresponding indexing speedup remains approximately 6,448×.

These figures are **extrapolated indexing costs**, not directly measured total generation runtimes.

The extrapolation assumes that the average indexing costs observed in the randomly generated benchmark workloads are representative of the indexing operations performed during actual retrograde analysis.

The actual generation workload may have a different position distribution, so the extrapolated conventional indexing runtime should be interpreted as an indicative estimate rather than a directly established runtime.

### Historical Performance Improvement

One of the most significant challenges during the development of this project was the computational cost of the original generation implementation.

The estimated generation runtime of the original implementation was approximately:

```text
348 hours ≈ 14.5 days
```

Through successive algorithmic and implementation-level optimizations, the estimated generation runtime was initially reduced to under five minutes.

Using five minutes as the comparison point:

```text
348 × 3,600 / 300 = 4,176
```

This corresponds to an estimated historical speedup of over **4,000×**.

Following further development and formal benchmarking, the current median measured runtime, including index precomputation, is 67.330 seconds.

Using this measurement:

```text
348 × 3,600 / 67.3304663 ≈ 18,607
```

This corresponds to an updated historical estimated speedup of approximately **18,600×**.

| Implementation stage | Generation runtime |
| --- | ---: |
| Original implementation (estimated) | Approximately 348 hours |
| Earlier optimized implementation (reported) | Under 5 minutes |
| Current implementation (measured median) | 67.330 s |

#### Why an Improvement of This Magnitude Is Plausible

Index precomputation was not the only optimization introduced throughout the development of the project.

Other optimizations included changes to file-access mechanisms, the elimination of redundant computations, and changes to how frequently required results were retrieved during generation.

The directly measured indexing speedup of approximately 6,448× demonstrates that substantial performance improvements can be achieved by eliminating repeated position enumeration.

Furthermore, the instrumented generation experiment established that the precomputed indexing method is called more than 23 million times during a complete generation.

Together, these measurements demonstrate that indexing optimization affects a heavily utilized component of the generation algorithm.

Combined with the other algorithmic and file-access optimizations introduced throughout development, the indexing results provide evidence that the previously estimated 4,000× improvement and the updated estimate of approximately 18,600× are computationally plausible.

**Nevertheless, the historical generation speedup remains speculative.**

The original 348-hour runtime was estimated rather than measured through a complete execution of the original implementation. A controlled, end-to-end comparison between the original and current implementations was not performed.

The indexing benchmark therefore supports the plausibility of the historical improvement but does not independently establish its precise magnitude. Individual optimization speedups cannot simply be multiplied to obtain a total speedup without accounting for their interaction and their contribution to the original runtime.

The following metrics should be distinguished:

| Metric | Result | Classification |
| --- | ---: | --- |
| Indexing speedup | 6,448× | Directly measured comparison |
| Cumulative indexing speedup including initialization | Approximately 940× | Extrapolated |
| Earlier historical generation speedup | Over 4,000× | Historical estimate |
| Updated historical generation speedup | Approximately 18,600× | Historical estimate |
| Current generation runtime including precomputation | 67.330 s | Directly measured |

I consider the directly measured indexing comparison and current generation benchmark to be the primary quantitative performance results of the project.

The historical estimates provide context for the development process and the magnitude of the computational challenges encountered during the original implementation.

### Supplementary Warm-JVM Generation Benchmark

In addition to the fresh-JVM generation benchmark, I conducted an experiment in which the tablebase was repeatedly generated within the same JVM process.

The tablebase contents were reset between iterations, while the precomputed indices remained initialized.

Ten measured generation runs were recorded.

The warm-JVM generation experiment is supplementary to the primary fresh-JVM benchmark.

<details>
<summary><strong>Warm-JVM Generation Results and Raw Measurements</strong></summary>

| Stage | Mean (s) | Median (s) | Minimum (s) | Maximum (s) |
| --- | ---: | ---: | ---: | ---: |
| KQK | 5.049 | 5.027 | 4.951 | 5.309 |
| KRK | 5.203 | 5.181 | 5.112 | 5.480 |
| KPK | 24.056 | 23.913 | 23.866 | 24.501 |
| **Generation only** | **34.308** | **34.136** | **34.052** | **34.889** |

The total generation time exhibited a sample standard deviation of approximately 0.319 seconds and a coefficient of variation of approximately 0.93%.

#### Raw Measurements

| Run | KQK | KRK | KPK | Generation only |
| ---: | ---: | ---: | ---: | ---: |
| 1 | 5.3090922 | 5.2306789 | 24.3496933 | 34.8894644 |
| 2 | 5.0331682 | 5.4800501 | 24.2534723 | 34.7666906 |
| 3 | 4.9939653 | 5.1844685 | 23.8821445 | 34.0605783 |
| 4 | 5.1022165 | 5.1440085 | 23.9054812 | 34.1517062 |
| 5 | 5.0032961 | 5.1935649 | 23.8664756 | 34.0633366 |
| 6 | 4.9632114 | 5.1117642 | 24.5013072 | 34.5762828 |
| 7 | 5.0318019 | 5.1624944 | 24.1127528 | 34.3070491 |
| 8 | 4.9514737 | 5.2099858 | 23.8900773 | 34.0515368 |
| 9 | 5.0782733 | 5.1318622 | 23.8794733 | 34.0896088 |
| 10 | 5.0228680 | 5.1770076 | 23.9195827 | 34.1194583 |

The warm-JVM generation times were slightly higher than the generation-only measurements obtained during the fresh-JVM experiment.

This does not necessarily indicate that JVM warmup reduces performance. The experiments were conducted under different hardware operating conditions and JVM execution histories.

Additionally, index precomputation itself executes Java code and may warm up methods shared with the generation algorithm.

Sustained CPU load, temperature, clock frequency, garbage collection, and other runtime conditions may contribute to the observed difference.

The two experiments therefore do not constitute a controlled comparison of JVM warmup alone.

I use the fresh-JVM benchmark as the primary generation benchmark because it more closely represents the normal use case of generating a tablebase once.

</details>

### Reproducing the Benchmarks

The benchmark implementation is contained in:

```text
src/dev/michalrelich/tablebase/benchmarks/Benchmarks.java
```

The relevant benchmark methods can be called from `Main.java`.

For reproducible performance measurements:

- Use a consistent Java distribution and version.
- Keep JVM flags and hardware power settings consistent.
- Avoid unnecessary background computational workloads.
- Maintain adequate cooling.
- Execute fresh-JVM generation measurements in independent JVM processes.
- Initialize the precomputed indices before measuring steady-state indexing performance.
- Compare indexing methods using identical valid representative positions.
- Warm up the actual indexing workloads before collecting steady-state measurements.
- Consume the returned index values to avoid dead code elimination.
- Preserve individual measurements rather than reporting only the fastest run.

Elapsed time is measured using Java's `System.nanoTime()`.

The generation benchmark requires resetting the tablebase contents. Existing data files should be backed up if their current contents need to be preserved.

The exact random seed, indexing warmup count, complete JVM flags, and all measurement-loop boundaries are not recorded in this results summary.

## Getting Started

### Requirements

- Java Development Kit **25**.
- Git, or a downloaded copy of the repository.
- IntelliJ IDEA or another Java IDE, or the Java command-line tools.
- The bundled `libs/JCB.jar` library for compiling and running the verification functionality.
- The bundled Gaviota reference data for exhaustive cross-verification.

The generated binary tablebase files are already included in the repository.

It is therefore not necessary to regenerate the tablebases before performing position lookups.

### Cloning the Repository

```bash
git clone https://github.com/tablebase-lab/endgame-tablebases.git
cd endgame-tablebases
```

The repository root should be used as the working directory when running the application.

The project accesses its tablebase and verification data through relative file paths, so launching it from another working directory may prevent the required files from being located.

The tablebase files must also be writable because the current implementation accesses them through read/write memory mappings.

### Running Through IntelliJ IDEA

1. Open the repository as a Java project.
2. Set the project SDK and language level to Java 25.
3. Mark `src/` as a Sources Root if necessary.
4. Add `libs/JCB.jar` as a project library if it is not automatically recognized.
5. Open `src/dev/michalrelich/Main.java`.
6. Enable the desired operation in the `main()` method.
7. Run the application with the repository root as the working directory.

### Running From the Command Line

The application can also be compiled and executed without IntelliJ IDEA.

#### Windows PowerShell

From the repository root:

```powershell
New-Item -ItemType Directory -Force out | Out-Null

$sources = Get-ChildItem src -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }

javac -encoding UTF-8 -cp libs/JCB.jar -d out $sources

java -cp "out;libs/JCB.jar" dev.michalrelich.Main
```

#### Linux and macOS

From the repository root:

```bash
mkdir -p out

find src -name '*.java' > sources.txt

javac -encoding UTF-8 -cp libs/JCB.jar -d out @sources.txt

java -cp "out:libs/JCB.jar" dev.michalrelich.Main
```

JCB is used for Gaviota verification, rather than tablebase generation or ordinary position indexing.

## Tutorial: Using Main.java

[`Main.java`](src/dev/michalrelich/Main.java) acts as the central entry point of the project.

The main operations can be accessed by calling their corresponding methods inside `main()`.

The currently enabled method calls determine which operations are performed when the application is executed.

### 1. Display Tablebase Statistics

Import:

```java
import dev.michalrelich.tablebase.three_piece.ThreePieceConstants;
```

Inside `main()`:

```java
ThreePieceConstants.displayTablebaseStatistics();
```

This displays information about the three-piece position space, including position counts and the number of explicitly stored positions.

### 2. Look Up a Position Using FEN

Import:

```java
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;
```

Inside `main()`:

```java
String FEN = "8/8/8/k7/8/K7/6P1/8 b - - 0 1";

int result =
        ThreePieceTablebaseLookup.retrieveResultByFen(FEN);

System.out.println(
        FEN + " --> mate in " + result + " moves (for white)."
);
```

The expected result is:

```text
28
```

This position is an example of a maximum-DTM pawn endgame.

Although Black is to move, White can force checkmate in 28 full moves under optimal play.

The FEN convenience method uses conventional position indexing.

### 3. Experiment With the Longest Forced Mates

The three following FEN positions represent examples of maximum-DTM positions for each explicitly generated endgame.

| Endgame | FEN | Expected DTM |
| --- | --- | ---: |
| KQK | `8/8/3k4/8/8/8/6Q1/7K w - - 0 1` | 10 |
| KRK | `8/8/8/8/8/2k5/1R6/K7 w - - 0 1` | 16 |
| KPK | `8/8/8/k7/8/K7/6P1/8 b - - 0 1` | 28 |

These examples can be queried directly:

```java
String[] examples = {
        "8/8/3k4/8/8/8/6Q1/7K w - - 0 1",
        "8/8/8/8/8/2k5/1R6/K7 w - - 0 1",
        "8/8/8/k7/8/K7/6P1/8 b - - 0 1"
};

for (String FEN : examples) {
    int result =
            ThreePieceTablebaseLookup.retrieveResultByFen(FEN);

    System.out.println(
            FEN + " --> mate in " + result + " moves (for white)."
    );
}
```

The expected DTM results are 10, 16, and 28 respectively.

Other legal three-piece FEN positions can be substituted for these examples.

### 4. Look Up Positions Using Precomputed Indexing

For repeated position queries, the integer-array API allows the use of precomputed indexing.

Import:

```java
import dev.michalrelich.engine.boardconversions.FENConversion;
import dev.michalrelich.tablebase.three_piece.IndexPrecomputer;
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;
```

Initialize the precomputed index array:

```java
int[][][][] indexes = IndexPrecomputer.indexes;
```

The first access to the static array triggers index precomputation if it has not already been initialized within the current JVM.

Then query a position:

```java
String FEN = "8/8/3k4/8/8/8/6Q1/7K w - - 0 1";

int[] position = FENConversion.toIntArr(FEN);

int pieceType = position[5] / 100;

int result =
        ThreePieceTablebaseLookup.retrieveResultByPosition(
                position,
                pieceType,
                true
        );

System.out.println(result);
```

The final boolean parameter determines the indexing approach:

| Parameter | Indexing approach |
| --- | --- |
| `true` | Precomputed indexing |
| `false` | Conventional indexing |

For repeated queries involving color normalization, a fresh position array or a copy of the original array can be supplied for each lookup.

Precomputed indexing is particularly useful when a large number of positions must be queried within the same JVM process.

For occasional individual position lookups, conventional indexing avoids the initial precomputation cost.

### 5. Generate the Complete Three-Piece Tablebase

Import:

```java
import dev.michalrelich.tablebase.three_piece.ThreePieceAlgorithm;
```

Inside `main()`:

```java
ThreePieceAlgorithm.fullThreePieceGenerator();
```

This generates the complete three-piece tablebase.

The endgames are generated in the order:

```text
KQK → KRK → KPK
```

Progress information is displayed in the console during generation.

The resulting binary data is written to the corresponding subdirectories of `data/three_piece/`.

**Important:** Generating the tablebase resets the existing binary tablebase contents before rebuilding them. Back up the data files if their existing contents need to be preserved.

### 6. Perform Exhaustive Gaviota Verification

Import:

```java
import dev.michalrelich.verification.Verification;
```

Inside `main()`:

```java
Verification.gaviotaThreePieceCrossVerification();
```

This compares all 5,242,880 candidate three-piece configurations against Gaviota.

The verification reports the number of matching configurations and displays information about any discrepancies.

The expected final results are:

```text
Total configurations compared: 5,242,880
Total matching configurations: 5,242,880
Discrepancies: 0
Agreement: 100%
```

These are the expected aggregate results, not necessarily the exact formatting of the console output.

Verification can be performed using the binary tablebases already included in the repository.

Regeneration is not required.

### 7. Run Performance Benchmarks

The benchmarking functionality is available through the benchmark class:

```java
import dev.michalrelich.tablebase.benchmarks.Benchmarks;
```

Enable the desired generation or indexing benchmark method in `Main.java`.

For fresh-JVM generation benchmarking, launch the program independently for each measured run.

Repeatedly invoking the generation benchmark within the same JVM would retain initialized static fields and JVM optimization state, and would therefore represent a different experimental condition.

For indexing benchmarks, index precomputation should occur before the timed steady-state measurements.

The methodology and results of the completed experiments are documented in the [Performance and Benchmarking](#performance-and-benchmarking) section.

### 8. Example Main.java

The following example demonstrates the central tablebase operations.

```java
package dev.michalrelich;

import dev.michalrelich.tablebase.three_piece.ThreePieceAlgorithm;
import dev.michalrelich.tablebase.three_piece.ThreePieceConstants;
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;
import dev.michalrelich.verification.Verification;

public class Main {

    static void main() {

        // Generate the complete tablebase.
        // ThreePieceAlgorithm.fullThreePieceGenerator();

        // Exhaustively verify the tablebase.
        // Verification.gaviotaThreePieceCrossVerification();

        // Display tablebase statistics.
        ThreePieceConstants.displayTablebaseStatistics();

        // Example positions.

        String[] examples = {
                "8/8/3k4/8/8/8/6Q1/7K w - - 0 1",
                "8/8/8/8/8/2k5/1R6/K7 w - - 0 1",
                "8/8/8/k7/8/K7/6P1/8 b - - 0 1"
        };

        for (String FEN : examples) {

            int result =
                    ThreePieceTablebaseLookup.retrieveResultByFen(FEN);

            System.out.println(
                    FEN + " --> mate in " + result + " moves (for white)."
            );
        }
    }
}
```

Uncomment the desired generation or verification method when needed.

## Repository Structure

```text
endgame-tablebases/
│
├── src/dev/michalrelich/
│   │
│   ├── Main.java
│   │
│   ├── engine/
│   │   ├── backend/
│   │   │   ├── helper/
│   │   │   ├── move/
│   │   │   └── positioncheck/
│   │   ├── boardconversions/
│   │   ├── exceptions/
│   │   └── frontend/
│   │
│   ├── tablebase/
│   │   ├── benchmarks/
│   │   │   └── Benchmarks.java
│   │   │
│   │   ├── shared/
│   │   │   └── Helpers.java
│   │   │
│   │   └── three_piece/
│   │       ├── ThreePieceAlgorithm.java
│   │       ├── ThreePieceTablebaseLookup.java
│   │       ├── IndexPrecomputer.java
│   │       ├── ThreePieceConstants.java
│   │       └── FileZeroPopulator.java
│   │
│   └── verification/
│       └── Verification.java
│
├── data/
│   └── three_piece/
│       ├── KQK/
│       │   └── KQK.bin
│       ├── KRK/
│       │   └── KRK.bin
│       └── KPK/
│           └── KPK.bin
│
├── gaviota/
├── libs/
├── LICENSE.txt
└── README.md
```

| Directory | Purpose |
| --- | --- |
| `engine/` | Chess rules, legal move generation, position handling, and graphical components |
| `engine/boardconversions/` | Conversion between chess position representations |
| `tablebase/three_piece/` | Three-piece generation, indexing, storage, and lookup |
| `tablebase/shared/` | Symmetry transformations and shared tablebase utilities |
| `tablebase/benchmarks/` | Performance benchmarking |
| `verification/` | Independent Gaviota cross-verification |
| `data/` | Generated tablebase files |
| `gaviota/` | Reference tablebase data |
| `libs/` | External verification library and associated licensing information |

## Roadmap and Research Goals

I consider the three-piece Western chess tablebase backend and its performance benchmarking finished.

The remaining work for the Western chess three-piece tablebase is primarily concerned with making it accessible and interactive.

The broader objective of the project is to investigate endgames across different games in the chess family.

### Project Roadmap

#### Western Chess: Three-Piece Tablebase

- [x] Implement the chess backend from scratch.
- [x] Implement custom position representation.
- [x] Implement legal move generation and position legality checking.
- [x] Generate the KQK tablebase.
- [x] Generate the KRK tablebase.
- [x] Generate the KPK tablebase.
- [x] Handle automatically drawn material classes.
- [x] Implement board symmetry and color-equivalence reductions.
- [x] Implement conventional position indexing.
- [x] Implement precomputed position indexing.
- [x] Implement binary storage and memory-mapped file access.
- [x] Implement position lookup.
- [x] Exhaustively cross-verify the complete three-piece tablebase against Gaviota.
- [x] Benchmark complete tablebase generation.
- [x] Benchmark individual endgame generation.
- [x] Benchmark conventional and precomputed indexing.
- [x] Investigate the time–space trade-off of index precomputation.
- [x] Document the completed implementation and benchmark results.

#### Frontend Development

- [ ] Implement a complete interactive graphical interface using Java Swing.
- [ ] Allow users to construct and query three-piece positions interactively.
- [ ] Display the tablebase results through a graphical chessboard.
- [ ] Adapt the interactive interface into a website.
- [ ] Make the tablebase accessible through a web browser.

#### Chaturanga and Comparative Research

- [ ] Define the specific historical chaturanga ruleset used for computation.
- [ ] Implement the required chaturanga-specific chess logic.
- [ ] Generate three-piece chaturanga endgame tablebases.
- [ ] Analyze the resulting endgame outcome distributions.
- [ ] Compare the three-piece endgames of Western chess and chaturanga.
- [ ] Investigate the proportion of drawn positions in both games.
- [ ] Document the findings and research methodology.

#### Longer-Term Objectives

- [ ] Investigate four-piece tablebases for Western chess and chaturanga.
- [ ] Extend the comparative research to more complex material configurations.
- [ ] Investigate scalable storage and generation techniques for five-piece tablebases.
- [ ] Explore additional games in the chess family, including xiangqi.
- [ ] Produce a research write-up presenting the comparative findings.

### Comparative Research Across the Chess Family

The longer-term motivation of this project is not simply to generate Western chess tablebases, but to investigate how differences in game rules affect the mathematical properties of endgames.

After completing the graphical interface and website for the Western chess tablebase, I intend to move on to **chaturanga**, an early Indian ancestor of modern chess.

I want to investigate questions such as:

- How do differences in piece movement affect endgame outcomes?
- What proportion of legal positions are theoretically drawn?
- How does mating material differ between games in the chess family?
- How do distance-to-mate distributions differ between comparable material configurations?
- How does the complexity of endgame generation change under different rulesets?
- Which computational techniques can be transferred between different chess variants?

My initial hypothesis is that **chaturanga will produce a larger proportion of drawn endgame positions than Western chess**.

This is currently a hypothesis rather than an established conclusion.

The aim is to investigate it through exhaustive computational analysis rather than selected examples or heuristic reasoning.

Because the historical rules of chaturanga are not known with complete certainty, the exact ruleset used for generation and comparison will be explicitly documented.

### Four-Piece and Five-Piece Tablebases

Another longer-term objective is to investigate the computational challenges involved in generating tablebases containing additional pieces.

The position space grows considerably as pieces are added, making indexing, storage, memory consumption, and generation efficiency increasingly important.

Under my proposed storage scheme, I estimate that five-piece chess tablebases could require approximately:

| Storage representation | Estimated storage requirement |
| --- | ---: |
| One byte per position | Approximately 100 GB |
| Two bits per position | Approximately 25 GB |

The two-bit representation would encode outcomes rather than preserve complete DTM information.

These figures are projections based on a proposed storage scheme, rather than measurements from completed five-piece tablebases.

Ultimately, I would like to explore how the computational techniques developed throughout this project can be adapted to increasingly complex endgame spaces.

## Acknowledgements and License

The chess backend, position representation, retrograde generation algorithm, position indexing, symmetry transformations, binary storage, and lookup implementation were developed independently from scratch.

Gaviota provides the independent reference tablebase used for exhaustive cross-verification.

The bundled Java Chess Base (JCB) library is used to access the Gaviota reference data.

Neither external implementation is used to generate the results contained in my own tablebase.

- Project license: [MIT License](LICENSE.txt).
- JCB license: [JCB-LICENSE.txt](libs/JCB-LICENSE.txt).
- Gaviota reference data: [`gaviota/`](gaviota/).
