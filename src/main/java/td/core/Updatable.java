package td.core;

/** สิ่งที่ต้องอัปเดตทุกเฟรมของ game loop (ป้อม ศัตรู กระสุน) */
public interface Updatable {
    /**
     * อัปเดตสถานะหนึ่งเฟรม
     *
     * @param dt เวลาที่ผ่านไปจากเฟรมก่อน (วินาที)
     */
    void update(double dt);
}
