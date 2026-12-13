package td;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import td.core.PathTrack;
import td.effect.BurnEffect;
import td.effect.CurseEffect;
import td.effect.PoisonEffect;
import td.effect.SlowEffect;
import td.effect.StatusEffect;
import td.enemy.BasicEnemy;
import td.enemy.Enemy;
import wave.EnemyStats;

/**
 * ทดสอบคลาสสถานะ (StatusEffect) ทั้ง 4 ชนิด: BurnEffect, SlowEffect, PoisonEffect, CurseEffect
 *
 * <p>จุดที่ทดสอบ:
 * <ul>
 *   <li>การ implement interface {@link StatusEffect}: ชื่อ, การหมดเวลา, การ merge เมื่อถูกติดซ้ำ</li>
 *   <li>Polymorphism: {@code Enemy} เรียกเมธอดผ่าน interface เดียวกัน แต่สถานะแต่ละชนิดให้ผลต่างกัน
 *       (ดาเมจต่อเนื่อง, ลดความเร็ว, คูณดาเมจที่รับ, คูณเงินรางวัล)</li>
 *   <li>ค่าเริ่มต้นของตัวคูณใน interface (default method) ต้องเป็น 1 สำหรับสถานะที่ไม่เกี่ยวข้อง</li>
 * </ul>
 * ศัตรูที่ใช้ทดสอบเดินช้ามาก (speed 0.0001) เพื่อให้ไม่เดินออกนอกทางระหว่างทดสอบ
 */
class EffectTest {

    private static final PathTrack TRACK = new PathTrack(new double[][] {{0, 100}, {2000, 100}});

    /**
     * สร้างศัตรูพื้นฐาน HP 1000 รางวัล 100 เหรียญ ที่แทบไม่เดิน
     *
     * @return ศัตรูสำหรับใช้ทดสอบ
     */
    private static Enemy dummy() {
        return new BasicEnemy("dummy", "fire/fire_guardian", new EnemyStats(1000, 0.0001, 100, 1), TRACK);
    }

    /** สถานะที่ไม่ override ตัวคูณใดเลย ใช้ตรวจ default method ของ interface */
    private static class PlainEffect implements StatusEffect {
        /** @return ชื่อสมมติของสถานะทดสอบ */
        @Override public String getName() { return "plain"; }
        /** ไม่ทำอะไร */
        @Override public void update(Enemy target, double dt) { }
        /** @return false เสมอ (ไม่หมดเวลา) */
        @Override public boolean isExpired() { return false; }
        /** ไม่ทำอะไร */
        @Override public void merge(StatusEffect incoming) { }
    }

    /** ตัวคูณทั้งสามของ interface ต้องมีค่าเริ่มต้นเป็น 1 (ไม่เปลี่ยนอะไร) */
    @Test
    void interfaceDefaultMultipliersAreOne() {
        StatusEffect fx = new PlainEffect();
        assertEquals(1.0, fx.speedMultiplier(), 0);
        assertEquals(1.0, fx.damageTakenMultiplier(), 0);
        assertEquals(1.0, fx.rewardMultiplier(), 0);
    }

    /** ติดไฟ: หัก HP ตามเวลา (4 ดาเมจ/วินาที x 1 วินาที) และหมดเวลาเมื่อครบกำหนด */
    @Test
    void burnDealsDamageOverTimeAndExpires() {
        Enemy e = dummy();
        BurnEffect burn = new BurnEffect(4.0, 3.0);
        assertEquals("burn", burn.getName());
        assertFalse(burn.isExpired());
        e.addEffect(burn);
        e.update(1.0);
        assertEquals(996.0, e.getHp(), 1e-6);
        e.update(2.0);
        assertEquals(988.0, e.getHp(), 1e-6);
        assertFalse(e.hasEffect("burn"));
        assertTrue(burn.isExpired());
    }

    /** ติดไฟซ้ำ: ไม่ซ้อนดาเมจ แต่ต่อเวลาให้เป็นค่าที่นานกว่า */
    @Test
    void burnMergeKeepsLongerDuration() {
        Enemy e = dummy();
        e.addEffect(new BurnEffect(4.0, 1.0));
        e.addEffect(new BurnEffect(4.0, 5.0));
        e.update(2.0);
        assertTrue(e.hasEffect("burn"));
        e.update(4.0);
        assertFalse(e.hasEffect("burn"));
    }

    /** ชะลอ 40%: ตัวคูณความเร็วเป็น 0.6 และความเร็วจริงของศัตรูลดลงตาม */
    @Test
    void slowReducesSpeedAndExpires() {
        Enemy e = dummy();
        double base = e.currentSpeed();
        SlowEffect slow = new SlowEffect(0.40, 2.0);
        assertEquals("slow", slow.getName());
        assertEquals(0.6, slow.speedMultiplier(), 1e-9);
        assertEquals(1.0, slow.damageTakenMultiplier(), 0);
        e.addEffect(slow);
        assertEquals(base * 0.6, e.currentSpeed(), 1e-9);
        e.update(2.5);
        assertEquals(base, e.currentSpeed(), 1e-9);
        assertTrue(slow.isExpired());
    }

    /** ชะลอซ้ำไม่ซ้อนกัน (ความเร็วยังเป็น 0.6 เท่า) แค่ต่อเวลา */
    @Test
    void slowDoesNotStack() {
        Enemy e = dummy();
        double base = e.currentSpeed();
        e.addEffect(new SlowEffect(0.40, 2.0));
        e.addEffect(new SlowEffect(0.40, 2.0));
        assertEquals(base * 0.6, e.currentSpeed(), 1e-9);
    }

    /** พิษ: ชั้นละ 2 ดาเมจ/วินาที ติดซ้ำเพิ่มทีละชั้น */
    @Test
    void poisonDamageScalesWithStacks() {
        Enemy e = dummy();
        PoisonEffect first = new PoisonEffect();
        assertEquals("poison", first.getName());
        assertEquals(1, first.getStacks());
        e.addEffect(first);
        e.addEffect(new PoisonEffect());
        e.addEffect(new PoisonEffect());
        assertEquals(3, ((PoisonEffect) e.getEffect("poison")).getStacks());
        e.update(1.0);
        assertEquals(1000 - 3 * PoisonEffect.DAMAGE_PER_STACK, e.getHp(), 1e-6);
    }

    /** พิษสะสมได้สูงสุด 5 ชั้น ติดเพิ่มอีกก็ไม่เกิน */
    @Test
    void poisonStacksCapAtFive() {
        Enemy e = dummy();
        for (int i = 0; i < 9; i++) e.addEffect(new PoisonEffect());
        assertEquals(PoisonEffect.MAX_STACKS, ((PoisonEffect) e.getEffect("poison")).getStacks());
    }

    /** พิษหมดเวลาหลัง 4 วินาที และการติดซ้ำจะรีเซ็ตเวลากลับเป็น 4 วินาที */
    @Test
    void poisonExpiresAndMergeResetsTimer() {
        Enemy e = dummy();
        e.addEffect(new PoisonEffect());
        e.update(3.0);
        assertTrue(e.hasEffect("poison"));
        e.addEffect(new PoisonEffect());
        e.update(3.0);
        assertTrue(e.hasEffect("poison"));
        e.update(1.5);
        assertFalse(e.hasEffect("poison"));
    }

    /** สาป: รับดาเมจจากแหล่งอื่นเพิ่ม 25% */
    @Test
    void curseIncreasesDamageTaken() {
        Enemy e = dummy();
        CurseEffect curse = new CurseEffect(4.0);
        assertEquals("curse", curse.getName());
        assertEquals(1.25, curse.damageTakenMultiplier(), 0);
        assertEquals(1.0, curse.speedMultiplier(), 0);
        e.addEffect(curse);
        e.takeDamage(100, td.core.DamageType.PHYSICAL);
        assertEquals(875.0, e.getHp(), 1e-6);
    }

    /** สาป: เงินรางวัลตอนตายเพิ่ม 50% (100 → 150) และกลับเป็นปกติเมื่อหมดเวลา */
    @Test
    void curseIncreasesRewardUntilExpired() {
        Enemy e = dummy();
        assertEquals(100, e.getReward());
        e.addEffect(new CurseEffect(1.0));
        assertEquals(150, e.getReward());
        e.update(1.5);
        assertEquals(100, e.getReward());
    }

    /** สาปซ้ำ: รีเซ็ตเวลาใหม่ ไม่ซ้อนผล (ดาเมจยังเป็น 1.25 เท่า ไม่ใช่ 1.5625 เท่า) */
    @Test
    void curseMergeResetsTimerWithoutStacking() {
        Enemy e = dummy();
        e.addEffect(new CurseEffect(2.0));
        e.update(1.5);
        e.addEffect(new CurseEffect(2.0));
        e.update(1.5);
        assertTrue(e.hasEffect("curse"));
        e.takeDamage(100, td.core.DamageType.PHYSICAL);
        assertEquals(875.0, e.getHp(), 1e-6);
    }

    /** merge ด้วยสถานะคนละชนิดต้องไม่ทำอะไร (ไม่ error และไม่เปลี่ยนค่า) */
    @Test
    void mergeWithDifferentTypeIsIgnored() {
        PoisonEffect poison = new PoisonEffect();
        poison.merge(new CurseEffect(1.0));
        assertEquals(1, poison.getStacks());
        CurseEffect curse = new CurseEffect(1.0);
        curse.merge(new SlowEffect(0.4, 1.0));
        assertEquals(1.25, curse.damageTakenMultiplier(), 0);
    }

    /** สถานะหลายชนิดอยู่รวมกันได้ และตัวคูณคูณกัน (ชะลอ + สาป) */
    @Test
    void differentEffectsCombine() {
        Enemy e = dummy();
        double base = e.currentSpeed();
        e.addEffect(new SlowEffect(0.5, 5.0));
        e.addEffect(new CurseEffect(5.0));
        assertEquals(base * 0.5, e.currentSpeed(), 1e-9);
        assertEquals(150, e.getReward());
        assertNotNull(e.getEffect("slow"));
        assertNull(e.getEffect("burn"));
    }
}
