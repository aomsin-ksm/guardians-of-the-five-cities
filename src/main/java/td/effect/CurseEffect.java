package td.effect;

import td.enemy.Enemy;

/** สาป: รับดาเมจจากทุกป้อมเพิ่ม 25% และได้เงินเพิ่ม 50% เมื่อตาย */
public class CurseEffect implements StatusEffect {

    /** ชื่อของสถานะสาป */
    public static final String NAME = "curse";

    private final double duration;
    private double remaining;

    /**
     * สร้างสถานะสาป
     *
     * @param duration ระยะเวลา (วินาที)
     */
    public CurseEffect(double duration) {
        this.duration = duration;
        this.remaining = duration;
    }

    @Override public String getName() { return NAME; }
    @Override public void update(Enemy target, double dt) { remaining -= dt; }
    @Override public boolean isExpired() { return remaining <= 0; }

    @Override public void merge(StatusEffect incoming) {
        if (incoming instanceof CurseEffect) remaining = duration;   // รีเซ็ตเวลา
    }

    @Override public double damageTakenMultiplier() { return 1.25; }
    @Override public double rewardMultiplier() { return 1.5; }
}
