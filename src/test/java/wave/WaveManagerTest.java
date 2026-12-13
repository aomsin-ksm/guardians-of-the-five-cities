package wave;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class WaveManagerTest {

    private static final double DT = 0.1;

    @Test
    void bossAppearsOnlyInFinalWaveAndSpawnsLast() {
        for (int w = 1; w < WaveTemplate.WAVE_COUNT; w++) {
            assertEquals(0, (int) WaveTemplate.countsOf(w).getOrDefault(EnemyType.BOSS, 0), "wave " + w);
        }
        assertEquals(1, (int) WaveTemplate.countsOf(10).getOrDefault(EnemyType.BOSS, 0));
        List<WaveTemplate.SpawnEvent> ev = WaveTemplate.timelineOf(10);
        assertEquals(EnemyType.BOSS, ev.get(ev.size() - 1).type());
    }

    @Test
    void waveTotalsMatchSpreadsheet() {
        int[] expected = {8, 10, 12, 16, 14, 20, 21, 26, 31, 20};
        int sum = 0;
        for (int w = 1; w <= 10; w++) {
            assertEquals(expected[w - 1], WaveTemplate.totalOf(w), "wave " + w);
            sum += WaveTemplate.totalOf(w);
        }
        assertEquals(178, sum);
    }

    @Test
    void hpAndSpeedAreFixedPerMonster() {
        // HP ตามตารางในชีต (ไม่คูณตามด่านหรือเวฟ) ลำดับ: Normal, Fast, Special, Boss ของ Fire, Wind, Ice, Poison, Dark
        double[][] hp = {{40, 25, 90, 1500}, {50, 35, 90, 1800}, {60, 40, 100, 1500}, {60, 60, 160, 1500}, {60, 60, 160, 1800}};
        // ความเร็ว (ช่อง/วินาที): ทหาร 1.0, นักวิ่ง 2.0, บอส 0.5 เท่ากันทุกด่าน
        for (Stage st : Stage.values()) {
            for (EnemyType t : EnemyType.values()) {
                assertEquals(hp[st.ordinal()][t.ordinal()], st.statsFor(t).hp(), 0);
            }
            assertEquals(1.0, st.statsFor(EnemyType.NORMAL).speed(), 1e-9);
            assertEquals(2.0, st.statsFor(EnemyType.FAST).speed(), 1e-9);
            assertEquals(0.5, st.statsFor(EnemyType.BOSS).speed(), 1e-9);
            assertEquals(10, st.statsFor(EnemyType.BOSS).lives());
            // มอนพิเศษไม่เร็วกว่านักวิ่งของด่านเดียวกัน
            assertTrue(st.statsFor(EnemyType.SPECIAL).speed() <= st.statsFor(EnemyType.FAST).speed());
        }
        EnemyStats ifrit = Stage.FIRE.statsFor(EnemyType.SPECIAL);
        assertEquals(90, ifrit.hp(), 0);
        assertEquals(1.5, ifrit.speed(), 1e-9);
        assertEquals(15, ifrit.reward());
        assertEquals(2, ifrit.lives());
        EnemyStats orc = Stage.POISON.statsFor(EnemyType.SPECIAL);
        assertEquals(160, orc.hp(), 0);
        assertEquals(0.9, orc.speed(), 1e-9);
        assertEquals(22, orc.reward());
        // เหรียญยังตามสูตรชีต: Crown Guardian 240, Skeleton Warrior 6
        assertEquals(240, Stage.DARK.statsFor(EnemyType.BOSS).reward());
        assertEquals(6, Stage.WIND.statsFor(EnemyType.NORMAL).reward());
    }

    @Test
    void goldPerStageMatchesSpreadsheetTotals() {
        int[] expected = {1277, 1496, 1733, 1846, 2064};
        for (Stage s : Stage.values()) {
            int total = 0;
            for (int w = 1; w <= 10; w++) total += WaveTemplate.goldOf(w, s);
            assertEquals(expected[s.ordinal()], total, s.name());
        }
        assertEquals(40, WaveTemplate.goldOf(1, Stage.FIRE));
        assertEquals(281, WaveTemplate.goldOf(10, Stage.FIRE));
        assertEquals(452, WaveTemplate.goldOf(10, Stage.DARK));
    }

    @Test
    void firstWaveWaitsForPlayerThenAutoStartsNextWaves() {
        WaveManager m = new WaveManager();
        for (int i = 0; i < 1000; i++) m.update(DT, 0);
        assertEquals(WaveManager.State.WAITING, m.getState());
        assertEquals(0, m.getWave());

        assertTrue(m.startNextWave());
        assertEquals(1, m.getWave());
        int spawned = 0;
        for (int i = 0; i < 200; i++) spawned += m.update(DT, spawned).size() ;
        assertEquals(8, spawned);
    }

    @Test
    void wholeGameFinishesAfterTenWaves() {
        WaveManager m = new WaveManager();
        m.startNextWave();
        int total = 0;
        int alive = 0;
        for (int i = 0; i < 100000 && !m.isFinished(); i++) {
            int n = m.update(DT, alive).size();
            total += n;
            alive = 0;          // ฆ่าทุกตัวทันที
        }
        assertTrue(m.isFinished());
        assertEquals(178, total);
        assertFalse(m.startNextWave());
    }
}
