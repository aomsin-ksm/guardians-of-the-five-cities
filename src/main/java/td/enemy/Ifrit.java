package td.enemy;

import td.core.GameEvent;
import td.core.PathTrack;
import wave.EnemyStats;

/** Ifrit (ด่านไฟ): ตายครั้งแรกแล้วฟื้นคืนชีพด้วย HP 30% (หยุดนิ่งและไม่รับดาเมจประมาณ 1 วินาทีระหว่างแอนิเมชัน) */
public class Ifrit extends Enemy {

    /** สัดส่วน HP ที่ได้ตอนฟื้นคืนชีพ (0.30 = 30% ของ HP สูงสุด) */
    public static final double REVIVE_HP_FRACTION = 0.30;
    /** เวลาที่นิ่งและไม่รับดาเมจตอนฟื้นคืนชีพ (วินาที) */
    public static final double REVIVE_SECONDS = 1.0;

    private boolean revived;
    private double reviveTimer;

    /**
     * สร้างศัตรู
     *
     * @param name ชื่อที่แสดงในเกม
     * @param assetId ชื่อไฟล์ภาพ เช่น {@code "fire/ifrit"}
     * @param stats ค่า HP ความเร็ว เหรียญ และชีวิตที่เสียเมื่อเข้าฐาน
     * @param track ทางเดินที่ศัตรูเดิน
     */
    public Ifrit(String name, String assetId, EnemyStats stats, PathTrack track) {
        super(name, assetId, stats, track);
    }

    @Override
    protected boolean preventDeath() {
        if (revived) return false;
        revived = true;
        reviveTimer = REVIVE_SECONDS;
        setHp(getMaxHp() * REVIVE_HP_FRACTION);
        emit(GameEvent.Kind.IFRIT_REVIVE);
        return true;
    }

    @Override protected void onUpdate(double dt) { if (reviveTimer > 0) reviveTimer -= dt; }
    @Override protected double movementMultiplier() { return reviveTimer > 0 ? 0 : 1; }
    @Override protected boolean isInvulnerable() { return reviveTimer > 0; }

    /**
     * ฟื้นคืนชีพไปแล้วหรือยัง
     *
     * @return {@code true} ถ้าใช้สิทธิ์ฟื้นไปแล้ว
     */
    public boolean hasRevived() { return revived; }
    /**
     * กำลังอยู่ในช่วงฟื้นคืนชีพหรือไม่
     *
     * @return {@code true} ถ้ากำลังฟื้น
     */
    public boolean isReviving() { return reviveTimer > 0; }
}
