package td.tower;

/** สร้างป้อมจากชนิด จุดเดียวที่รู้ว่าชนิดไหนใช้คลาสอะไร */
public final class TowerFactory {

    private TowerFactory() {}

    /**
     * สร้างป้อมตามชนิด
     *
     * @param type ชนิดป้อมที่ต้องการ
     * @param x ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param y ตำแหน่ง y กลางป้อม (พิกเซล)
     * @return ป้อมที่สร้างแล้ว
     */
    public static Tower create(TowerType type, double x, double y) {
        return switch (type) {
            case ARCHER -> new ArcherTower(x, y);
            case CANNON -> new CannonTower(x, y);
            case FIRE   -> new FireTower(x, y);
            case WIND   -> new WindTower(x, y);
            case ICE    -> new IceTower(x, y);
            case POISON -> new PoisonTower(x, y);
            case DARK   -> new DarkTower(x, y);
        };
    }
}
