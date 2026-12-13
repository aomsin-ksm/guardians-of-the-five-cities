package td.effect;

import td.core.DamageType;
import td.enemy.Enemy;

/** ติดไฟ: ดาเมจต่อเนื่องตลอดช่วงเวลา */
public class BurnEffect implements StatusEffect {

    /** ชื่อของสถานะติดไฟ */
    public static final String NAME = "burn";

    private final double damagePerSecond;
    private double remaining;

    /**
     * สร้างสถานะติดไฟ
     *
     * @param damagePerSecond ดาเมจต่อวินาที
     * @param duration ระยะเวลา (วินาที)
     */
    public BurnEffect(double damagePerSecond, double duration) {
        this.damagePerSecond = damagePerSecond;
        this.remaining = duration;
    }

    @Override public String getName() { return NAME; }

    @Override public void update(Enemy target, double dt) {
        remaining -= dt;
        target.takeDamage(damagePerSecond * dt, DamageType.FIRE, td.core.HitKind.DOT);
    }

    @Override public boolean isExpired() { return remaining <= 0; }

    @Override public void merge(StatusEffect incoming) {
        if (incoming instanceof BurnEffect other) {
            remaining = Math.max(remaining, other.remaining);
        }
    }
}
