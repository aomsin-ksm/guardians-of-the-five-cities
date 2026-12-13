package td.effect;

import td.enemy.Enemy;

/**
 * สถานะที่ติดกับศัตรู (ติดไฟ ชะลอ พิษ สาป)
 * ป้อมใหม่ ๆ เพิ่มสถานะใหม่ได้โดยไม่ต้องแก้คลาสศัตรู
 * ตัวคูณทั้งสามมีค่าเริ่มต้นเป็น 1 คลาสที่ใช้ override เฉพาะตัวที่เกี่ยวข้อง
 */
public interface StatusEffect {

    /**
     * ชื่อของสถานะ ใช้แยกชนิดและตรวจว่าติดซ้ำหรือไม่
     *
     * @return ชื่อสถานะ
     */
    String getName();

    /**
     * เรียกทุกเฟรมโดย Enemy
     *
     * @param target ศัตรูที่ติดสถานะนี้
     * @param dt เวลาที่ผ่านไป (วินาที)
     */
    void update(Enemy target, double dt);

    /**
     * หมดเวลาแล้วหรือยัง
     *
     * @return {@code true} ถ้าสถานะหมดผล
     */
    boolean isExpired();

    /**
     * ถูกติดซ้ำ: แต่ละสถานะตัดสินเองว่าจะรีเซ็ตเวลาหรือสะสมชั้น
     *
     * @param incoming สถานะชนิดเดียวกันที่ติดเข้ามาใหม่
     */
    void merge(StatusEffect incoming);

    /**
     * ตัวคูณความเร็วของศัตรู
     *
     * @return ตัวคูณ (1.0 = ไม่เปลี่ยน)
     */
    default double speedMultiplier() { return 1.0; }
    /**
     * ตัวคูณดาเมจที่ศัตรูรับ
     *
     * @return ตัวคูณ (1.0 = ไม่เปลี่ยน)
     */
    default double damageTakenMultiplier() { return 1.0; }
    /**
     * ตัวคูณเหรียญที่ได้ตอนศัตรูตาย
     *
     * @return ตัวคูณ (1.0 = ไม่เปลี่ยน)
     */
    default double rewardMultiplier() { return 1.0; }
}
