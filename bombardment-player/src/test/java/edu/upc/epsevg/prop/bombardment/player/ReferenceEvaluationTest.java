package edu.upc.epsevg.prop.bombardment.player;

import edu.upc.epsevg.prop.bombardment.GameStatus;
import edu.upc.epsevg.prop.bombardment.Move;
import edu.upc.epsevg.prop.bombardment.PlayerType;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReferenceEvaluationTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/casos-i02.csv", numLinesToSkip = 1)
    void checksTheSizeOfTheReferenceTree(String id, String fen, int depth,
            String expectedMove, int expectedValue, int expectedNodes) {
        GameStatus root = GameStatus.fromFen(fen);
        assertTrue(root.isLegal(Move.parse(expectedMove)));
        assertTrue(depth == 1 || depth == 2);

        List<Move> moves = root.getMoves();
        int nodes = 1 + moves.size();
        if (depth == 2) {
            for (Move move : moves) {
                GameStatus child = new GameStatus(root);
                child.movePiece(move);
                nodes += child.getMoves().size();
            }
        }
        assertEquals(expectedNodes, nodes);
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
