package td;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import td.game.GameSession;
import td.tower.TowerType;
import wave.Stage;

class GameSessionTest {

    private GameSession session() { return new GameSession(Stage.FIRE, new Random(1)); }

    @Test
    void startsWithConfiguredCoinsAnd20Lives() {
        GameSession s = session();
        assertEquals(td.core.GameBalance.START_COINS, s.getPlayer().getCoins());
        assertEquals(20, s.getPlayer().getLives());
        assertEquals(GameSession.State.RUNNING, s.getState());
    }

    @Test
    void placeTowerChargesFullPriceAndBlocksOccupiedSpot() {
        GameSession s = session();
        assertTrue(s.placeAt(0, TowerType.ARCHER));
        assertEquals(td.core.GameBalance.START_COINS - 50, s.getPlayer().getCoins());
        assertNotNull(s.towerAtSpot(0));
        assertFalse(s.placeAt(0, TowerType.ARCHER));
        assertFalse(s.placeAt(99, TowerType.ARCHER));
    }

    @Test
    void notEnoughMoneyFails() {
        GameSession s = session();
        int spot = 0;
        while (s.placeAt(spot, TowerType.DARK)) spot++;      // ซื้อจนเงินไม่พอ
        assertTrue(spot > 0);
        assertFalse(s.placeAt(spot, TowerType.DARK));
        assertNull(s.towerAtSpot(spot));
    }

    @Test
    void sellReturnsSixtyPercent() {
        GameSession s = session();
        s.placeAt(0, TowerType.ARCHER);
        assertTrue(s.sell(s.towerAtSpot(0)));
        assertEquals(td.core.GameBalance.START_COINS - 20, s.getPlayer().getCoins());
        assertNull(s.towerAtSpot(0));
    }

    @Test
    void pauseStopsTheGame() {
        GameSession s = session();
        s.skipWait();
        s.pause();
        s.update(5);
        assertEquals(0, s.getWorld().aliveEnemyCount());
        s.resume();
        s.update(0.1);
        assertEquals(1, s.getWorld().aliveEnemyCount());
    }

    @Test
    void doingNothingLosesTheGame() {
        GameSession s = session();
        s.skipWait();
        for (int i = 0; i < 100000 && s.getState() == GameSession.State.RUNNING; i++) s.update(0.1);
        assertEquals(GameSession.State.LOST, s.getState());
    }

    @Test
    void spawnedEnemyHasFixedHp() {
        GameSession s = session();
        s.skipWait();
        s.update(0.01);
        assertEquals(40, s.getWorld().getEnemies().get(0).getMaxHp(), 0);
    }
}
