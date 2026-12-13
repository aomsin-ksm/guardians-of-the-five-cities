package td.tower;

import td.core.DamageType;
import td.core.GameConstants;
import td.core.HitKind;
import td.enemy.Enemy;

/** ป้อมปืนใหญ่: ลูกระเบิดตกที่เป้าหมายแรก ทำดาเมจทุกตัวในพื้นที่ 3x3 ช่องรอบจุดตก */
public class CannonTower extends Tower {

    /** ครึ่งความกว้างของพื้นที่ระเบิด (พิกเซล) = 1.5 ช่อง */
    public static final double BLAST_HALF_SIZE = 1.5 * GameConstants.TILE;

    /**
     * สร้างป้อมปืนใหญ่
     *
     * @param x ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param y ตำแหน่ง y กลางป้อม (พิกเซล)
     */
    public CannonTower(double x, double y) { super(TowerType.CANNON, x, y); }

    @Override
    protected void attack(Enemy target) {
        double cx = target.getX();
        double cy = target.getY();
        for (Enemy e : getWorld().getEnemies()) {
            if (!e.isDead() && Math.abs(e.getX() - cx) <= BLAST_HALF_SIZE
                    && Math.abs(e.getY() - cy) <= BLAST_HALF_SIZE) {
                e.takeDamage(getDamage(), DamageType.PHYSICAL, HitKind.AREA);
            }
        }
    }
}
