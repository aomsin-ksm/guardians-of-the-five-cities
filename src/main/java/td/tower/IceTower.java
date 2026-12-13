package td.tower;

import td.core.DamageType;
import td.effect.*;
import td.enemy.Enemy;

/** ป้อมน้ำแข็ง: ชะลอความเร็ว 40% นาน 2 วินาที */
public class IceTower extends ElementalTower {

    /**
     * สร้างป้อมน้ำแข็ง
     *
     * @param x ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param y ตำแหน่ง y กลางป้อม (พิกเซล)
     */
    public IceTower(double x, double y) { super(TowerType.ICE, DamageType.ICE, x, y); }

    @Override
    protected void applyEffect(Enemy target) {
        target.addEffect(new SlowEffect(0.40, 2.0));
    }
}
