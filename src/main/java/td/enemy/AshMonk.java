package td.enemy;

import td.core.GameEvent;
import td.core.PathTrack;
import wave.EnemyStats;

/** Ash Monk (ด่านมืด): ทุก 4 วินาทีปล่อยคลื่น ล้างสถานะศัตรูในรัศมี 80 พิกเซล ฟื้นตัวเอง 10% ตัวอื่น 5% ของ HP สูงสุด */
public class AshMonk extends Enemy {

    /** เวลาระหว่างการปล่อยคลื่นแต่ละครั้ง (วินาที) */
    public static final double PULSE_INTERVAL = 4.0;
    /** รัศมีของคลื่น (พิกเซล) */
    public static final double PULSE_RADIUS = 80;

    private double timer = PULSE_INTERVAL;

    /**
     * สร้างศัตรู
     *
     * @param name ชื่อที่แสดงในเกม
     * @param assetId ชื่อไฟล์ภาพ เช่น {@code "fire/ifrit"}
     * @param stats ค่า HP ความเร็ว เหรียญ และชีวิตที่เสียเมื่อเข้าฐาน
     * @param track ทางเดินที่ศัตรูเดิน
     */
    public AshMonk(String name, String assetId, EnemyStats stats, PathTrack track) {
        super(name, assetId, stats, track);
    }

    @Override
    protected void onUpdate(double dt) {
        timer -= dt;
        if (timer > 0) return;
        timer += PULSE_INTERVAL;
        pulse();
    }

    private void pulse() {
        emit(GameEvent.Kind.MONK_PULSE);
        clearEffects();
        heal(getMaxHp() * 0.10);
        emit(GameEvent.Kind.HEAL);
        if (getWorld() == null) return;
        for (Enemy e : getWorld().enemiesInRange(getX(), getY(), PULSE_RADIUS)) {
            if (e == this) continue;
            e.clearEffects();
            e.heal(e.getMaxHp() * 0.05);
            getWorld().emit(new GameEvent(GameEvent.Kind.HEAL, e, e.getX(), e.getY(), null));
        }
    }
}
