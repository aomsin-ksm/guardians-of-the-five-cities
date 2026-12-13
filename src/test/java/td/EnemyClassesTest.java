package td;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import td.core.DamageType;
import td.core.GameBalance;
import td.core.GameWorld;
import td.core.HitKind;
import td.core.PathTrack;
import td.core.Player;
import td.effect.CurseEffect;
import td.effect.SlowEffect;
import td.enemy.BasicEnemy;
import td.enemy.Boss;
import td.enemy.Enemy;
import td.enemy.EnemyFactory;
import wave.EnemyStats;
import wave.EnemyType;
import wave.Stage;

/**
 * ทดสอบสายศัตรู: {@link Enemy} (abstract) → {@link BasicEnemy}, {@link Boss} และตัวพิเศษ
 * รวมถึง {@link EnemyFactory} และเมธอดพื้นฐานของ Enemy ที่ยังไม่มีเทสต์ตรง ๆ
 * (heal, clearEffects, ความเร็วและเส้นทาง, ทำนายตำแหน่ง, การเดินต่อหลังตายเพื่อภาพ)
 */
class EnemyClassesTest {

    private static final PathTrack TRACK = new PathTrack(new double[][] {{0, 100}, {1000, 100}});

    /**
     * สร้างศัตรูพื้นฐานสำหรับทดสอบ (รางวัล 7 เหรียญ เสียชีวิต 2)
     *
     * @param hp                 HP เริ่มต้น
     * @param speedTilesPerSec   ความเร็ว (ช่องต่อวินาที)
     * @return ศัตรูใหม่ที่จุดเริ่มทาง
     */
    private static Enemy basic(double hp, double speedTilesPerSec) {
        return new BasicEnemy("e", "fire/fire_guardian", new EnemyStats(hp, speedTilesPerSec, 7, 2), TRACK);
    }

    /** BasicEnemy ไม่มีความสามารถพิเศษ: ไม่ใช่บอส ไม่ต้านสถานะ ไม่หันซ้ายตอนเริ่ม */
    @Test
    void basicEnemyHasNoSpecialAbility() {
        Enemy e = basic(100, 1);
        assertFalse(e.isBoss());
        assertFalse(e.isImmuneTo("slow"));
        assertFalse(e.isFacingLeft());
        assertEquals("e", e.getName());
        assertEquals("fire/fire_guardian", e.getAssetId());
        assertEquals(7, e.getReward());
        assertEquals(2, e.getLivesCost());
    }

    /** Boss เป็นศัตรู (Enemy) ที่ isBoss() = true ผ่าน polymorphism */
    @Test
    void bossOverridesIsBoss() {
        Enemy boss = new Boss("b", "fire/boss", new EnemyStats(1500, 0.5, 100, 20), TRACK);
        assertTrue(boss.isBoss());
        assertEquals(1500, boss.getMaxHp(), 0);
    }

    /** EnemyFactory: NORMAL/FAST ให้ BasicEnemy, BOSS ให้ Boss ทุกด่าน */
    @Test
    void factoryBuildsBasicAndBossForEveryStage() {
        for (Stage s : Stage.values()) {
            assertEquals(BasicEnemy.class, EnemyFactory.create(EnemyType.NORMAL, s, TRACK).getClass());
            assertEquals(BasicEnemy.class, EnemyFactory.create(EnemyType.FAST, s, TRACK).getClass());
            Enemy boss = EnemyFactory.create(EnemyType.BOSS, s, TRACK);
            assertInstanceOf(Boss.class, boss);
            assertTrue(boss.isBoss());
        }
    }

    /** ค่า HP ของศัตรูที่โรงงานสร้างต้องตรงกับค่าหลังปรับสมดุล (GameBalance) ของด่านนั้น */
    @Test
    void factoryAppliesBalanceToStats() {
        for (Stage s : Stage.values()) {
            for (EnemyType t : EnemyType.values()) {
                Enemy e = EnemyFactory.create(t, s, TRACK);
                EnemyStats expected = GameBalance.apply(s.statsFor(t), s);
                assertEquals(expected.hp(), e.getMaxHp(), 1e-9);
                assertEquals(expected.reward(), e.getReward());
                assertEquals(expected.lives(), e.getLivesCost());
            }
        }
    }

    /** ศัตรูเริ่มที่จุดแรกของทาง เดินตามความเร็ว (ช่อง/วินาที x 64 พิกเซล) */
    @Test
    void enemyWalksAlongPathAtItsSpeed() {
        Enemy e = basic(100, 2);
        assertEquals(0, e.getX(), 1e-9);
        e.update(1.0);
        assertEquals(128, e.getProgress(), 1e-9);
        assertEquals(128, e.getX(), 1e-9);
        assertEquals(100, e.getY(), 1e-9);
    }

    /** เดินไปทางขวา = ไม่หันซ้าย / ทางที่วิ่งย้อนซ้ายต้องหันซ้าย */
    @Test
    void facingFollowsMovementDirection() {
        Enemy right = basic(100, 1);
        right.update(0.5);
        assertFalse(right.isFacingLeft());
        PathTrack back = new PathTrack(new double[][] {{500, 100}, {0, 100}});
        Enemy left = new BasicEnemy("l", "x", new EnemyStats(100, 1, 1, 1), back);
        left.update(0.5);
        assertTrue(left.isFacingLeft());
    }

    /** ถึงปลายทางแล้วหยุดที่ปลายทางและตั้งสถานะ reachedBase */
    @Test
    void enemyStopsAtBase() {
        Enemy e = basic(100, 100);
        e.update(1.0);
        assertTrue(e.hasReachedBase());
        assertEquals(TRACK.getLength(), e.getProgress(), 1e-9);
        double x = e.getX();
        e.update(1.0);
        assertEquals(x, e.getX(), 0);
    }

    /** ฟื้น HP: ไม่เกิน HP สูงสุด */
    @Test
    void healCapsAtMaxHp() {
        Enemy e = basic(100, 0.0001);
        e.takeDamage(60, DamageType.PHYSICAL, HitKind.SINGLE);
        e.heal(20);
        assertEquals(60, e.getHp(), 1e-9);
        e.heal(1000);
        assertEquals(100, e.getHp(), 1e-9);
    }

    /** clearEffects ล้างสถานะทุกอย่าง (พระ Ash Monk ใช้) */
    @Test
    void clearEffectsRemovesEverything() {
        Enemy e = basic(100, 1);
        e.addEffect(new SlowEffect(0.4, 5));
        e.addEffect(new CurseEffect(5));
        e.clearEffects();
        assertFalse(e.hasEffect("slow"));
        assertFalse(e.hasEffect("curse"));
        assertEquals(1.0, e.currentSpeed(), 1e-9);
        assertEquals(7, e.getReward());
    }

    /** ศัตรูที่ตายแล้วไม่เดินและไม่รับดาเมจเพิ่ม */
    @Test
    void deadEnemyDoesNotMove() {
        Enemy e = basic(10, 1);
        e.takeDamage(100, DamageType.PHYSICAL, HitKind.SINGLE);
        assertTrue(e.isDead());
        e.update(1.0);
        assertEquals(0, e.getProgress(), 0);
    }

    /** predictPosition: ตำแหน่งในอีก 1 วินาที = เดินต่อด้วยความเร็วปัจจุบัน ไม่เกินปลายทาง และไม่ขยับตัวจริง */
    @Test
    void predictPositionLooksAhead() {
        Enemy e = basic(100, 2);
        double[] p = e.predictPosition(1.0);
        assertEquals(128, p[0], 1e-9);
        assertEquals(0, e.getX(), 0);
        double[] far = e.predictPosition(1000);
        assertEquals(TRACK.getLength(), far[0], 1e-9);
        assertEquals(0, e.predictPosition(-5)[0], 1e-9);
    }

    /** coastAfterDeath: ใช้กับภาพ ให้ผีเดินต่อหลังตาย แต่ไม่ถึงปลายทางและไม่ทำงานกับศัตรูที่ยังมีชีวิต */
    @Test
    void coastAfterDeathOnlyMovesDeadEnemies() {
        Enemy alive = basic(100, 2);
        alive.coastAfterDeath(1.0);
        assertEquals(0, alive.getProgress(), 0);
        Enemy dead = basic(10, 2);
        dead.takeDamage(100, DamageType.PHYSICAL, HitKind.SINGLE);
        dead.coastAfterDeath(1.0);
        assertEquals(128, dead.getProgress(), 1e-9);
        dead.coastAfterDeath(1000);
        assertEquals(TRACK.getLength() - 1, dead.getProgress(), 1e-9);
        assertFalse(dead.hasReachedBase());
    }

    /** ศัตรูที่ตายในโลกถูกเอาออก ได้เหรียญตามรางวัลรวมตัวคูณสาป (7 x 1.5 = 10.5 ปัดเป็น 11) */
    @Test
    void killingCursedEnemyPaysBonus() {
        GameWorld w = new GameWorld(TRACK, new Player(0, 20), new Random(1));
        Enemy e = basic(10, 0.0001);
        w.spawnEnemy(e);
        w.update(0);
        e.addEffect(new CurseEffect(5));
        e.takeDamage(1000, DamageType.PHYSICAL, HitKind.SINGLE);
        w.update(0.01);
        assertEquals(0, w.aliveEnemyCount());
        assertEquals(11, w.getPlayer().getCoins());
    }
}
