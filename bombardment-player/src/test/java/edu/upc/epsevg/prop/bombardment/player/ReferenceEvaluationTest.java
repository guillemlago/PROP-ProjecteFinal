package edu.upc.epsevg.prop.bombardment.player;

import edu.upc.epsevg.prop.bombardment.GameStatus;
import edu.upc.epsevg.prop.bombardment.Move;
import edu.upc.epsevg.prop.bombardment.PlayerType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReferenceEvaluationTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/casos-i02.csv", numLinesToSkip = 1)
    void checksTheManuallyAnnotatedReferenceTree(String id, String fen, int depth,
            String expectedMove, int expectedValue, int expectedNodes, String branches) {
        GameStatus root = GameStatus.fromFen(fen);
        PlayerType rootPlayer = root.getCurrentPlayer();
        assertTrue(depth == 1 || depth == 2);

        List<Move> moves = root.getMoves();
        String[] annotatedBranches = branches.split(" ");
        assertEquals(moves.size(), annotatedBranches.length);
        List<Integer> annotatedValues = new ArrayList<>();
        int nodes = 1 + moves.size();

        for (int i = 0; i < moves.size(); i++) {
            String[] annotation = annotatedBranches[i].split(":");
            String[] line = annotation[0].split("/");
            int branchValue = Integer.parseInt(annotation[1]);
            Move move = moves.get(i);
            assertEquals(move, Move.parse(line[0]), annotatedBranches[i]);

            GameStatus child = new GameStatus(root);
            child.movePiece(move);
            if (depth == 2 && !child.isGameOver()) {
                nodes += child.getMoves().size();
                // Una victòria rival assoleix el valor mínim possible de la branca.
                assertEquals(2, line.length, annotatedBranches[i]);
                child.movePiece(Move.parse(line[1]));
                assertTrue(child.isGameOver(), annotatedBranches[i]);
                assertEquals(rootPlayer.opposite(), child.getWinner(), annotatedBranches[i]);
            } else {
                assertEquals(1, line.length, annotatedBranches[i]);
            }
            assertEquals(branchValue, MyPlayer.evaluate(child, rootPlayer), annotatedBranches[i]);
            annotatedValues.add(branchValue);
        }

        int bestValue = Collections.max(annotatedValues);
        assertEquals(expectedValue, bestValue);
        assertEquals(Move.parse(expectedMove), moves.get(annotatedValues.indexOf(bestValue)));
        assertEquals(expectedNodes, nodes);
        assertEquals(fen, root.toFen());
    }

    @ParameterizedTest
    @CsvSource({
        "..../W.../...B/.... w, a3-a4, 1000",
        "..../...W/B.../.... b, a2-a1, 1000",
        "..../..../BB../WW.W w, a1*, 1000",
        "..../..../BB../WW.W w, b1*, 1000",
        "..../..../BB../WW.W w, b1-c2, 1",
        "..../..../BB../WW.W w, d1*, 0",
        "..../..../BB../W... w, a1*, 0",
        "..../..../BW../.... w, b2-a3, 0",
        "..../..../BW../.... w, b2-a3 a2-a1, -1000",
        "..../..../BW../.... w, b2-b3 a2-a1, -1000",
        "..../..../BW../.... w, b2-c3 a2-a1, -1000",
        "..../..../BW../.... w, b2*, 0",
        "..../WB../..../.... b, b3-a2 a3-a4, -1000",
        "..../WB../..../.... b, b3-b2 a3-a4, -1000",
        "..../WB../..../.... b, b3-c2 a3-a4, -1000",
        "..../WB../..../.... b, b3*, 0",
        "..../..../...B/W... w, a1-a2 d2-c1, -1000",
        "..../..../...B/W... w, a1-b2 d2-c1, -1000",
        "..../..../...B/W... w, a1*, -1000"
    })
    void scoresLeavesFromTheRootPlayersPerspective(String fen, String moves, int expected) {
        GameStatus leaf = GameStatus.fromFen(fen);
        PlayerType root = leaf.getCurrentPlayer();
        for (String move : moves.split(" ")) {
            leaf.movePiece(Move.parse(move));
        }
        assertEquals(expected, MyPlayer.evaluate(leaf, root));
        assertEquals(-expected, MyPlayer.evaluate(leaf, root.opposite()));
    }
}
