package td.core;

/** สิ่งที่รับดาเมจได้ */
public interface Damageable {
    /**
     * รับดาเมจ
     *
     * @param amount ปริมาณดาเมจ
     * @param type ชนิดของดาเมจ
     * @param kind ลักษณะการโจมตี (เป้าเดี่ยว พื้นที่ หรือต่อเนื่อง)
     */
    void takeDamage(double amount, DamageType type, HitKind kind);
    /**
     * ตายแล้วหรือยัง
     *
     * @return {@code true} ถ้า HP หมด
     */
    boolean isDead();

    /**
     * รับดาเมจแบบโจมตีเป้าเดี่ยว
     *
     * @param amount ปริมาณดาเมจ
     * @param type ชนิดของดาเมจ
     */
    default void takeDamage(double amount, DamageType type) {
        takeDamage(amount, type, HitKind.SINGLE);
    }
}
