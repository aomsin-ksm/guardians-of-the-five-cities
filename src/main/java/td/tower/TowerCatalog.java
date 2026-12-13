package td.tower;

/** ค่าของป้อมทุกชนิด (ราคา ดาเมจ ความถี่การยิง ระยะ และคำอธิบาย) รวมไว้ที่เดียว แก้สมดุลของเกมที่นี่ได้เลย */
public final class TowerCatalog {

    /** ค่าของป้อมธนู */
    public static final TowerStats ARCHER  = new TowerStats("Archer Tower", 50, 10, 1.0, 2.0, "Fires arrows at one enemy");
    /** ค่าของป้อมปืนใหญ่ */
    public static final TowerStats CANNON  = new TowerStats("Cannon Tower", 90, 20, 2.0, 2.0, "Shell explodes on a 3x3 area");
    /** ค่าของป้อมไฟ */
    public static final TowerStats FIRE    = new TowerStats("Fire Tower", 70, 12, 1.0, 2.0, "Burns enemies: 4 dmg/s for 3 s");
    /** ค่าของป้อมลม */
    public static final TowerStats WIND    = new TowerStats("Wind Tower", 100, 7, 0.5, 3.0, "Piercing wave hits every enemy in a line");
    /** ค่าของป้อมน้ำแข็ง */
    public static final TowerStats ICE     = new TowerStats("Ice Tower", 75, 5, 1.0, 2.0, "Slows enemies by 40% for 2 s");
    /** ค่าของป้อมพิษ */
    public static final TowerStats POISON  = new TowerStats("Poison Tower", 85, 4, 1.2, 2.0, "Stacks poison (max 5), 2 dmg/s each");
    /** ค่าของป้อมมืด */
    public static final TowerStats DARK    = new TowerStats("Dark Tower", 110, 10, 1.5, 2.0, "Curse: +25% damage taken, +50% gold");

    private TowerCatalog() {}

    /**
     * ค่าของป้อมตามชนิด
     *
     * @param type ชนิดป้อม
     * @return ค่าของป้อมชนิดนั้น
     */
    public static TowerStats of(TowerType type) {
        return switch (type) {
            case ARCHER -> ARCHER;
            case CANNON -> CANNON;
            case FIRE -> FIRE;
            case WIND -> WIND;
            case ICE -> ICE;
            case POISON -> POISON;
            case DARK -> DARK;
        };
    }
}
