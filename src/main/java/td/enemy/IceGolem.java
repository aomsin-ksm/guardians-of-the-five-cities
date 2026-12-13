package td.enemy;

import td.core.DamageType;
import td.core.GameEvent;
import td.core.HitKind;
import td.core.PathTrack;
import wave.EnemyStats;

/**
 * Ice Golem (ด่านน้ำแข็ง): เกราะหักดาเมจ 4 ต่อการโจมตีตรงหนึ่งครั้ง (ขั้นต่ำ 1)
 * โดนไฟตรง ๆ เกราะแตก 3 วินาที (รับดาเมจเต็ม) แล้วเกราะงอกกลับ ดาเมจต่อเนื่องไม่ถูกเกราะลด
 */
public class IceGolem extends Enemy {

    /** ดาเมจที่เกราะหักออกต่อการโจมตีตรงหนึ่งครั้ง */
    public static final double ARMOR = 4;
    /** เวลาที่เกราะแตกหลังโดนไฟ (วินาที) */
    public static final double BREAK_SECONDS = 3.0;

    private double brokenLeft;

    /**
     * สร้างศัตรู
     *
     * @param name ชื่อที่แสดงในเกม
     * @param assetId ชื่อไฟล์ภาพ เช่น {@code "fire/ifrit"}
     * @param stats ค่า HP ความเร็ว เหรียญ และชีวิตที่เสียเมื่อเข้าฐาน
     * @param track ทางเดินที่ศัตรูเดิน
     */
    public IceGolem(String name, String assetId, EnemyStats stats, PathTrack track) {
        super(name, assetId, stats, track);
    }

    @Override
    protected double modifyDamage(double amount, DamageType type, HitKind kind) {
        if (kind == HitKind.DOT) return amount;
        if (type == DamageType.FIRE) {
            if (brokenLeft <= 0) emit(GameEvent.Kind.ARMOR_BREAK);
            brokenLeft = BREAK_SECONDS;
            return amount;
        }
        return brokenLeft > 0 ? amount : Math.max(1, amount - ARMOR);
    }

    @Override
    protected void onUpdate(double dt) {
        if (brokenLeft > 0) {
            brokenLeft -= dt;
            if (brokenLeft <= 0) emit(GameEvent.Kind.ARMOR_REGROW);
        }
    }

    /**
     * เกราะแตกอยู่หรือไม่
     *
     * @return {@code true} ถ้าตอนนี้เกราะแตก
     */
    public boolean isArmorBroken() { return brokenLeft > 0; }
}
