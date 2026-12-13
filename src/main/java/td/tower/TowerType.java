package td.tower;

/** ป้อม 7 แบบ ตามลำดับในร้านค้า (ป้อมธาตุแต่ละอันปลดล็อกจากการผ่านด่านของธาตุนั้น) */
public enum TowerType {
    /** ป้อมธนู: ยิงลูกธนูใส่ศัตรูเป้าเดียว (ซื้อได้ตั้งแต่เริ่ม) */
    ARCHER("Archer Tower"),
    /** ป้อมปืนใหญ่: ลูกระเบิดทำดาเมจเป็นพื้นที่ 3x3 ช่อง (ซื้อได้ตั้งแต่เริ่ม) */
    CANNON("Cannon Tower"),
    /** ป้อมไฟ: ทำให้ศัตรูติดไฟ (ปลดล็อกเมื่อชนะด่าน 1) */
    FIRE("Fire Tower"),
    /** ป้อมลม: คลื่นลมทะลุโดนศัตรูทุกตัวในแนวเส้นตรง (ปลดล็อกเมื่อชนะด่าน 2) */
    WIND("Wind Tower"),
    /** ป้อมน้ำแข็ง: ทำให้ศัตรูเดินช้าลง (ปลดล็อกเมื่อชนะด่าน 3) */
    ICE("Ice Tower"),
    /** ป้อมพิษ: ใส่พิษสะสมได้หลายชั้น (ปลดล็อกเมื่อชนะด่าน 4) */
    POISON("Poison Tower"),
    /** ป้อมมืด: สาปให้ศัตรูรับดาเมจมากขึ้นและให้เหรียญมากขึ้น (ปลดล็อกเมื่อชนะด่าน 5) */
    DARK("Dark Tower");

    private final String displayName;

    TowerType(String displayName) { this.displayName = displayName; }

    /**
     * ชื่อป้อมที่แสดงในเกม
     *
     * @return ชื่อป้อม
     */
    public String getDisplayName() { return displayName; }

    /**
     * ชื่อไฟล์ภาพ เช่น "archer"
     *
     * @return ชื่อตัวพิมพ์เล็ก เช่น {@code "archer"}
     */
    public String key() { return name().toLowerCase(); }
}
