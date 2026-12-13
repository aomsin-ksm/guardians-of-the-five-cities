package td;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import td.map.StageMap;
import td.map.StageMaps;
import wave.Stage;

class StageMapTest {

    @Test
    void gridIs16x10AndPixelSizeIs1024x640() {
        assertEquals(16, StageMap.COLS);
        assertEquals(10, StageMap.ROWS);
        assertEquals(1024, StageMap.COLS * 64);
        assertEquals(640, StageMap.ROWS * 64);
    }

    @Test
    void spotCountsMatchMockups() {
        assertEquals(15, StageMaps.of(Stage.FIRE).getSpotCount());
        for (Stage s : new Stage[] {Stage.WIND, Stage.ICE, Stage.POISON, Stage.DARK}) {
            assertEquals(11, StageMaps.of(s).getSpotCount(), s.name());
        }
    }

    @Test
    void topRowIsDecorationAndSpotsAreInsideMap() {
        for (Stage s : Stage.values()) {
            StageMap m = StageMaps.of(s);
            for (int i = 0; i < m.getSpotCount(); i++) {
                int[] p = m.getSpot(i);
                assertTrue(p[1] >= 1 && p[1] < StageMap.ROWS, s + " spot " + i);
                assertTrue(p[0] >= 0 && p[0] < StageMap.COLS, s + " spot " + i);
            }
            for (int i = 0; i < m.getWaypointCount(); i++) {
                double[] w = m.getWaypoint(i);
                assertTrue(w[1] >= 64 && w[1] <= 640, s + " waypoint y");
                assertTrue(w[0] >= 0 && w[0] <= 1024, s + " waypoint x");
            }
        }
    }

    @Test
    void pathsHaveLengthAndNoDuplicateSpots() {
        for (Stage s : Stage.values()) {
            StageMap m = StageMaps.of(s);
            assertTrue(m.toTrack().getLength() > 1000, s.name());
            for (int i = 0; i < m.getSpotCount(); i++) {
                int[] p = m.getSpot(i);
                assertEquals(i, m.spotIndexAt(p[0], p[1]));
            }
        }
    }
}
