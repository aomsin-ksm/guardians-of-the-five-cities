package td.core;

/**
 * สิ่งที่ต้องวาดลงจอ ชั้น GUI ใช้แค่ interface นี้ ไม่ต้องรู้ว่าเป็นป้อมหรือศัตรูชนิดไหน
 * (ชั้น logic จึงไม่ผูกกับ JavaFX และเขียน JUnit ได้)
 */
public interface Drawable {
    /**
     * ตำแหน่งแนวนอนบนแผนที่
     *
     * @return ค่า x (พิกเซล)
     */
    double getX();
    /**
     * ตำแหน่งแนวตั้งบนแผนที่
     *
     * @return ค่า y (พิกเซล)
     */
    double getY();
    /**
     * ชื่อคีย์ของภาพ เช่น "tower_fire" ให้ GUI ไปหาภาพจากชื่อนี้
     *
     * @return ชื่อคีย์ของภาพ
     */
    String getSpriteKey();
}
