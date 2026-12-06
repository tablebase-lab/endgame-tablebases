
# Endgame Tablebases

An independent Java project exploring **endgame tablebases, retrograde analysis, efficient position indexing, and the mathematical structure of endgames across the chess family**.

I built the chess logic and the tablebase generator from scratch, without relying on an existing chess engine or tablebase library for generation. The resulting three-piece chess tablebase has been exhaustively cross-verified against Gaviota, an independent reference tablebase.

**Current status (December 2026):** I consider the three-piece Western chess tablebase itself finished. Generation, position lookup, and exhaustive verification are complete; the remaining work for this part of the project is formal performance benchmarking and an interactive frontend. The broader research project is ongoing.

## Results at a glance

| Metric | Result |
| --- | ---: |
| Three-piece position configurations considered | 5,242,880 |
| Legal positions | 3,891,168 |
| Positions explicitly computed and stored | 285,553 |
| Original position space excluded | 94.55% |
| Reduction relative to all candidate positions | 18.36× |
| Reduction relative to legal positions | 13.63× |
| Gaviota cross-verification | 5,242,880 / 5,242,880 matches |
| Verification discrepancies | 0 |
| Longest forced checkmate | 28 full moves (56 plies), KPK |
| Logical tablebase payload | 285,553 bytes (278.86 KiB) |
| Historical estimated generation-time improvement | **Over 4,000×** |

The generation-time improvement reflects the development history of the project: the estimated runtime of an earlier implementation was approximately 348 hours, compared with under five minutes after reworking position indexing and eliminating redundant calculations. A formal, reproducible benchmark suite is still in progress.

## Contents

- [What is an endgame tablebase?](#what-is-an-endgame-tablebase)
- [Scope and features](#scope-and-features)
- [Position space and symmetry](#position-space-and-symmetry)
- [Retrograde analysis](#retrograde-analysis)
- [Position representation and indexing](#position-representation-and-indexing)
- [Binary storage](#binary-storage)
- [Distance-to-mate statistics](#distance-to-mate-statistics)
- [Exhaustive verification](#exhaustive-verification)
- [Performance and benchmarking](#performance-and-benchmarking)
- [Getting started](#getting-started)
- [Tutorial: using Main.java](#tutorial-using-mainjava)
- [Repository structure](#repository-structure)
- [Roadmap and research goals](#roadmap-and-research-goals)
- [Acknowledgements and license](#acknowledgements-and-license)

## What is an endgame tablebase?

An **endgame tablebase (EGTB)** is a database of precomputed results for chess positions with a limited number of pieces. Rather than estimating the quality of a position, as a conventional chess evaluation function would, a tablebase records the result under optimal play within its rules and metric.

This project uses **distance to mate (DTM)**: the number of moves required to force checkmate when the winning side plays to achieve the shortest mate and the defending side plays to delay it as long as possible.

A *ply* is one move by one player; a full move consists of two plies. Internally, the generation algorithm searches by ply, while the tablebase stores DTM in full moves, using `(plies + 1) / 2` with integer division.

The central computational challenge is that the number of possible positions grows rapidly with each additional piece. This project investigates how legality filtering, symmetry, efficient indexing, and compact storage can make exhaustive computation more practical.

## Scope and features

The completed tablebase covers Western chess positions containing exactly three pieces: a white king, a black king, and one additional piece of either color.

| Endgame | Material | Treatment |
| --- | --- | --- |
| KQK / KKQ | King and queen against king | Explicitly generated |
| KRK / KKR | King and rook against king | Explicitly generated |
| KPK / KKP | King and pawn against king | Explicitly generated, including promotion |
| KBK / KKB | King and bishop against king | Automatically drawn |
| KNK / KKN | King and knight against king | Automatically drawn |

The implementation includes:

- Custom chess position representation and FEN conversion.
- Position legality checking, legal move generation, check detection, pawn promotion, and en passant logic.
- Retrograde generation of the queen, rook, and pawn tablebases.
- Board-symmetry and color-equivalence reduction.
- Conventional and precomputed position indexing.
- Memory-mapped binary storage and position lookup.
- Exhaustive verification against Gaviota, including positions outside the reduced representation.
- An initial Java Swing chessboard viewer, with a complete interactive tablebase interface planned.

The tablebase is DTM-based, not a DTZ (distance-to-zeroing move) or rule-aware draw-claim tablebase. Castling rights and the half-move/full-move counters in FEN are ignored. It is not intended to serve as a general-purpose chess engine or a complete tablebase for positions with four or more pieces.

## Position space and symmetry

### Counting candidate positions

Before legality filtering or symmetry reduction, a three-piece configuration can be described by:

- 64 possible squares for each of the two kings and the additional piece;
- five types of additional piece (queen, rook, bishop, knight, pawn);
- two possible colors for that piece;
- two possible sides to move.

This gives:

```text
64³ × 5 × 2 × 2 = 5,242,880 candidate configurations
```

This count intentionally includes illegal configurations, such as pieces occupying the same square. The legality checker reduces it to 3,891,168 positions.

### Reducing the search space

The generator uses three complementary reductions:

1. **Eightfold board symmetry for pawnless endgames.** Rotations and reflections preserve the relevant queen and rook movement rules. The stronger side's king is restricted to a ten-square triangular representative region: a1–d1, b2–d2, c3–d3, and d4.
2. **Twofold board symmetry for pawn endgames.** Because pawns have a direction of movement, only left/right reflection is used for same-color pawn positions, restricting the stronger side's king to files a–d.
3. **Color and material equivalence.** Black-extra-piece positions are transformed into their white-extra-piece equivalents, with the appropriate rank reflection and side-to-move change. Bishop and knight endgames do not require explicit storage because neither material class can force mate against a lone king.

The symmetry transforms are implemented in [`Helpers.java`](src/dev/michalrelich/tablebase/shared/Helpers.java).

| Position-space stage | Count | Share of original candidates |
| --- | ---: | ---: |
| All candidate configurations | 5,242,880 | 100.00% |
| Legal configurations | 3,891,168 | 74.22% |
| Illegal configurations | 1,351,712 | 25.78% |
| Explicitly stored configurations | 285,553 | 5.45% |

| Generated endgame | Stored positions |
| --- | ---: |
| KQK | 57,557 |
| KRK | 62,320 |
| KPK | 165,676 |
| **Total** | **285,553** |

Overall, the generator explicitly computes only **5.45% of all candidate configurations**, or **7.34% of all legal configurations**. This represents a 94.55% reduction relative to the original candidate space and a 92.66% reduction relative to the legal position space. These figures reflect the combined effects of the reductions, rather than board symmetry alone.

The counts are recorded in [`ThreePieceConstants.java`](src/dev/michalrelich/tablebase/three_piece/ThreePieceConstants.java). They can also be regenerated using `KXKPositions(int pieceInt)` and `threePieceLegalEndgameCount()`.

## Retrograde analysis

Retrograde analysis solves positions by working backward from known outcomes. Instead of repeatedly searching forward from each position until a mate is found, the generator uses already-solved successor positions to determine the results of additional positions.

The algorithm implemented in [`ThreePieceAlgorithm.java`](src/dev/michalrelich/tablebase/three_piece/ThreePieceAlgorithm.java) proceeds in stages:

1. Prepare zero-initialized binary files and map them into memory.
2. Generate KQK, followed by KRK and KPK. Pawn endgames depend on the previously generated queen and rook results because a pawn can promote.
3. Enumerate legal, symmetry-reduced positions and identify positions where checkmate can be delivered in one ply.
4. Iterate through increasing mate distances, using the results already recorded in the tablebase.
5. Store newly solved distances as full moves at their corresponding position indices.

On the winning side's turn, finding a continuation with the required known mate distance is sufficient. On the defending side's turn, the generator must establish that the relevant legal continuations do not escape the known winning region. This is the minimax principle underlying the retrograde process.

The generator searches through mate distances up to **64 plies**. The longest forced mate found within the three-piece tablebase is **56 plies (28 moves)** in KPK. Promotions to a queen or rook use the corresponding solved tablebase; bishop and knight promotions are treated as draws in the three-piece setting.

## Position representation and indexing

### Integer-array representation

The chess backend uses a custom integer-array representation. For a three-piece position, the layout is:

```text
[turn, enPassantColumn, whiteKing, blackKing, whiteExtraPieceCount, encodedExtraPiece]
```

| Field | Encoding |
| --- | --- |
| Side to move | `1` = White, `2` = Black |
| En passant column | `0`–`7` for files a–h; `8` for none |
| Square | `0` = a1, `63` = h8 |
| White extra-piece count | `1` if the extra piece is white, `0` if black |
| Additional piece | `100 × pieceType + square` |

The piece type codes are `1` for queen, `2` for rook, `3` for bishop, `4` for knight, and `5` for pawn. White non-king pieces precede black non-king pieces in the general representation.

For example, the FEN `8/8/8/k7/8/K7/6P1/8 b - - 0 1` is represented as:

```text
[2, 8, 16, 32, 1, 514]
```

This describes Black to move, no en passant square, a white king on a3, a black king on a5, and a white pawn on g2.

FEN parsing and serialization are provided by [`FENConversion.java`](src/dev/michalrelich/engine/boardconversions/FENConversion.java). The underlying constants are defined in [`Constants.java`](src/dev/michalrelich/engine/backend/Constants.java).

### Conventional indexing

`ThreePieceTablebaseLookup.retrieveIndexByPosition()` enumerates legal representative positions in a deterministic order until it reaches the requested position. The index is the number of preceding valid positions in that ordering.

### Precomputed indexing

Repeatedly enumerating the entire preceding position space is expensive during retrograde analysis, which requires a large number of successor-position lookups.

[`IndexPrecomputer.java`](src/dev/michalrelich/tablebase/three_piece/IndexPrecomputer.java) precomputes starting offsets for each combination of endgame type, side to move, black king square, and additional-piece square.

```text
indexes[3][2][64][64]
```

This contains **24,576 integer offsets**, corresponding to **96 KiB** of raw integer data, excluding Java array overhead. When retrieving a position, the algorithm can jump to the relevant offset and search only the remaining possible white king squares, rather than starting from the beginning of the tablebase.

This is a time–space trade-off: a one-time initialization cost and additional memory are exchanged for faster repeated position-index calculations. Both indexing methods remain available in [`ThreePieceTablebaseLookup.java`](src/dev/michalrelich/tablebase/three_piece/ThreePieceTablebaseLookup.java), making a direct empirical comparison possible.

## Binary storage

Each explicitly stored position occupies one byte at its calculated index. The three generated data files are included in the repository and accessed through Java's `MappedByteBuffer` and `FileChannel` APIs.

| File | Logical DTM payload | Mapped file length |
| --- | ---: | ---: |
| [`KQK.bin`](data/three_piece/KQK/KQK.bin) | 57,557 B | 200 KiB |
| [`KRK.bin`](data/three_piece/KRK/KRK.bin) | 62,320 B | 200 KiB |
| [`KPK.bin`](data/three_piece/KPK/KPK.bin) | 165,676 B | 200 KiB |
| **Total** | **285,553 B (278.86 KiB)** | **600 KiB** |

The logical payload is the number of indexed entries multiplied by one byte. The actual binary file lengths are larger because the implementation maps a fixed 200 KiB region per endgame. The two measurements describe different aspects of storage efficiency.

## Distance-to-mate statistics

The following results were extracted from the populated portions of the three binary files included in the repository. Trailing bytes outside the indexed position range are excluded.

| Statistic | KQK | KRK | KPK |
| --- | ---: | ---: | ---: |
| Indexed positions | 57,557 | 62,320 | 165,676 |
| Positive DTM entries | 53,912 | 58,821 | 111,282 |
| Zero-valued entries | 3,645 | 3,499 | 54,394 |
| Mean positive DTM (moves) | 6.05 | 10.71 | 11.26 |
| Most frequent positive DTM | 7 | 14 | 10 |
| Maximum DTM (moves) | 10 | 16 | 28 |
| Entries at maximum DTM | 16 | 851 | 5 |

KPK contains the largest number of indexed positions and the longest forced mate among the three generated endgames. Unlike the queen and rook endgames, its outcomes also depend on pawn movement and promotion.

These statistics describe the **symmetry-reduced stored entries**, not the distribution of every legal position. Zero-valued entries include drawn and already-terminal positions; they should not be interpreted directly as a draw count. A future comparative study will use the complete legal position space and explicitly classify outcomes.

<details>
<summary>Full DTM frequency distribution (stored entries)</summary>

| DTM (full moves) | KQK | KRK | KPK |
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

## Exhaustive verification

A complete tablebase should be validated against an independent implementation, rather than relying solely on internally generated results or selected test positions.

I cross-verified the three-piece tablebase against **Gaviota**, using the Java Chess Base (JCB) library included in `libs/`. Neither Gaviota nor JCB is used to generate my tablebase.

[`Verification.java`](src/dev/michalrelich/verification/Verification.java) enumerates the entire original space without exploiting board symmetries or equivalent colors. It includes:

- All five additional-piece types, including bishop and knight endgames.
- Both colors of the additional piece and both sides to move.
- Legal and illegal candidate configurations.
- DTM comparison after converting Gaviota's ply-based distance into full moves.

The comparison uses the absolute Gaviota DTM value, so the distance comparison is independent of the sign convention used by the reference library. It also checks agreement on the acceptance or rejection of candidate positions.

### Verification results

| Metric | Result |
| --- | ---: |
| Candidate positions compared | 5,242,880 |
| Matching results | 5,242,880 |
| Discrepancies | 0 |
| Agreement | **100%** |

There are ten material/color configurations in the verification, each containing 524,288 candidates. The console displays the matching-position count for every configuration, followed by the overall result.

The verification establishes agreement under the implemented legality and full-move DTM comparison criteria. The integer-array-to-FEN converter supplies the reference input, so its correctness is assumed in this validation. The verification code and required reference data are included for reproducibility.

## Performance and benchmarking

### Historical performance improvement

One of the largest computational improvements came from reworking position indexing and removing redundant calculations during tablebase generation.

| Implementation stage | Generation time |
| --- | ---: |
| Earlier implementation (estimated) | Approximately 348 hours |
| Current optimized implementation (reported) | Under 5 minutes |
| Historical estimated speedup | **Over 4,000×** |

Using the five-minute upper bound and the earlier estimate gives an indicative ratio of `348 × 60 / 5 = 4,176`. This is a historical estimated improvement, not a controlled benchmark of the isolated indexing methods.

### Formal benchmarks in progress

The remaining performance experiments will quantify the current implementation on a specified test environment:

| Benchmark | Planned measurement |
| --- | --- |
| Complete tablebase generation | Wall-clock time, including setup and initialization |
| Individual endgame generation | KQK, KRK, KPK generation times separately |
| Conventional vs. precomputed indexing | Latency per operation and speedup for identical workloads |
| Index initialization | One-time precomputation cost |

For generation, the planned methodology is to measure independent runs in fresh JVM processes. For the indexing comparison, both methods will be tested against identical legal representative positions with a fixed random seed, JVM warmup, repeated measurement rounds, and consumed return values. Median runtimes, hardware specifications, JVM version and settings will accompany the results.

I also intend to quantify the break-even point at which the time saved by precomputed indexing offsets its initialization cost:

```text
break-even lookups = initialization time /
                     (conventional lookup time − precomputed lookup time)
```

All durations in this calculation must use the same units. The final timing tables will be added once these measurements are complete.

## Getting started

### Requirements

- Java Development Kit **25** (the project was configured with Temurin 25).
- Git to clone the repository, or a downloaded copy of the source.
- IntelliJ IDEA or another Java IDE, or the command-line tools included in the JDK.
- The bundled `libs/JCB.jar`, which is required to compile the verification class, and the bundled `gaviota/` reference data for exhaustive verification.

The generated tablebase files are already included. You do not need to regenerate them just to look up a position.

### Clone the repository

```bash
git clone https://github.com/tablebase-lab/endgame-tablebases.git
cd endgame-tablebases
```

Always run the program with the **repository root as its working directory** so that the relative `data/` and `gaviota/` paths resolve correctly. The program opens the tablebase files in read/write mode, so the directory must be writable.

### Option A: IntelliJ IDEA

1. Open the repository root as a Java project.
2. Set the project SDK and language level to Java 25.
3. Mark `src/` as a Sources Root if it is not already configured.
4. Add `libs/JCB.jar` as a project/module library if it is not already recognized.
5. Open `src/dev/michalrelich/Main.java` and run `Main` with the project root as the working directory.

### Option B: command line

From the repository root, on Linux or macOS:

```bash
mkdir -p out
find src -name '*.java' > sources.txt
javac -encoding UTF-8 -cp libs/JCB.jar -d out @sources.txt
java -cp "out:libs/JCB.jar" dev.michalrelich.Main
```

On Windows (PowerShell):

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp libs/JCB.jar -d out $sources
java -cp "out;libs/JCB.jar" dev.michalrelich.Main
```

These commands compile the Java backend and run the console entry point; the interactive frontend is not required for the tutorial below.

## Tutorial: using Main.java

[`Main.java`](src/dev/michalrelich/Main.java) is the central entry point for the project. It provides examples of the main operations: displaying statistics, probing positions, regenerating the tablebase, and verifying it against Gaviota.

The current default entry point prints tablebase statistics and looks up three example positions. The generator and verification calls are commented out so that they do not run automatically.

### 1. Display tablebase statistics

```java
ThreePieceConstants.displayTablebaseStatistics();
```

This prints the total candidate and legal position counts, the number of indexed positions in each generated endgame, and the resulting position-space reductions.

### 2. Look up a position using FEN

Use `ThreePieceTablebaseLookup.retrieveResultByFen()` with a valid three-piece FEN string. For example:

```java
String fen = "8/8/8/k7/8/K7/6P1/8 b - - 0 1";
int dtm = ThreePieceTablebaseLookup.retrieveResultByFen(fen);
System.out.println("Mate in " + dtm + " moves for White.");
```

The expected result is `28`. In this position, Black is to move and White can force checkmate in 28 full moves.

FEN describes the board rank by rank, followed by the side to move, castling rights, en passant square, half-move clock, and full-move number. Use positions with exactly two kings and one additional piece. For three-piece probes, `- - 0 1` is the appropriate standard suffix for no castling rights and no en passant target, with default move counters.

Positive stored DTM values represent a forced mate by the side with the additional material. For the white-material examples below, that side is White. For color-reversed positions, interpret the mate distance in conjunction with the color of the additional piece. Zero indicates no positive mate distance (for example, drawn or already-terminal positions).

### 3. Try the longest mates

The three examples included in `Main.java` are the maximum-DTM examples for each generated endgame:

| Endgame | FEN | Expected DTM |
| --- | --- | ---: |
| KQK | `8/8/3k4/8/8/8/6Q1/7K w - - 0 1` | 10 |
| KRK | `8/8/8/8/8/2k5/1R6/K7 w - - 0 1` | 16 |
| KPK | `8/8/8/k7/8/K7/6P1/8 b - - 0 1` | 28 |

Change the FEN string to another legal three-piece position to experiment with the tablebase.

### 4. Use the precomputed lookup path

For repeated position queries, the integer-array API exposes a choice between conventional and precomputed indexing:

```java
import dev.michalrelich.engine.boardconversions.FENConversion;
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;
```

Inside `main()`:

```java
String fen = "8/8/3k4/8/8/8/6Q1/7K w - - 0 1";
int[] position = FENConversion.toIntArr(fen);
int pieceType = position[5] / 100;

int dtm = ThreePieceTablebaseLookup.retrieveResultByPosition(
        position, pieceType, true);
System.out.println(dtm);
```

Pass `true` to select precomputed indexing or `false` for conventional indexing. The first use of the precomputed path initializes the offset array; subsequent queries reuse it within the same JVM. The FEN convenience method uses conventional indexing.

For repeated calls involving color normalization, parse a fresh position array or pass a copy of the original array.

### 5. Regenerate the complete three-piece tablebase

> **Note:** Generation resets the existing binary tablebase files before rebuilding them. Keep a backup if you want to preserve the distributed data or previous experimental results.

Add the following import at the top of `Main.java`:

```java
import dev.michalrelich.tablebase.three_piece.ThreePieceAlgorithm;
```

Uncomment the generation call inside `main()`:

```java
ThreePieceAlgorithm.fullThreePieceGenerator();
```

Run `Main`. The console reports the endgame being generated and the mate depth currently being searched. Generation proceeds in the order KQK → KRK → KPK, and the output is written to the three `data/three_piece/` subdirectories.

### 6. Run exhaustive Gaviota verification

Add the verification import:

```java
import dev.michalrelich.verification.Verification;
```

Uncomment the verification call inside `main()`:

```java
Verification.gaviotaThreePieceCrossVerification();
```

The program uses the bundled Gaviota reference files and compares every candidate three-piece position. It reports per-endgame match counts, prints the details of any discrepancies, and ends with the aggregate comparison result.

The expected final counts are:

```text
Total positions compared: 5242880
Total positions matched:  5242880
```

Verification can be run against the distributed files without regenerating them. If both generation and verification are enabled, verification runs after generation completes.

### 7. Example Main.java with all operations

The following is a standalone entry-point example using the existing project methods. Enable generation or verification individually when needed.

```java
package dev.michalrelich;

import dev.michalrelich.tablebase.three_piece.ThreePieceAlgorithm;
import dev.michalrelich.tablebase.three_piece.ThreePieceConstants;
import dev.michalrelich.tablebase.three_piece.ThreePieceTablebaseLookup;
import dev.michalrelich.verification.Verification;

public class Main {
    static void main() {
        // ThreePieceAlgorithm.fullThreePieceGenerator();
        // Verification.gaviotaThreePieceCrossVerification();

        ThreePieceConstants.displayTablebaseStatistics();

        String[] examples = {
            "8/8/3k4/8/8/8/6Q1/7K w - - 0 1",
            "8/8/8/8/8/2k5/1R6/K7 w - - 0 1",
            "8/8/8/k7/8/K7/6P1/8 b - - 0 1"
        };

        for (String fen : examples) {
            int dtm = ThreePieceTablebaseLookup.retrieveResultByFen(fen);
            System.out.printf("%s --> mate in %d moves for White%n", fen, dtm);
        }
    }
}
```

## Repository structure

```text
endgame-tablebases/
├── src/dev/michalrelich/
│   ├── Main.java                         Console entry point
│   ├── engine/
│   │   ├── backend/                      Chess rules and constants
│   │   │   ├── helper/                   Check detection and helpers
│   │   │   ├── move/                     Move generation and pawn moves
│   │   │   └── positioncheck/            Position legality checks
│   │   ├── boardconversions/             FEN and board conversions
│   │   ├── exceptions/                  Board-related exceptions
│   │   └── frontend/                    Board and piece models, Swing viewer
│   ├── tablebase/
│   │   ├── shared/                      Symmetry and shared utilities
│   │   └── three_piece/
│   │       ├── ThreePieceAlgorithm.java  Retrograde generation
│   │       ├── ThreePieceTablebaseLookup.java
│   │       ├── IndexPrecomputer.java     Precomputed index offsets
│   │       ├── ThreePieceConstants.java  Counts and statistics
│   │       └── FileZeroPopulator.java    Binary file preparation
│   └── verification/
│       └── Verification.java            Exhaustive Gaviota comparison
├── data/three_piece/                    Generated tablebases
│   ├── KQK/KQK.bin
│   ├── KRK/KRK.bin
│   └── KPK/KPK.bin
├── gaviota/                             Independent reference tablebases
├── libs/                                JCB library and its license
├── LICENSE.txt
└── README.md
```

## Roadmap and research goals

I consider the three-piece Western chess backend finished, except for its formal benchmarking and frontend. My next steps are:

- [x] Implement the chess logic and legal position handling.
- [x] Generate the complete three-piece tablebase with symmetry and color reductions.
- [x] Implement position indexing and lookup.
- [x] Exhaustively cross-verify the three-piece results against Gaviota.
- [ ] Finish the formal performance benchmarks and publish reproducible results.
- [ ] Implement a complete interactive graphical interface using Java Swing.
- [ ] Adapt the interactive interface into a website, making the tablebase accessible through a browser.
- [ ] Move on to generating three-piece endgame tablebases for **chaturanga**.

### Comparative research across the chess family

The longer-term motivation of this project is to investigate how the rules of different chess-family games influence their endgames. Chaturanga, an early Indian ancestor of modern chess, is the next game I intend to study.

I want to compare the proportion of drawn positions in Western chess and chaturanga, initially for three-piece endgames and eventually for four-piece endgames. My initial hypothesis is that chaturanga will produce a larger proportion of draws. This is a hypothesis, not a conclusion; the aim is to test it using exhaustive computation. Since the historical rules of chaturanga are not known with complete certainty, the comparison will specify the exact ruleset used.

Other longer-term interests include exploring xiangqi and writing up the findings of these comparisons.

I am also interested in scaling the Western chess implementation to five-piece tablebases. Under my proposed storage scheme, I estimate that these could require roughly 100 GB at one byte per position, or about 25 GB for a two-bit-per-position outcome-only representation. These are projections, not completed five-piece results, and two-bit outcome storage would not preserve the full DTM values.

Ultimately, I want this project to serve both as an exploration of efficient exhaustive algorithms and as a computational tool for comparing the mathematical properties of games in the chess family.

## Acknowledgements and license

The chess backend, tablebase generation, indexing, storage, and lookup implementation were developed independently from scratch. Gaviota provides the external reference results; the bundled JCB library is used to access those results during cross-verification.

- Project license: [MIT License](LICENSE.txt).
- Bundled JCB library: [JCB license](libs/JCB-LICENSE.txt).
- Gaviota reference tablebase files: [`gaviota/`](gaviota/).

The project remains an independent programming and research effort; external reference data is used for validation, not for generating the project's own tablebase values.
