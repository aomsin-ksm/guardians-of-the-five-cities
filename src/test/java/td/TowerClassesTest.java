package td;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import td.core.GameWorld;
import td.core.PathTrack;
import td.core.Player;
import td.effect.BurnEffect;
import td.effect.CurseEffect;
import td.effect.PoisonEffect;
import td.effect.SlowEffect;
import td.enemy.BasicEnemy;
import td.enemy.Enemy;
import td.tower.ArcherTower;
import td.tower.CannonTower;
import td.tower.DarkTower;
import td.tower.ElementalTower;
import td.tower.FireTower;
import td.tower.IceTower;
import td.tower.PoisonTower;
import td.tower.Tower;
import td.tower.TowerCatalog;
import td.tower.TowerFactory;
import td.tower.TowerStats;
import td.tower.TowerType;
import td.tower.WindTower;
import wave.EnemyStats;

/**
 * ทดสอบสายป้อม: {@link Tower} (abstract) → {@link ElementalTower} (abstract) -> ป้อมธาตุ 4 ชนิด,
 * ป้อมอีก 3 ชนิดสืบจาก Tower โดยตรง, {@link TowerFactory}, {@link TowerStats} และ {@link TowerType}
 *
 * <p>เน้น Inheritance 3 ชั้น และ Polymorphism: เรียก {@code update} ผ่านชนิด Tower เหมือนกัน
 * แต่ป้อมแต่ละแบบ {@code attack} ต่างกัน (ใส่ไฟ ชะลอ พิษ สาป)
 */
class TowerClassesTest {

    private static final PathTrack TRACK = new PathTrack(new double[][] {{0, 100}, {2000, 100}});

    /**
     * สร้างโลกเกมสำหรับทดสอบ (เงิน 10000 เหรียญ ชีวิต 20)
     *
     * @return โลกเกมใหม่
     */
    private static GameWorld world() { return new GameWorld(TRACK, new Player(10000, 20), new Random(1)); }

    /**
     * วางศัตรูนิ่ง ๆ ไว้ที่ระยะ x บนทาง (ตั้ง progress ผ่าน reflection เพราะ setProgress เป็น protected)
     *
     * @param w  โลกเกมที่จะวางศัตรู
     * @param x  ระยะที่เดินไปแล้วบนทาง (พิกเซล)
     * @param hp HP ของศัตรู
     * @return ศัตรูที่วางแล้ว
     */
    private static Enemy enemyAt(GameWorld w, double x, double hp) {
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

    /**
     * ให้ป้อมชนิดที่ระบุยิงศัตรูหนึ่งตัวหนึ่งนัด แล้วคืนศัตรูตัวนั้นเพื่อตรวจผล
     *
     * @param type ชนิดป้อมที่จะวาง
     * @return ศัตรูเป้าหมายหลังถูกยิง
     */
    private static Enemy shootOnce(TowerType type) {
        GameWorld w = world();
        Enemy e = enemyAt(w, 300, 1000);
        w.placeTower(TowerFactory.create(type, 300, 164));
        w.update(0.01);
        return e;
    }

    /** โครงสร้าง inheritance: ป้อมธาตุ 4 ชนิดอยู่ใต้ ElementalTower ส่วนที่เหลืออยู่ใต้ Tower โดยตรง */
    @Test
    void inheritanceHierarchy() {
        assertTrue(Tower.class.isAssignableFrom(ElementalTower.class));
        for (Class<?> c : new Class<?>[] {FireTower.class, IceTower.class, PoisonTower.class, DarkTower.class}) {
            assertEquals(ElementalTower.class, c.getSuperclass());
        }
        for (Class<?> c : new Class<?>[] {ArcherTower.class, CannonTower.class, WindTower.class}) {
            assertEquals(Tower.class, c.getSuperclass());
        }
        assertTrue(java.lang.reflect.Modifier.isAbstract(Tower.class.getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isAbstract(ElementalTower.class.getModifiers()));
    }

    /** TowerFactory ต้องสร้างคลาสที่ถูกต้องให้ครบทุกชนิด */
    @Test
    void factoryReturnsCorrectClassForEachType() {
        assertInstanceOf(ArcherTower.class, TowerFactory.create(TowerType.ARCHER, 0, 0));
        assertInstanceOf(CannonTower.class, TowerFactory.create(TowerType.CANNON, 0, 0));
        assertInstanceOf(FireTower.class, TowerFactory.create(TowerType.FIRE, 0, 0));
        assertInstanceOf(WindTower.class, TowerFactory.create(TowerType.WIND, 0, 0));
        assertInstanceOf(IceTower.class, TowerFactory.create(TowerType.ICE, 0, 0));
        assertInstanceOf(PoisonTower.class, TowerFactory.create(TowerType.POISON, 0, 0));
        assertInstanceOf(DarkTower.class, TowerFactory.create(TowerType.DARK, 0, 0));
    }

    /** ป้อมทุกชนิดอ่านค่าจาก TowerCatalog: ชื่อ ราคา ดาเมจ cooldown ระยะ ต้องตรงกัน */
    @Test
    void everyTowerReadsItsStatsFromCatalog() {
        for (TowerType t : TowerType.values()) {
            Tower tw = TowerFactory.create(t, 10, 20);
            TowerStats s = TowerCatalog.of(t);
            assertEquals(s.name(), tw.getName());
            assertEquals(s.price(), tw.getPrice());
            assertEquals(s.damage(), tw.getDamage(), 0);
            assertEquals(s.cooldown(), tw.getCooldown(), 0);
            assertEquals(s.range(), tw.getRange(), 0);
            assertEquals(s.description(), tw.getDescription());
            assertEquals(s.range() * 64, tw.getRangePixels(), 1e-9);
            assertEquals("tower_" + t.key(), tw.getSpriteKey());
            assertEquals(10, tw.getX(), 0);
            assertEquals(20, tw.getY(), 0);
        }
    }

    /** TowerStats เป็น record: เทียบค่าเท่ากันและเข้าถึงฟิลด์ได้ */
    @Test
    void towerStatsRecord() {
        TowerStats a = new TowerStats("X", 10, 2.5, 1.5, 3.0, "d");
        assertEquals("X", a.name());
        assertEquals(10, a.price());
        assertEquals(2.5, a.damage(), 0);
        assertEquals(1.5, a.cooldown(), 0);
        assertEquals(3.0, a.range(), 0);
        assertEquals("d", a.description());
        assertEquals(a, new TowerStats("X", 10, 2.5, 1.5, 3.0, "d"));
    }

    /** TowerType: มี 7 ชนิด ชื่อไฟล์ภาพ (key) เป็นตัวพิมพ์เล็ก และชื่อที่แสดงตรงกับ catalog */
    @Test
    void towerTypeKeysAndNames() {
        assertEquals(7, TowerType.values().length);
        assertEquals("archer", TowerType.ARCHER.key());
        for (TowerType t : TowerType.values()) {
            assertEquals(TowerCatalog.of(t).name(), t.getDisplayName());
        }
    }

    /** ราคาขายคือ 60% ของราคาซื้อ ปัดเป็นจำนวนเต็ม */
    @Test
    void sellValueIsSixtyPercent() {
        assertEquals(30, new ArcherTower(0, 0).getSellValue());
        assertEquals(54, new CannonTower(0, 0).getSellValue());
        assertEquals(42, new FireTower(0, 0).getSellValue());
    }

    /** ป้อมที่ยังไม่ถูกวางในโลกจะไม่ยิง (ไม่ error) */
    @Test
    void towerWithoutWorldDoesNothing() {
        Tower t = new ArcherTower(0, 0);
        t.update(1.0);
        assertTrue(t.getSecondsSinceShot() >= 1.0);
    }

    /** ป้อมไฟ: ทำดาเมจ 12 แล้วใส่สถานะติดไฟ (ยอมให้คลาดเล็กน้อยเพราะไฟเริ่มลวกในเฟรมเดียวกัน) */
    @Test
    void fireTowerAppliesBurn() {
        Enemy e = shootOnce(TowerType.FIRE);
        assertEquals(1000 - 12, e.getHp(), 0.1);
        assertTrue(e.hasEffect(BurnEffect.NAME));
    }

    /** ป้อมน้ำแข็ง: ทำดาเมจ 5 แล้วใส่สถานะชะลอ ศัตรูเดินช้าลง 40% */
    @Test
    void iceTowerAppliesSlow() {
        GameWorld w = world();
        Enemy e = enemyAt(w, 300, 1000);
        double before = e.currentSpeed();
        w.placeTower(new IceTower(300, 164));
        w.update(0.01);
        assertEquals(1000 - 5, e.getHp(), 1e-6);
        assertTrue(e.hasEffect(SlowEffect.NAME));
        assertEquals(before * 0.6, e.currentSpeed(), 1e-9);
    }

    /** ป้อมพิษ: ยิงหลายครั้งพิษสะสมเป็นหลายชั้น */
    @Test
    void poisonTowerStacksPoison() {
        GameWorld w = world();
        Enemy e = enemyAt(w, 300, 1000);
        w.placeTower(new PoisonTower(300, 164));
        for (int i = 0; i < 3; i++) w.update(1.3);
        assertTrue(e.hasEffect(PoisonEffect.NAME));
        assertTrue(((PoisonEffect) e.getEffect(PoisonEffect.NAME)).getStacks() >= 3);
    }

    /** ป้อมมืด: ใส่สถานะสาป ทำให้เงินรางวัลของศัตรูเพิ่มจาก 5 เป็น 8 (5 x 1.5 ปัดเป็น 8) */
    @Test
    void darkTowerAppliesCurse() {
        Enemy e = shootOnce(TowerType.DARK);
        assertTrue(e.hasEffect(CurseEffect.NAME));
        assertEquals(8, e.getReward());
    }

    /** ป้อมธาตุเป็นเป้าเดี่ยว: ยิงแค่ศัตรูตัวหน้าสุด ตัวหลังไม่โดน */
    @Test
    void elementalTowerHitsOnlyTheFrontEnemy() {
        GameWorld w = world();
        Enemy front = enemyAt(w, 320, 1000);
        Enemy back = enemyAt(w, 280, 1000);
        w.placeTower(new FireTower(300, 164));
        w.update(0.01);
        assertTrue(front.hasEffect(BurnEffect.NAME));
        assertFalse(back.hasEffect(BurnEffect.NAME));
        assertEquals(1000, back.getHp(), 0);
    }

    /** cooldown: ยิงแล้วต้องรอครบเวลาก่อนจึงยิงอีก (ป้อมธนู 1 วินาที) */
    @Test
    void towerWaitsForCooldown() {
        GameWorld w = world();
        Enemy e = enemyAt(w, 300, 1000);
        w.placeTower(new ArcherTower(300, 164));
        w.update(0.01);
        assertEquals(990, e.getHp(), 1e-6);
        w.update(0.5);
        assertEquals(990, e.getHp(), 1e-6);
        w.update(0.6);
        assertEquals(980, e.getHp(), 1e-6);
    }
}
