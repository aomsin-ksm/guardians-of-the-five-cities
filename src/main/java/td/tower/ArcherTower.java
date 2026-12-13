package td.tower;

import td.core.DamageType;
import td.core.HitKind;
import td.enemy.Enemy;

/** ป้อมธนู (ป้อมพื้นฐาน): ยิงลูกธนูใส่เป้าเดียว */
public class ArcherTower extends Tower {

    /**
     * สร้างป้อมธนู
     *
     * @param x ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param y ตำแหน่ง y กลางป้อม (พิกเซล)
     */
    public ArcherTower(double x, double y) { super(TowerType.ARCHER, x, y); }

    @Override
    protected void attack(Enemy target) {
        target.takeDamage(getDamage(), DamageType.PHYSICAL, HitKind.SINGLE);
    }
}
