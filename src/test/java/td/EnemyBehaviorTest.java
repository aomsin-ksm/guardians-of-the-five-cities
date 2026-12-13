package td;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import td.core.DamageType;
import td.core.GameWorld;
import td.core.HitKind;
import td.core.PathTrack;
import td.core.Player;
import td.effect.BurnEffect;
import td.effect.SlowEffect;
import td.enemy.*;
import wave.EnemyStats;
import wave.EnemyType;
import wave.Stage;

class EnemyBehaviorTest {

    private static final PathTrack TRACK = new PathTrack(new double[][] {{0, 100}, {1000, 100}});

    private static GameWorld world() { return new GameWorld(TRACK, new Player(0, 20), new Random(1)); }

    private static Enemy make(Stage stage, EnemyType type, GameWorld w) {
        Enemy e = EnemyFactory.create(type, stage, TRACK);
        w.spawnEnemy(e);
        w.update(0);
        return e;
    }

    @Test
    void factoryPicksAbilityClassPerStage() {
        GameWorld w = world();
        assertTrue(make(Stage.FIRE, EnemyType.SPECIAL, w) instanceof Ifrit);
        assertTrue(make(Stage.WIND, EnemyType.SPECIAL, w) instanceof ShieldBearer);
        assertTrue(make(Stage.ICE, EnemyType.SPECIAL, w) instanceof IceGolem);
        assertTrue(make(Stage.POISON, EnemyType.SPECIAL, w) instanceof Orc);
        assertTrue(make(Stage.DARK, EnemyType.SPECIAL, w) instanceof AshMonk);
        assertTrue(make(Stage.FIRE, EnemyType.NORMAL, w) instanceof BasicEnemy);
        assertTrue(make(Stage.DARK, EnemyType.BOSS, w).isBoss());
    }

    @Test
    void ifritRevivesOnceWith30PercentHp() {
        GameWorld w = world();
        Ifrit e = (Ifrit) make(Stage.FIRE, EnemyType.SPECIAL, w);
        double max = e.getMaxHp();
        e.takeDamage(max, DamageType.PHYSICAL, HitKind.SINGLE);
        assertFalse(e.isDead());
        assertTrue(e.hasRevived());
        assertEquals(max * 0.3, e.getHp(), 1e-6);
        // ระหว่างฟื้นไม่รับดาเมจ
        e.takeDamage(50, DamageType.PHYSICAL, HitKind.SINGLE);
        assertEquals(max * 0.3, e.getHp(), 1e-6);
        e.update(1.1);
        e.takeDamage(max, DamageType.PHYSICAL, HitKind.SINGLE);
        assertTrue(e.isDead());
    }

    @Test
    void shieldHalvesSingleHitsUntilSixHitsThenBreaks() {
        GameWorld w = world();
        ShieldBearer e = (ShieldBearer) make(Stage.WIND, EnemyType.SPECIAL, w);
        double hp = e.getHp();
        for (int i = 0; i < 6; i++) e.takeDamage(10, DamageType.PHYSICAL, HitKind.SINGLE);
        assertEquals(hp - 30, e.getHp(), 1e-9);
        assertFalse(e.hasShield());
        e.takeDamage(10, DamageType.PHYSICAL, HitKind.SINGLE);
        assertEquals(hp - 40, e.getHp(), 1e-9);
    }

    @Test
    void shieldIgnoresAreaAndDot() {
        GameWorld w = world();
        ShieldBearer e = (ShieldBearer) make(Stage.WIND, EnemyType.SPECIAL, w);
        double hp = e.getHp();
        e.takeDamage(20, DamageType.PHYSICAL, HitKind.AREA);
        e.takeDamage(5, DamageType.POISON, HitKind.DOT);
        assertEquals(hp - 25, e.getHp(), 1e-9);
        assertEquals(6, e.getShieldHitsLeft());
    }

    @Test
    void golemArmorReducesHitsAndFireBreaksIt() {
        GameWorld w = world();
        IceGolem e = (IceGolem) make(Stage.ICE, EnemyType.SPECIAL, w);
        double hp = e.getHp();
        e.takeDamage(10, DamageType.PHYSICAL, HitKind.SINGLE);
        assertEquals(hp - 6, e.getHp(), 1e-9);
        e.takeDamage(10, DamageType.FIRE, HitKind.SINGLE);
        assertTrue(e.isArmorBroken());
        assertEquals(hp - 16, e.getHp(), 1e-9);
        e.takeDamage(10, DamageType.PHYSICAL, HitKind.SINGLE);   // เกราะแตกอยู่: เต็ม
        assertEquals(hp - 26, e.getHp(), 1e-9);
        e.update(3.1);
        assertFalse(e.isArmorBroken());
        e.takeDamage(10, DamageType.PHYSICAL, HitKind.SINGLE);
        assertEquals(hp - 32, e.getHp(), 1e-9);
    }

    @Test
    void golemArmorNeverBlocksCompletely() {
        GameWorld w = world();
        IceGolem e = (IceGolem) make(Stage.ICE, EnemyType.SPECIAL, w);
        double hp = e.getHp();
        e.takeDamage(4, DamageType.POISON, HitKind.SINGLE);
        assertEquals(hp - 1, e.getHp(), 1e-9);
        e.takeDamage(4, DamageType.POISON, HitKind.DOT);          // DOT ไม่ถูกเกราะ
        assertEquals(hp - 5, e.getHp(), 1e-9);
    }

    @Test
    void orcImmuneToSlowAndEnragesBelowHalfHp() {
        GameWorld w = world();
        Orc e = (Orc) make(Stage.POISON, EnemyType.SPECIAL, w);
        e.addEffect(new SlowEffect(0.4, 2));
        assertFalse(e.hasEffect("slow"));
        double base = e.currentSpeed();
        e.takeDamage(e.getMaxHp() * 0.6, DamageType.PHYSICAL, HitKind.SINGLE);
        e.update(0.1);
        assertTrue(e.isEnraged());
        assertEquals(base * 1.3, e.currentSpeed(), 1e-9);
    }

    @Test
    void monkPulseCleansesAndHealsNearbyAllies() {
        GameWorld w = world();
        AshMonk monk = (AshMonk) make(Stage.DARK, EnemyType.SPECIAL, w);
        Enemy ally = make(Stage.DARK, EnemyType.NORMAL, w);
        ally.takeDamage(ally.getMaxHp() * 0.5, DamageType.PHYSICAL, HitKind.SINGLE);
        ally.addEffect(new BurnEffect(1, 10));
        monk.takeDamage(monk.getMaxHp() * 0.5, DamageType.PHYSICAL, HitKind.SINGLE);
        double allyHp = ally.getHp();
        double monkHp = monk.getHp();
        w.update(4.1);
        assertFalse(ally.hasEffect("burn"));
        assertTrue(ally.getHp() >= allyHp + ally.getMaxHp() * 0.05 - 1e-6);
        assertTrue(monk.getHp() >= monkHp + monk.getMaxHp() * 0.10 - 1e-6);
    }

    @Test
    void enemyEntersBaseAndCostsLives() {
        GameWorld w = world();
        Enemy e = make(Stage.FIRE, EnemyType.NORMAL, w);
        for (int i = 0; i < 400; i++) w.update(0.1);
        assertEquals(19, w.getPlayer().getLives());
        assertEquals(0, w.aliveEnemyCount());
        assertTrue(e.hasReachedBase());
    }

    @Test
    void killingEnemyGivesGold() {
        GameWorld w = world();
        Enemy e = make(Stage.FIRE, EnemyType.NORMAL, w);
        e.takeDamage(1e6, DamageType.PHYSICAL, HitKind.SINGLE);
        w.update(0.1);
        assertEquals((int) Math.round(5 * td.core.GameBalance.GOLD_SCALE), w.getPlayer().getCoins());
    }
}
