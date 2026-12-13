package td;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import td.core.GameEvent;
import td.core.GameWorld;
import td.core.PathTrack;
import td.core.Player;
import td.enemy.BasicEnemy;
import td.enemy.Enemy;
import td.tower.*;
import wave.EnemyStats;

class TowerBehaviorTest {

    private static final PathTrack TRACK = new PathTrack(new double[][] {{0, 100}, {2000, 100}});

    private GameWorld world() { return new GameWorld(TRACK, new Player(1000, 20), new Random(1)); }

    /** ศัตรูนิ่ง ๆ ที่ระยะ x (speed ต่ำมาก) */
    private Enemy enemyAt(GameWorld w, double x, double hp) {
        Enemy e = new BasicEnemy("t", "fire/fire_guardian", new EnemyStats(hp, 0.0001, 5, 1), TRACK);
        w.spawnEnemy(e);
        w.update(0);
        try {
            var m = Enemy.class.getDeclaredMethod("setProgress", double.class);
            m.setAccessible(true);
            m.invoke(e, x);
        } catch (Exception ex) { throw new RuntimeException(ex); }
        return e;
    }

    @Test
    void catalogMatchesTowerReadme() {
        assertEquals(50, TowerCatalog.ARCHER.price());
        assertEquals(90, TowerCatalog.CANNON.price());
        assertEquals(70, TowerCatalog.FIRE.price());
        assertEquals(100, TowerCatalog.WIND.price());
        assertEquals(75, TowerCatalog.ICE.price());
        assertEquals(85, TowerCatalog.POISON.price());
        assertEquals(110, TowerCatalog.DARK.price());
        assertEquals(3.0, TowerCatalog.WIND.range(), 0);
        assertEquals(20, TowerCatalog.CANNON.damage(), 0);
    }

    @Test
    void factoryBuildsEveryType() {
        for (TowerType t : TowerType.values()) {
            Tower tw = TowerFactory.create(t, 0, 0);
            assertEquals(t, tw.getType());
            assertEquals(TowerCatalog.of(t).price(), tw.getPrice());
        }
    }

    @Test
    void sellGivesSixtyPercent() {
        GameWorld w = world();
        Tower t = new CannonTower(100, 200);
        assertTrue(w.placeTower(t));
        int coins = w.getPlayer().getCoins();
        assertTrue(w.sellTower(t));
        assertEquals(coins + 54, w.getPlayer().getCoins());
    }

    @Test
    void archerHitsFirstEnemyInRange() {
        GameWorld w = world();
        Enemy front = enemyAt(w, 300, 100);
        Enemy back = enemyAt(w, 250, 100);
        w.placeTower(new ArcherTower(280, 164));
        w.update(0.01);
        assertEquals(90, front.getHp(), 1e-6);
        assertEquals(100, back.getHp(), 1e-6);
    }

    @Test
    void towerIgnoresEnemyOutOfRange() {
        GameWorld w = world();
        Enemy e = enemyAt(w, 900, 100);
        w.placeTower(new ArcherTower(100, 164));
        w.update(0.01);
        assertEquals(100, e.getHp(), 1e-6);
    }

    @Test
    void cannonHitsEverythingWithin3x3() {
        GameWorld w = world();
        Enemy a = enemyAt(w, 300, 100);
        Enemy b = enemyAt(w, 380, 100);   // ห่าง 80 <= 96
        Enemy c = enemyAt(w, 200, 100);   // ห่าง 100 > 96
        w.placeTower(new CannonTower(300, 164));
        w.update(0.01);
        assertEquals(80, a.getHp(), 1e-6);
        assertEquals(80, b.getHp(), 1e-6);
        assertEquals(100, c.getHp(), 1e-6);
    }

    @Test
    void windPierceHitsEnemiesOnLineOnly() {
        GameWorld w = world();
        Enemy a = enemyAt(w, 300, 100);
        Enemy b = enemyAt(w, 400, 100);
        Enemy far = enemyAt(w, 600, 100);        // เกินระยะคลื่น
        w.placeTower(new WindTower(250, 100));
        w.update(0.01);
        assertEquals(93, a.getHp(), 1e-6);
        assertEquals(93, b.getHp(), 1e-6);
        assertEquals(100, far.getHp(), 1e-6);
    }

    @Test
    void fireBurnsIceSlowsPoisonStacksDarkCurses() {
        GameWorld w = world();
        Enemy e = enemyAt(w, 300, 1000);
        w.placeTower(new FireTower(300, 164));
        w.placeTower(new IceTower(300, 164 + 1));
        w.placeTower(new PoisonTower(300, 164 + 2));
        w.placeTower(new DarkTower(300, 164 + 3));
        w.update(0.01);
        assertTrue(e.hasEffect("burn"));
        assertTrue(e.hasEffect("slow"));
        assertTrue(e.hasEffect("poison"));
        assertTrue(e.hasEffect("curse"));
    }

    @Test
    void shotEventIsEmitted() {
        GameWorld w = world();
        enemyAt(w, 300, 100);
        w.placeTower(new ArcherTower(300, 164));
        w.drainEvents();
        w.update(0.01);
        List<GameEvent> ev = w.drainEvents();
        assertTrue(ev.stream().anyMatch(x -> x.kind() == GameEvent.Kind.TOWER_SHOT));
        assertTrue(w.drainEvents().isEmpty());
    }

    @Test
    void cannotBuyWithoutMoney() {
        GameWorld w = new GameWorld(TRACK, new Player(10, 20), new Random(1));
        assertFalse(w.placeTower(new DarkTower(0, 0)));
        assertEquals(0, w.getTowers().size());
    }
}
