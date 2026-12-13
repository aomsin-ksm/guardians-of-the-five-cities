package td.core;

/**
 * แม่ของวัตถุที่อยู่บนแผนที่ (ป้อม ศัตรู)
 * เก็บตำแหน่งแบบ private ลูกเปลี่ยนตำแหน่งได้ผ่าน setPosition เท่านั้น
 */
public abstract class GameObject implements Drawable, Updatable {

    private double x;
    private double y;

    /**
     * สร้างวัตถุที่ตำแหน่งเริ่มต้น
     *
     * @param x ตำแหน่ง x เริ่มต้น (พิกเซล)
     * @param y ตำแหน่ง y เริ่มต้น (พิกเซล)
     */
    protected GameObject(double x, double y) {
        this.x = x;
        this.y = y;
    }

    @Override public double getX() { return x; }
    @Override public double getY() { return y; }

    /**
     * เปลี่ยนตำแหน่ง ให้เฉพาะคลาสลูกเรียกได้
     *
     * @param x ตำแหน่ง x ใหม่ (พิกเซล)
     * @param y ตำแหน่ง y ใหม่ (พิกเซล)
     */
    protected void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * ระยะห่างเส้นตรงถึงวัตถุอีกชิ้น
     *
     * @param other วัตถุที่จะวัดระยะถึง
     * @return ระยะห่าง (พิกเซล)
     */
    public double distanceTo(GameObject other) {
        return Math.hypot(x - other.x, y - other.y);
    }
}
