package td.tower;

import td.core.DamageType;
import td.effect.*;
import td.enemy.Enemy;

/** ป้อมพิษ: ติดพิษทีละ 1 ชั้น (สูงสุด 5) ชั้นละ 2 ดาเมจ/วินาที */
public class PoisonTower extends ElementalTower {

    /**
     * สร้างป้อมพิษ
     *
     * @param x ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param y ตำแหน่ง y กลางป้อม (พิกเซล)
     */
    public PoisonTower(double x, double y) { super(TowerType.POISON, DamageType.POISON, x, y); }

    @Override
    protected void applyEffect(Enemy target) {
        target.addEffect(new PoisonEffect());
    }
}
