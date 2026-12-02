package edu.upc.epsevg.prop.bombardment.player;

import edu.upc.epsevg.prop.bombardment.GameStatus;
import edu.upc.epsevg.prop.bombardment.Move;
import edu.upc.epsevg.prop.bombardment.PlayerType;
import edu.upc.epsevg.prop.bombardment.engine.GameRecord;
import edu.upc.epsevg.prop.bombardment.engine.GameRunner;
import edu.upc.epsevg.prop.bombardment.engine.MoveOutcome;
import edu.upc.epsevg.prop.bombardment.engine.PlayerHandle;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class ModelReferenceTest {

    private enum Result {
        BLANCAS(PlayerType.PLAYER1), NEGRAS(PlayerType.PLAYER2),
        TABLAS(null), EN_CURSO(null);

        private final PlayerType winner;

        Result(PlayerType winner) {
            this.winner = winner;
        }
    }

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/casos-i01.csv", numLinesToSkip = 1)
    void appliesReferenceMoveToACopy(String id, String initialFen, String notation,
            String finalFen, Result result, String legalMoves) {
        GameStatus parent = GameStatus.fromFen(initialFen);
        assertFalse(parent.isGameOver());
        List<String> moves = parent.getMoves().stream().map(Move::toString).sorted().toList();
        assertEquals(List.of(legalMoves.split(" ")).stream().sorted().toList(), moves);

        Move move = Move.parse(notation);
        assertTrue(parent.isLegal(move));
        GameStatus child = new GameStatus(parent);
        child.movePiece(move);

        assertEquals(finalFen, child.toFen());
        assertStoneCounts(finalFen, child);
        assertEquals(result.winner, child.getWinner());
        assertEquals(result != Result.EN_CURSO, child.isGameOver());
        assertEquals(result == Result.TABLAS, child.isDraw());
        assertEquals(parent.getCurrentPlayer().opposite(), child.getCurrentPlayer());
        assertEquals(move, child.getLastMove());
        assertEquals(1, child.getPlies());
        if (child.isGameOver()) {
            assertTrue(child.getMoves().isEmpty());
            assertFalse(child.isLegal(move));
        }

        assertEquals(initialFen, parent.toFen());
        assertStoneCounts(initialFen, parent);
        assertFalse(parent.isGameOver());
        assertNull(parent.getLastMove());
        assertEquals(0, parent.getPlies());
    }

    private static void assertStoneCounts(String fen, GameStatus status) {
        assertEquals(fen.chars().filter(cell -> cell == 'W').count(),
                status.getStoneCount(PlayerType.PLAYER1));
        assertEquals(fen.chars().filter(cell -> cell == 'B').count(),
                status.getStoneCount(PlayerType.PLAYER2));
    }

    @ParameterizedTest
    @CsvSource({
        "..../B..B/W.../.... w, a2-a3, a2-b1, a2-b2, a3*",
        "..../B.../W..W/.... b, a3-a2, a3-b4, a3-b3, a2*"
    })
    void rejectsCaptureBackwardHorizontalAndOpponentExplosion(String fen,
            String occupied, String backward, String horizontal, String rivalExplosion) {
        GameStatus state = GameStatus.fromFen(fen);
        for (String notation : List.of(occupied, backward, horizontal, rivalExplosion)) {
            Move move = Move.parse(notation);
            assertFalse(state.isLegal(move), notation);
            assertThrows(IllegalArgumentException.class, () -> state.movePiece(move), notation);
        }
        assertEquals(fen, state.toFen());
        assertEquals(0, state.getPlies());
    }

    @Test
    void matrixAndFenAgreeOnCoordinatesAndTurn() {
        byte[][] board = {
            {0, 0, 0, 0},
            {0, 1, 0, 0},
            {0, 0, 0, -1},
            {0, 0, 0, 0}
        };
        GameStatus state = new GameStatus(board, PlayerType.PLAYER2);
        assertEquals("..../...B/.W../.... b", state.toFen());
        assertEquals(1, state.getPos(1, 1));
        assertEquals(-1, state.getPos(3, 2));
        assertEquals(PlayerType.PLAYER2, state.getCurrentPlayer());
        assertEquals(state, GameStatus.fromFen(state.toFen()));
    }

    @ParameterizedTest
    @CsvSource({
        ".W../..../...B/.... b, GOAL, PLAYER1",
        "..../..../..../.B.. w, ANNIHILATION, PLAYER2",
        "..../..../..../.... b, DRAW,"
    })
    void engineDoesNotRequestMovesFromATerminalPosition(String fen,
            GameRecord.End end, PlayerType winner) {
        PlayerHandle observer = new PlayerHandle() {
            @Override
            public String getName() {
                return "observador";
            }

            @Override
            public MoveOutcome requestMove(GameStatus state, long timeMs) {
                return fail("El motor pidió una jugada desde una posición terminal");
            }

            @Override
            public void close() {
                // Este observador no abre procesos ni otros recursos.
            }
        };
        GameRecord game = GameRunner.play(observer, observer, GameStatus.fromFen(fen), 200, null);
        assertEquals(end, game.end);
        assertEquals(winner, game.winner);
        assertTrue(game.plies.isEmpty());
    }
}
