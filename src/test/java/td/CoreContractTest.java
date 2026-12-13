package td;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import org.junit.jupiter.api.Test;

import td.core.DamageType;
import td.core.Damageable;
import td.core.Drawable;
import td.core.GameConstants;
import td.core.GameEvent;
import td.core.GameObject;
import td.core.HitKind;
import td.core.Updatable;
import td.enemy.BasicEnemy;
import td.enemy.Enemy;
import td.core.PathTrack;
import td.tower.ArcherTower;
import td.tower.Tower;
import wave.EnemyStats;

/**
 * ทดสอบ "สัญญา" พื้นฐานของแพ็กเกจ {@code td.core}: interface {@link Drawable}, {@link Updatable},
 * {@link Damageable}, คลาสแม่ {@link GameObject}, ค่าคงที่ {@link GameConstants}, enum ชนิดดาเมจ
 * และ record {@link GameEvent}
 *
 * <p>เน้นให้เห็นว่าป้อมและศัตรู (คนละสาย inheritance) ใช้ interface ชุดเดียวกัน
 * ชั้น GUI จึงทำงานกับ {@code Drawable} ได้โดยไม่ต้องรู้ชนิดจริง (polymorphism)
 */
class CoreContractTest {

    private static final PathTrack TRACK = new PathTrack(new double[][] {{0, 100}, {1000, 100}});

    /** GameObject ที่เล็กที่สุดสำหรับทดสอบ: เปิด setPosition (ซึ่งเป็น protected) ให้ใช้ได้ */
    private static class Dot extends GameObject {
        /** จำนวนครั้งที่ update ถูกเรียก */
        int updates = 0;

        /**
         * @param x ตำแหน่ง x เริ่มต้น
         * @param y ตำแหน่ง y เริ่มต้น
         */
        Dot(double x, double y) { super(x, y); }

        /**
         * ย้ายตำแหน่งผ่าน setPosition ของแม่
         *
         * @param x ตำแหน่ง x ใหม่
         * @param y ตำแหน่ง y ใหม่
         */
        void moveTo(double x, double y) { setPosition(x, y); }

        /** นับจำนวนครั้งที่ถูกเรียก */
        @Override public void update(double dt) { updates++; }

        /** @return ชื่อภาพสมมติ */
        @Override public String getSpriteKey() { return "dot"; }
    }

    /** ตำแหน่งตอนสร้างต้องตรงกับที่ส่งเข้า constructor */
    @Test
    void gameObjectKeepsPosition() {
        Dot d = new Dot(30, 40);
        assertEquals(30, d.getX(), 0);
        assertEquals(40, d.getY(), 0);
    }

    /** ลูกเปลี่ยนตำแหน่งได้ผ่าน setPosition เท่านั้น (ฟิลด์ x, y เป็น private) */
    @Test
    void gameObjectPositionChangesOnlyThroughSetPosition() {
        Dot d = new Dot(0, 0);
        d.moveTo(5, 6);
        assertEquals(5, d.getX(), 0);
        assertEquals(6, d.getY(), 0);
    }

    /** ระยะห่างระหว่างสองวัตถุคิดแบบเส้นตรง (3-4-5) */
    @Test
    void distanceToIsEuclidean() {
        Dot a = new Dot(0, 0);
        Dot b = new Dot(3, 4);
        assertEquals(5.0, a.distanceTo(b), 1e-9);
        assertEquals(0.0, a.distanceTo(a), 0);
    }

    /** ป้อมและศัตรูเป็นทั้ง GameObject, Drawable และ Updatable ผ่านแม่ตัวเดียวกัน */
    @Test
    void towersAndEnemiesShareTheSameInterfaces() {
        Tower tower = new ArcherTower(10, 20);
        Enemy enemy = new BasicEnemy("e", "fire/fire_guardian", new EnemyStats(10, 1, 1, 1), TRACK);
        for (Object o : new Object[] {tower, enemy}) {
            assertTrue(o instanceof GameObject);
            assertTrue(o instanceof Drawable);
            assertTrue(o instanceof Updatable);
        }
        assertTrue(enemy instanceof Damageable);
    }

    /** Drawable: GUI อ่านตำแหน่งและชื่อภาพผ่าน interface ได้ ไม่ต้องรู้ชนิดจริง */
    @Test
    void drawableGivesPositionAndSpriteKey() {
        Drawable tower = new ArcherTower(10, 20);
        Drawable enemy = new BasicEnemy("e", "fire/fire_guardian", new EnemyStats(10, 1, 1, 1), TRACK);
        assertEquals(10, tower.getX(), 0);
        assertEquals("tower_archer", tower.getSpriteKey());
        assertEquals("enemy_fire/fire_guardian", enemy.getSpriteKey());
    }

    /** Updatable: game loop เรียก update(dt) ผ่าน interface ได้ */
    @Test
    void updatableIsCalledThroughInterface() {
        Dot d = new Dot(0, 0);
        Updatable u = d;
        u.update(0.016);
        u.update(0.016);
        assertEquals(2, d.updates);
    }

    /** Damageable: เมธอดสองพารามิเตอร์ (default) ต้องเท่ากับการโจมตีแบบ SINGLE */
    @Test
    void damageableDefaultOverloadIsSingleHit() {
        Enemy a = new BasicEnemy("a", "x", new EnemyStats(100, 0.0001, 1, 1), TRACK);
        Enemy b = new BasicEnemy("b", "x", new EnemyStats(100, 0.0001, 1, 1), TRACK);
        Damageable da = a;
        Damageable db = b;
        da.takeDamage(30, DamageType.FIRE);
        db.takeDamage(30, DamageType.FIRE, HitKind.SINGLE);
        assertEquals(b.getHp(), a.getHp(), 0);
        assertEquals(70, a.getHp(), 1e-9);
    }

    /** Damageable: isDead เป็นจริงเมื่อ HP หมด และดาเมจติดลบหรือศูนย์ไม่ทำอะไร */
    @Test
    void damageableDeathAndIgnoredDamage() {
        Enemy e = new BasicEnemy("a", "x", new EnemyStats(50, 0.0001, 1, 1), TRACK);
        Damageable d = e;
        d.takeDamage(-10, DamageType.PHYSICAL);
        d.takeDamage(0, DamageType.PHYSICAL);
        assertEquals(50, e.getHp(), 0);
        assertTrue(!d.isDead());
        d.takeDamage(500, DamageType.PHYSICAL);
        assertTrue(d.isDead());
        assertEquals(0, e.getHp(), 0);
    }

    /** ค่าคงที่ของเกม: ช่อง 64 พิกเซล ขายป้อมได้เงินคืน 60% */
    @Test
    void gameConstantsValues() {
        assertEquals(64, GameConstants.TILE);
        assertEquals(0.6, GameConstants.SELL_RATIO, 0);
    }

    /**
     * GameConstants เป็นคลาสเครื่องมือ: final และ constructor เป็น private (สร้าง object ไม่ได้)
     *
     * @throws Exception ถ้า reflection หา constructor ไม่เจอ
     */
    @Test
    void gameConstantsIsNotInstantiable() throws Exception {
        assertTrue(Modifier.isFinal(GameConstants.class.getModifiers()));
        Constructor<?> c = GameConstants.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(c.getModifiers()));
    }

    /** enum ชนิดดาเมจและชนิดการโจมตีมีครบตามที่เกมใช้ */
    @Test
    void damageTypeAndHitKindValues() {
        assertEquals(6, DamageType.values().length);
        assertSame(DamageType.FIRE, DamageType.valueOf("FIRE"));
        assertEquals(3, HitKind.values().length);
        assertSame(HitKind.DOT, HitKind.valueOf("DOT"));
        assertNotNull(HitKind.AREA);
    }

    /** GameEvent เป็น record: เก็บชนิด ต้นเหตุ ตำแหน่ง และเป้าหมายไว้ครบ และเทียบค่าเท่ากันได้ */
    @Test
    void gameEventRecordHoldsItsFields() {
        Object src = new Object();
        GameEvent ev = new GameEvent(GameEvent.Kind.BASE_HIT, src, 12.5, 34.5, null);
        assertEquals(GameEvent.Kind.BASE_HIT, ev.kind());
        assertSame(src, ev.source());
        assertEquals(12.5, ev.x(), 0);
        assertEquals(34.5, ev.y(), 0);
        assertEquals(null, ev.target());
        assertEquals(ev, new GameEvent(GameEvent.Kind.BASE_HIT, src, 12.5, 34.5, null));
    }

    /** GameEvent.Kind มีเหตุการณ์ที่ GUI ต้องใช้ครบ (ตัวอย่างที่สำคัญ) */
    @Test
    void gameEventKindContainsKeyEvents() {
        assertNotNull(GameEvent.Kind.valueOf("TOWER_PLACED"));
        assertNotNull(GameEvent.Kind.valueOf("ENEMY_DIED"));
        assertNotNull(GameEvent.Kind.valueOf("IFRIT_REVIVE"));
        assertNotNull(GameEvent.Kind.valueOf("SHIELD_BREAK"));
        assertNotNull(GameEvent.Kind.valueOf("ORC_ENRAGE"));
    }
}
