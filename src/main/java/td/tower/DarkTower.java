package td.tower;

import td.core.DamageType;
import td.effect.*;
import td.enemy.Enemy;

/** ป้อมมืด: สาป +25% ดาเมจที่รับ และ +50% เงินเมื่อตาย นาน 4 วินาที */
public class DarkTower extends ElementalTower {

    /**
     * สร้างป้อมมืด
     *
     * @param x ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param y ตำแหน่ง y กลางป้อม (พิกเซล)
     */
    public DarkTower(double x, double y) { super(TowerType.DARK, DamageType.DARK, x, y); }

    @Override
    protected void applyEffect(Enemy target) {
        target.addEffect(new CurseEffect(4.0));
    }
}
