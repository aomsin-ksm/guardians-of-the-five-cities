package td.effect;

import td.core.DamageType;
import td.enemy.Enemy;

/** พิษ: ติดเพิ่มทีละ 1 ชั้น สูงสุด 5 ชั้น ชั้นละ 2 ดาเมจ/วินาที */
public class PoisonEffect implements StatusEffect {

    /** ชื่อของสถานะพิษ */
    public static final String NAME = "poison";
    /** จำนวนชั้นพิษสูงสุด */
    public static final int MAX_STACKS = 5;
    /** ดาเมจต่อวินาทีของพิษหนึ่งชั้น */
    public static final double DAMAGE_PER_STACK = 2.0;
    /** ระยะเวลาของพิษ (วินาที) ติดซ้ำจะนับใหม่ */
    public static final double DURATION = 4.0;

    /** สร้างพิษหนึ่งชั้น */
    public PoisonEffect() { }

    private int stacks = 1;
    private double remaining = DURATION;

    @Override public String getName() { return NAME; }

    @Override public void update(Enemy target, double dt) {
        remaining -= dt;
        target.takeDamage(stacks * DAMAGE_PER_STACK * dt, DamageType.POISON, td.core.HitKind.DOT);
    }

    @Override public boolean isExpired() { return remaining <= 0; }

    @Override public void merge(StatusEffect incoming) {
        if (incoming instanceof PoisonEffect other) {
            stacks = Math.min(MAX_STACKS, stacks + other.stacks);
            remaining = DURATION;
        }
    }

    /**
     * จำนวนชั้นพิษที่ติดอยู่
     *
     * @return จำนวนชั้น
     */
    public int getStacks() { return stacks; }
}
