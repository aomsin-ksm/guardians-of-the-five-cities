package ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.text.TextAlignment;

/** ปุ่มบน Canvas วาดด้วยกรอบ 9-slice (สี teal = ปุ่มหลัก, plum = ทั่วไป, crimson = ขาย) */
public final class Btn {

    /** ตำแหน่งมุมซ้ายบน (x, y) และขนาด (กว้าง w, สูง h) ของปุ่ม เป็นพิกเซล */
    public double x, y, w, h;
    /** ข้อความบนปุ่ม */
    public String label;
    /** ไอคอนบนปุ่ม (ไม่มีก็ได้) */
    public Image icon;
    /** ชื่อสไตล์สีของปุ่ม เช่น {@code "teal"} หรือ {@code "plum"} */
    public String style;
    /** ปุ่มใช้งานได้หรือไม่ ถ้าไม่ได้จะวาดเป็นสีหม่นและคลิกไม่ได้ */
    public boolean enabled = true;
    /** ปุ่มแสดงอยู่หรือไม่ */
    public boolean visible = true;
    /** สิ่งที่ทำเมื่อกดปุ่ม */
    public final Runnable action;
    /** ขนาดตัวอักษรของข้อความบนปุ่ม */
    public double fontSize = 28;

    /**
     * สร้างปุ่ม
     *
     * @param x ตำแหน่ง x (พิกเซล)
     * @param y ตำแหน่ง y (พิกเซล)
     * @param w ความกว้าง
     * @param h ความสูง
     * @param label ข้อความบนปุ่ม
     * @param style ชื่อสไตล์สี
     * @param action สิ่งที่ทำเมื่อกด
     */
    public Btn(double x, double y, double w, double h, String label, String style, Runnable action) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.label = label;
        this.style = style;
        this.action = action;
    }

    /**
     * ตั้งไอคอนของปุ่ม
     *
     * @param icon ไอคอน
     * @return ปุ่มนี้เอง (เรียกต่อกันได้)
     */
    public Btn icon(Image icon) { this.icon = icon; return this; }

    /**
     * ตั้งขนาดตัวอักษร
     *
     * @param size ขนาดตัวอักษร
     * @return ปุ่มนี้เอง (เรียกต่อกันได้)
     */
    public Btn font(double size) { this.fontSize = size; return this; }

    /**
     * ตำแหน่งนี้อยู่บนปุ่มหรือไม่
     *
     * @param px ตำแหน่ง x ของเมาส์
     * @param py ตำแหน่ง y ของเมาส์
     * @return {@code true} ถ้าอยู่บนปุ่มที่แสดงอยู่
     */
    public boolean contains(double px, double py) {
        return visible && px >= x && px < x + w && py >= y && py < y + h;
    }

    /**
     * วาดปุ่ม
     *
     * @param g พื้นที่วาด
     * @param hover เมาส์อยู่บนปุ่มหรือไม่
     * @param pressed กำลังกดปุ่มอยู่หรือไม่
     */
    public void draw(GraphicsContext g, boolean hover, boolean pressed) {
        if (!visible) return;
        String state = !enabled ? null : pressed ? "pressed" : hover ? "hover" : "normal";
        Image img = state == null ? Theme.med("buttons/btn_disabled.png")
                : Theme.med("buttons/btn_" + style + "_" + state + ".png");
        Theme.nine(g, img, x, y, w, h, 10);
        double off = pressed && enabled ? 2 : 0;
        var font = Theme.jersey(fontSize);
        double textW = label == null || label.isEmpty() ? 0 : Theme.width(font, label);
        double iconW = icon == null ? 0 : icon.getWidth();
        double gap = icon != null && textW > 0 ? 6 : 0;
        double startX = x + (w - (iconW + gap + textW)) / 2;
        if (icon != null) g.drawImage(icon, Math.round(startX), Math.round(y + (h - icon.getHeight()) / 2 + off));
        if (textW > 0) {
            Theme.text(g, label, startX + iconW + gap, y + h / 2 + off, font,
                    enabled ? Theme.CREAM : Theme.CREAM.deriveColor(0, 1, 0.6, 1), TextAlignment.LEFT);
        }
    }
}
