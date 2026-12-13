package td.tower;

import td.core.DamageType;
import td.effect.*;
import td.enemy.Enemy;

/** ป้อมไฟ: ดาเมจ + ติดไฟ 4 ดาเมจ/วินาที นาน 3 วินาที */
public class FireTower extends ElementalTower {

    /**
     * สร้างป้อมไฟ
     *
     * @param x ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param y ตำแหน่ง y กลางป้อม (พิกเซล)
     */
    public FireTower(double x, double y) { super(TowerType.FIRE, DamageType.FIRE, x, y); }

    @Override
    protected void applyEffect(Enemy target) {
        target.addEffect(new BurnEffect(4.0, 3.0));
    }
}
