package ui;

import javafx.application.Application;

/**
 * จุดเริ่มโปรแกรมสำหรับ jar (java -jar ...)
 * ต้องแยกจาก Main เพราะคลาสที่ extends Application เป็น main ตรงๆ ใน jar ธรรมดาไม่ได้
 */
public final class Launcher {
    private Launcher() {}

    /**
     * จุดเริ่มโปรแกรมสำหรับไฟล์ jar (เรียก {@link Main} ผ่าน {@code Application.launch} เพราะคลาสที่ extends Application ใช้เป็น main ตรง ๆ ใน jar ธรรมดาไม่ได้)
     *
     * @param args อาร์กิวเมนต์จากบรรทัดคำสั่ง
     */
    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
