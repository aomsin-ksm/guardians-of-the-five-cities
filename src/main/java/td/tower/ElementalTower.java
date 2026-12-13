package td.tower;

import td.core.DamageType;
import td.core.HitKind;
import td.enemy.Enemy;

/** แม่ของป้อมธาตุเป้าเดี่ยว (ไฟ น้ำแข็ง พิษ มืด): ทำดาเมจ แล้วใส่สถานะตามธาตุ (ลูกกำหนดใน {@link #applyEffect}) */
public abstract class ElementalTower extends Tower {

    private final DamageType element;

    /**
     * สร้างป้อมธาตุ
     *
     * @param type ชนิดป้อม
     * @param element ธาตุของดาเมจที่ป้อมนี้ทำ
     * @param x ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param y ตำแหน่ง y กลางป้อม (พิกเซล)
     */
    protected ElementalTower(TowerType type, DamageType element, double x, double y) {
        super(type, x, y);
        this.element = element;
    }

    @Override
    protected final void attack(Enemy target) {
        target.takeDamage(getDamage(), element, HitKind.SINGLE);
        applyEffect(target);
    }

    /**
     * สถานะที่ป้อมธาตุนี้ใส่ให้ศัตรู
     *
     * @param target ศัตรูที่โดนยิง
     */
    protected abstract void applyEffect(Enemy target);
}
