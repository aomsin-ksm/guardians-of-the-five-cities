package td.tower;

import td.core.DamageType;
import td.core.HitKind;
import td.core.TileRange;
import td.enemy.Enemy;

/**
 * ป้อมลม: ปล่อยคลื่นลมทะลุทะลวงไปทางเป้าหมาย ศัตรูทุกตัวที่อยู่บนเส้นทางคลื่นโดนครั้งเดียว
 * (คำนวณเป็นเส้นตรงจากป้อมยาวเท่าระยะ กว้างครึ่งละ 30 พิกเซล)
 */
public class WindTower extends Tower {

    /** ครึ่งหนึ่งของความกว้างแนวคลื่นลม (พิกเซล) ศัตรูที่อยู่ในแถบนี้จะโดนคลื่น */
    public static final double HIT_HALF_WIDTH = 30;

    /**
     * สร้างป้อมลม
     *
     * @param x ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param y ตำแหน่ง y กลางป้อม (พิกเซล)
     */
    public WindTower(double x, double y) { super(TowerType.WIND, x, y); }

    @Override
    protected void attack(Enemy target) {
        double dx = target.getX() - getX();
        double dy = target.getY() - getY();
        double len = Math.hypot(dx, dy);
        if (len == 0) { dx = 1; dy = 0; len = 1; }
        dx /= len;
        dy /= len;
        double reach = getRangePixels();
        for (Enemy e : getWorld().getEnemies()) {
            if (e.isDead() || !TileRange.contains(getX(), getY(), reach, e.getX(), e.getY())) continue;
            double px = e.getX() - getX();
            double py = e.getY() - getY();
            double along = px * dx + py * dy;               // ระยะตามทิศคลื่น
            double across = Math.abs(-px * dy + py * dx);   // ระยะห่างจากเส้นคลื่น
            if (along >= 0 && along <= reach && across <= HIT_HALF_WIDTH) {
                e.takeDamage(getDamage(), DamageType.WIND, HitKind.SINGLE);
            }
        }
    }
}
