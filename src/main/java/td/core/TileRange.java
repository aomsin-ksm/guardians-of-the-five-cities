package td.core;

/**
 * ระยะยิงแบบบล็อกสี่เหลี่ยม: แมพแบ่งเป็นช่อง {@link GameConstants#TILE} px
 * ช่องหนึ่งอยู่ในระยะยิงเมื่อ "กลางช่อง" ห่างจากกลางป้อมน้อยกว่ารัศมี (ช่องที่อยู่ขอบวงพอดีไม่นับ)
 * ศัตรูอยู่ในระยะยิงเมื่อช่องที่มันยืนอยู่อยู่ในระยะ ทั้งการเลือกเป้าหมายและการไฮไลต์ใน GUI ใช้กติกาเดียวกันนี้
 * จึงตรงกันเสมอ: ช่องที่ไฮไลต์ยิงได้ทุกช่อง และช่องที่ยิงได้ถูกไฮไลต์ทุกช่อง
 */
public final class TileRange {

    private static final double EDGE = 0.5;   // กันกรณีกลางช่องอยู่บนขอบวงพอดี

    private TileRange() {}

    /**
     * ช่อง (col,row) อยู่ในระยะ radius (px) ของป้อมที่กลางอยู่ที่ (towerX, towerY) หรือไม่
     *
     * @param towerX ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param towerY ตำแหน่ง y กลางป้อม (พิกเซล)
     * @param radius ระยะยิงของป้อม (พิกเซล)
     * @param col คอลัมน์ของช่อง
     * @param row แถวของช่อง
     * @return {@code true} ถ้าช่องนี้อยู่ในระยะ
     */
    public static boolean containsTile(double towerX, double towerY, double radius, int col, int row) {
        double cx = (col + 0.5) * GameConstants.TILE, cy = (row + 0.5) * GameConstants.TILE;
        return Math.hypot(cx - towerX, cy - towerY) < radius - EDGE;
    }

    /**
     * จุด (x, y) บนแมพ (เช่นตำแหน่งศัตรู) อยู่ในช่องที่อยู่ในระยะหรือไม่
     *
     * @param towerX ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param towerY ตำแหน่ง y กลางป้อม (พิกเซล)
     * @param radius ระยะยิงของป้อม (พิกเซล)
     * @param x ตำแหน่ง x ของจุดที่ตรวจ (พิกเซล)
     * @param y ตำแหน่ง y ของจุดที่ตรวจ (พิกเซล)
     * @return {@code true} ถ้าอยู่ในระยะ
     */
    public static boolean contains(double towerX, double towerY, double radius, double x, double y) {
        return containsTile(towerX, towerY, radius,
                (int) Math.floor(x / GameConstants.TILE), (int) Math.floor(y / GameConstants.TILE));
    }
}
