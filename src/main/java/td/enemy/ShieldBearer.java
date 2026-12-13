package td.enemy;

import td.core.DamageType;
import td.core.GameEvent;
import td.core.HitKind;
import td.core.PathTrack;
import wave.EnemyStats;

/**
 * Skeleton Shieldbearer (ด่านลม): มีโล่ กระสุนเป้าเดี่ยวทำดาเมจแค่ครึ่งหนึ่งจนกว่าจะโดน 6 ครั้งโล่จึงแตก
 * ระเบิดเป็นพื้นที่ทำดาเมจเต็ม ดาเมจต่อเนื่อง (ไฟลุก พิษ) ไม่ถูกลดและไม่นับเป็นการโดนโล่
 */
public class ShieldBearer extends Enemy {

    /** จำนวนการโจมตีเป้าเดี่ยวที่โล่รับได้ก่อนแตก */
    public static final int SHIELD_HITS = 6;

    private int shieldLeft = SHIELD_HITS;

    /**
     * สร้างศัตรู
     *
     * @param name ชื่อที่แสดงในเกม
     * @param assetId ชื่อไฟล์ภาพ เช่น {@code "fire/ifrit"}
     * @param stats ค่า HP ความเร็ว เหรียญ และชีวิตที่เสียเมื่อเข้าฐาน
     * @param track ทางเดินที่ศัตรูเดิน
     */
    public ShieldBearer(String name, String assetId, EnemyStats stats, PathTrack track) {
        super(name, assetId, stats, track);
    }

    @Override
    protected double modifyDamage(double amount, DamageType type, HitKind kind) {
        if (kind != HitKind.SINGLE || shieldLeft <= 0) return amount;
        shieldLeft--;
        emit(shieldLeft == 0 ? GameEvent.Kind.SHIELD_BREAK : GameEvent.Kind.SHIELD_HIT);
        return amount * 0.5;
    }

    /**
     * ยังมีโล่อยู่หรือไม่
     *
     * @return {@code true} ถ้าโล่ยังไม่แตก
     */
    public boolean hasShield() { return shieldLeft > 0; }
    /**
     * จำนวนครั้งที่โล่ยังรับได้
     *
     * @return จำนวนครั้งที่เหลือ
     */
    public int getShieldHitsLeft() { return shieldLeft; }
}
