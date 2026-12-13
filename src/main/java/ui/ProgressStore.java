package ui;

import td.tower.TowerType;
import wave.Stage;

/**
 * ความคืบหน้าของผู้เล่น เก็บในหน่วยความจำอย่างเดียว: ปิดเกมแล้วทุกอย่างรีเซ็ต
 * เปิดใหม่ต้องเริ่มปลดล็อกตั้งแต่ด่านแรก (ด่านที่ผ่านแล้ว ป้อมที่ปลดล็อก และดาวหายหมด)
 * ชนะด่านที่ n = ปลดล็อกด่านถัดไป และปลดล็อกป้อมธีมของด่านที่ n ให้ซื้อในร้านค้า
 */
public final class ProgressStore {

    private static int cleared = 0;
    private static final int[] stars = new int[Stage.values().length];

    private ProgressStore() {}

    /**
     * จำนวนด่านที่ชนะแล้ว (0..5)
     *
     * @return จำนวนด่านที่ชนะแล้ว
     */
    public static int clearedCount() { return cleared; }

    /**
     * จำนวนด่านที่เล่นได้ (1..5)
     *
     * @return จำนวนด่านที่เล่นได้
     */
    public static int unlockedCount() {
        return Math.min(Stage.values().length, cleared + 1);
    }

    /**
     * ด่านนี้เล่นได้แล้วหรือยัง
     *
     * @param stage ด่าน
     * @return {@code true} ถ้าเล่นได้
     */
    public static boolean isUnlocked(Stage stage) {
        return stage.ordinal() < unlockedCount();
    }

    /**
     * ป้อมของด่าน (ชื่อด่านกับชื่อป้อมตรงกัน: FIRE, WIND, ICE, POISON, DARK)
     *
     * @param stage ด่าน
     * @return ป้อมที่ปลดล็อกจากด่านนั้น
     */
    public static TowerType towerOf(Stage stage) {
        return TowerType.valueOf(stage.name());
    }

    /**
     * ป้อมที่ใช้ได้ในด่านนี้: ป้อมพื้นฐาน (Archer, Cannon) + ป้อมของด่านที่ผ่านมาแล้ว + ป้อมของด่านปัจจุบัน
     *
     * @param type ชนิดป้อม
     * @param current ด่านที่กำลังเล่น
     * @return {@code true} ถ้าใช้ป้อมนี้ได้
     */
    public static boolean isTowerAvailable(TowerType type, Stage current) {
        if (type == TowerType.ARCHER || type == TowerType.CANNON) return true;
        Stage owner = Stage.valueOf(type.name());
        return owner == current || owner.ordinal() < cleared;
    }

    /**
     * ดาวที่ดีที่สุดของด่านนี้ในรอบการเล่นนี้ 0..3
     *
     * @param stage ด่าน
     * @return จำนวนดาวที่ดีที่สุด
     */
    public static int bestStars(Stage stage) { return stars[stage.ordinal()]; }

    /**
     * บันทึกดาวของรอบที่เพิ่งชนะ (เก็บเฉพาะถ้าดีกว่าเดิม)
     *
     * @param stage ด่าน
     * @param count ดาวของรอบที่เพิ่งจบ
     */
    public static void recordStars(Stage stage, int count) {
        stars[stage.ordinal()] = Math.max(stars[stage.ordinal()], Math.max(0, Math.min(3, count)));
    }

    /**
     * เรียกเมื่อชนะด่านนี้
     *
     * @param stage ด่านที่เพิ่งชนะ
     */
    public static void markCleared(Stage stage) {
        cleared = Math.max(cleared, stage.ordinal() + 1);
    }
}
