package td.core;

/**
 * เหตุการณ์ที่เกิดในเกม ชั้น logic ส่งออกมา ชั้น GUI อ่านไปวาดเอฟเฟกต์และเล่นเสียง
 * (logic ไม่รู้จัก JavaFX)
 *
 * @param kind   ชนิดเหตุการณ์
 * @param source วัตถุต้นเหตุ (ป้อมหรือศัตรู)
 * @param x      ตำแหน่ง x (พิกเซล)
 * @param y      ตำแหน่ง y (พิกเซล)
 * @param target วัตถุเป้าหมาย (ถ้ามี)
 */
public record GameEvent(Kind kind, Object source, double x, double y, Object target) {

    /** ชนิดของเหตุการณ์ในเกม */
    public enum Kind {
        /** วางป้อมแล้ว */
        TOWER_PLACED,
        /** ขายป้อมแล้ว */
        TOWER_SOLD,
        /** ป้อมยิงหนึ่งนัด */
        TOWER_SHOT,
        /** ศัตรูเข้าฉาก */
        ENEMY_SPAWNED,
        /** ศัตรูตาย */
        ENEMY_DIED,
        /** ศัตรูเดินถึงฐาน (ผู้เล่นเสียชีวิต) */
        BASE_HIT,
        /** Ifrit ฟื้นคืนชีพ */
        IFRIT_REVIVE,
        /** เกราะของ Ice Golem แตก */
        ARMOR_BREAK,
        /** เกราะของ Ice Golem งอกกลับ */
        ARMOR_REGROW,
        /** โล่ของ Skeleton Shieldbearer ถูกโจมตี */
        SHIELD_HIT,
        /** โล่ของ Skeleton Shieldbearer แตก */
        SHIELD_BREAK,
        /** Ash Monk ปล่อยคลื่นล้างสถานะ */
        MONK_PULSE,
        /** ศัตรูได้รับการฟื้น HP */
        HEAL,
        /** Orc เข้าสู่โหมดเดือด */
        ORC_ENRAGE
    }
}
