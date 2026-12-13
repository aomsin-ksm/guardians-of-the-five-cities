package td.enemy;

import td.core.GameEvent;
import td.core.PathTrack;
import wave.EnemyStats;

/** Orc (ด่านพิษ): ไม่ติดสถานะชะลอ และเมื่อ HP ต่ำกว่า 50% จะเดือดวิ่งเร็วขึ้น 30% */
public class Orc extends Enemy {

    /** ตัวคูณความเร็วตอนเดือด (1.3 = เร็วขึ้น 30%) */
    public static final double ENRAGE_SPEED = 1.3;

    private boolean enraged;

    /**
     * สร้างศัตรู
     *
     * @param name ชื่อที่แสดงในเกม
     * @param assetId ชื่อไฟล์ภาพ เช่น {@code "fire/ifrit"}
     * @param stats ค่า HP ความเร็ว เหรียญ และชีวิตที่เสียเมื่อเข้าฐาน
     * @param track ทางเดินที่ศัตรูเดิน
     */
    public Orc(String name, String assetId, EnemyStats stats, PathTrack track) {
        super(name, assetId, stats, track);
    }

    @Override public boolean isImmuneTo(String effectName) { return "slow".equals(effectName); }

    @Override
    protected void onUpdate(double dt) {
        if (!enraged && getHp() < getMaxHp() * 0.5) {
            enraged = true;
            emit(GameEvent.Kind.ORC_ENRAGE);
        }
    }

    @Override protected double movementMultiplier() { return enraged ? ENRAGE_SPEED : 1.0; }

    /**
     * เดือดอยู่หรือไม่
     *
     * @return {@code true} ถ้า HP ต่ำกว่าครึ่งและเดือดแล้ว
     */
    public boolean isEnraged() { return enraged; }
}
