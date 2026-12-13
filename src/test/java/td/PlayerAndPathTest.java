package td;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import td.core.PathTrack;
import td.core.Player;

class PlayerAndPathTest {

    @Test
    void spendFailsWhenNotEnoughCoinsAndChangesNothing() {
        Player p = new Player(40, 20);
        assertFalse(p.spend(50));
        assertEquals(40, p.getCoins());
        assertTrue(p.spend(40));
        assertEquals(0, p.getCoins());
    }

    @Test
    void livesStopAtZeroAndPlayerIsDefeated() {
        Player p = new Player(0, 3);
        p.loseLives(2);
        assertFalse(p.isDefeated());
        p.loseLives(10);
        assertEquals(0, p.getLives());
        assertTrue(p.isDefeated());
    }

    @Test
    void earnIgnoresNegativeAmounts() {
        Player p = new Player(10, 20);
        p.earn(-5);
        assertEquals(10, p.getCoins());
    }

    @Test
    void pathPositionIsInterpolatedAndClamped() {
        PathTrack t = new PathTrack(new double[][] {{0, 0}, {100, 0}, {100, 50}});
        assertEquals(150.0, t.getLength(), 1e-9);
        assertEquals(50.0, t.positionAt(50)[0], 1e-9);
        assertEquals(25.0, t.positionAt(125)[1], 1e-9);
        assertEquals(50.0, t.positionAt(9999)[1], 1e-9);
        assertEquals(0.0, t.positionAt(-5)[0], 1e-9);
    }

    @Test
    void pathFromCellsUsesCellCenters() {
        PathTrack t = PathTrack.fromCells(new int[][] {{0, 1}, {13, 1}});
        assertEquals(13 * 64.0, t.getLength(), 1e-9);
        assertEquals(32.0, t.positionAt(0)[0], 1e-9);
        assertEquals(96.0, t.positionAt(0)[1], 1e-9);
    }
}
