package ui;

import javafx.scene.Parent;

/** หน้าจอหนึ่งหน้าของเกม (เมนู, เลือกด่าน, เล่นเกม) */
public interface Screen {
    /**
     * ส่วนประกอบหลักของหน้าจอที่จะวางในหน้าต่าง
     *
     * @return ส่วนประกอบหลักของหน้า
     */
    Parent getRoot();

    /** เรียกเมื่อหน้านี้ถูกแสดง */
    default void onShow() {}

    /** เรียกเมื่อหน้านี้ถูกซ่อน */
    default void onHide() {}
}
