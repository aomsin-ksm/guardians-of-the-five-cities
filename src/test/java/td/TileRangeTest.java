package td;

import org.junit.jupiter.api.Test;
import td.core.TileRange;
import td.map.StageMap;
import td.map.StageMaps;
import td.tower.TowerCatalog;
import td.tower.TowerType;
import wave.Stage;

import static org.junit.jupiter.api.Assertions.*;

/** ระยะยิงแบบบล็อก: ช่องที่ไฮไลต์ = ช่องที่ยิงได้ */
class TileRangeTest {

    @Test
    void rangeTwoIsA3x3Block() {
        double cx = 2 * 64 + 32, cy = 3 * 64 + 32, r = 2 * 64;
        int count = 0;
        for (int c = 0; c < StageMap.COLS; c++)
            for (int rw = 0; rw < StageMap.ROWS; rw++) {
                boolean in = TileRange.containsTile(cx, cy, r, c, rw);
                boolean expected = Math.abs(c - 2) <= 1 && Math.abs(rw - 3) <= 1;
                assertEquals(expected, in, "tile " + c + "," + rw);
                if (in) count++;
            }
        assertEquals(9, count);
    }

    @Test
    void enemyIsInRangeExactlyWhenItsTileIs() {
        double cx = 160, cy = 224, r = 128;
        assertTrue(TileRange.contains(cx, cy, r, 100, 160));    // ช่อง (1,2) ในบล็อก
        assertTrue(TileRange.contains(cx, cy, r, 250, 290));    // ช่อง (3,4) มุมบล็อก
        assertFalse(TileRange.contains(cx, cy, r, 290, 224));   // ช่อง (4,3) นอกบล็อก แม้ห่างแค่ 130 px
        assertFalse(TileRange.contains(cx, cy, r, 160, 352));   // ช่อง (2,5) ขอบวงพอดี ไม่นับ
    }

    @Test
    void towerSpotsAreNeverOnThePath() {
        for (Stage s : Stage.values()) {
            StageMap m = StageMaps.of(s);
            boolean[][] onPath = new boolean[StageMap.COLS][StageMap.ROWS];
            for (int i = 0; i + 1 < m.getWaypointCount(); i++) {
                double[] a = m.getWaypoint(i), b = m.getWaypoint(i + 1);
                for (int k = 0; k <= 100; k++) {
                    int c = (int) ((a[0] + (b[0] - a[0]) * k / 100) / 64), rw = (int) ((a[1] + (b[1] - a[1]) * k / 100) / 64);
                    if (c < StageMap.COLS && rw < StageMap.ROWS) onPath[c][rw] = true;
                }
            }
            for (int i = 0; i < m.getSpotCount(); i++) {
                int[] sp = m.getSpot(i);
                assertFalse(onPath[sp[0]][sp[1]], s + " spot " + i);
            }
            assertTrue(TowerCatalog.of(TowerType.ARCHER).range() > 0);
        }
    }
}
