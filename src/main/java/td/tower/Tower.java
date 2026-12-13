package td.tower;

import td.core.GameConstants;
import td.core.GameEvent;
import td.core.GameObject;
import td.core.GameWorld;
import td.enemy.Enemy;

/**
 * แม่ของป้อมทุกชนิด
 *
 * <p>Template method: {@link #update} จัดจังหวะ (cooldown, เลือกเป้า) เหมือนกันทุกป้อม
 * ส่วน {@link #attack} เป็น abstract ให้ป้อมแต่ละแบบทำต่างกัน (polymorphism)
 */
public abstract class Tower extends GameObject {

    private final TowerType type;
    private final TowerStats stats;
    private double cooldownLeft;
    private GameWorld world;
    private double sinceShot = 99;          // วินาทีนับจากยิงครั้งล่าสุด
    private double lastTargetX;
    private double lastTargetY;

    /**
     * สร้างป้อม โดยอ่านค่าของป้อมจาก {@link TowerCatalog}
     *
     * @param type ชนิดป้อม
     * @param x ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param y ตำแหน่ง y กลางป้อม (พิกเซล)
     */
    protected Tower(TowerType type, double x, double y) {
        super(x, y);
        this.type = type;
        this.stats = TowerCatalog.of(type);
    }

    /**
     * GameWorld เรียกตอนวางป้อม
     *
     * @param world โลกที่ป้อมอยู่
     */
    public void setWorld(GameWorld world) { this.world = world; }

    @Override
    public void update(double dt) {
        cooldownLeft -= dt;
        sinceShot += dt;
        if (cooldownLeft > 0 || world == null) return;
        Enemy target = findTarget();
        if (target != null) {
            lastTargetX = target.getX();
            lastTargetY = target.getY();
            attack(target);
            world.emit(new GameEvent(GameEvent.Kind.TOWER_SHOT, this, lastTargetX, lastTargetY, target));
            sinceShot = 0;
            cooldownLeft = stats.cooldown();
        }
    }

    /**
     * โจมตีเป้าหมาย: ป้อมแต่ละแบบกำหนดเอง
     *
     * @param target ศัตรูที่ถูกเลือกเป็นเป้า
     */
    protected abstract void attack(Enemy target);

    /**
     * เลือกศัตรูที่เดินไปไกลที่สุดในระยะ
     *
     * @return เป้าหมาย หรือ {@code null} ถ้าไม่มีศัตรูในระยะ
     */
    protected Enemy findTarget() {
        Enemy best = null;
        for (Enemy e : world.enemiesInTowerRange(getX(), getY(), getRangePixels())) {
            if (best == null || e.getProgress() > best.getProgress()) best = e;
        }
        return best;
    }

    /**
     * โลกที่ป้อมอยู่
     *
     * @return โลกของเกม
     */
    protected GameWorld getWorld() { return world; }

    // ------------------------------------------------------------ ข้อมูลสำหรับกล่องข้อมูลและร้านค้า

    /**
     * ชนิดของป้อม
     *
     * @return ชนิดป้อม
     */
    public TowerType getType() { return type; }
    /**
     * ชื่อป้อม
     *
     * @return ชื่อป้อม
     */
    public String getName() { return stats.name(); }
    /**
     * ราคาซื้อ
     *
     * @return ราคา (เหรียญ)
     */
    public int getPrice() { return stats.price(); }
    /**
     * ดาเมจต่อการยิงหนึ่งครั้ง
     *
     * @return ดาเมจ
     */
    public double getDamage() { return stats.damage(); }
    /**
     * เวลารอระหว่างการยิงแต่ละครั้ง
     *
     * @return เวลา (วินาที)
     */
    public double getCooldown() { return stats.cooldown(); }
    /**
     * ระยะยิงเป็นจำนวนช่อง
     *
     * @return ระยะ (ช่อง)
     */
    public double getRange() { return stats.range(); }
    /**
     * คำอธิบายสั้นของป้อม
     *
     * @return คำอธิบาย
     */
    public String getDescription() { return stats.description(); }
    /**
     * ระยะยิงเป็นพิกเซล
     *
     * @return ระยะ (พิกเซล)
     */
    public double getRangePixels() { return stats.range() * GameConstants.TILE; }

    /**
     * เวลาตั้งแต่ยิงครั้งล่าสุด (ใช้ทำแอนิเมชัน)
     *
     * @return เวลา (วินาที)
     */
    public double getSecondsSinceShot() { return sinceShot; }
    /**
     * ตำแหน่ง x ของเป้าหมายที่ยิงครั้งล่าสุด
     *
     * @return ค่า x (พิกเซล)
     */
    public double getLastTargetX() { return lastTargetX; }
    /**
     * ตำแหน่ง y ของเป้าหมายที่ยิงครั้งล่าสุด
     *
     * @return ค่า y (พิกเซล)
     */
    public double getLastTargetY() { return lastTargetY; }

    /**
     * เหรียญที่ได้คืนเมื่อขายป้อม (60% ของราคาซื้อ)
     *
     * @return เหรียญที่ได้คืน
     */
    public int getSellValue() { return (int) Math.round(stats.price() * GameConstants.SELL_RATIO); }

    @Override public String getSpriteKey() { return "tower_" + type.key(); }
}
