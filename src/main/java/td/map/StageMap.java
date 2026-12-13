package td.map;

import td.core.PathTrack;

/**
 * แผนที่หนึ่งด่าน เป็นตารางช่อง {@value #COLS} x {@value #ROWS} (1024 x 640 พิกเซล) แถวบนสุด (row 0) เป็นแถวตกแต่งว่างเปล่า ไม่มีทางเดินหรือจุดวางป้อม
 *
 * <p>ทางเดินเก็บเป็น "จุดเลี้ยว" หน่วยพิกเซล จุดวางป้อมเก็บเป็น {col, row} นับจากมุมซ้ายบนที่ {0, 0}
 */
public final class StageMap {

    /** จำนวนคอลัมน์ของแผนที่ */
    public static final int COLS = 16;
    /** จำนวนแถวของแผนที่ */
    public static final int ROWS = 10;

    private final String name;
    private final double[][] waypoints;
    private final int[][] spots;

    /**
     * สร้างแผนที่
     *
     * @param name ชื่อเมือง
     * @param waypoints จุดเลี้ยวของทางเดิน {x, y} (พิกเซล) อย่างน้อย 2 จุด
     * @param spots จุดวางป้อม {col, row}
     * @throws IllegalArgumentException ถ้ามีจุดเลี้ยวน้อยกว่า 2 จุด หรือมีจุดวางป้อมอยู่แถวตกแต่ง
     */
    public StageMap(String name, double[][] waypoints, int[][] spots) {
        if (waypoints.length < 2) throw new IllegalArgumentException("need at least 2 waypoints");
        for (int[] s : spots) {
            if (s[1] < 1) throw new IllegalArgumentException("row 0 is decoration only: no tower pads");
        }
        this.name = name;
        this.waypoints = new double[waypoints.length][];
        for (int i = 0; i < waypoints.length; i++) this.waypoints[i] = waypoints[i].clone();
        this.spots = new int[spots.length][];
        for (int i = 0; i < spots.length; i++) this.spots[i] = spots[i].clone();
    }

    /**
     * ชื่อเมืองของแผนที่
     *
     * @return ชื่อเมือง
     */
    public String getName() { return name; }

    /**
     * จำนวนจุดวางป้อม
     *
     * @return จำนวนจุด
     */
    public int getSpotCount() { return spots.length; }

    /**
     * จุดวางป้อมลำดับที่ index เป็น {col, row}
     *
     * @param index ลำดับของจุดวางป้อม
     * @return {col, row}
     */
    public int[] getSpot(int index) { return spots[index].clone(); }

    /**
     * จุดเริ่มของทางเดิน {x, y} (พิกเซล)
     *
     * @return จุดเริ่ม {x, y}
     */
    public double[] getStart() { return waypoints[0].clone(); }

    /**
     * จุดสุดทางที่ศัตรูเข้าฐาน {x, y} (พิกเซล)
     *
     * @return จุดฐาน {x, y}
     */
    public double[] getBase() { return waypoints[waypoints.length - 1].clone(); }

    /**
     * จำนวนจุดเลี้ยวของทางเดิน
     *
     * @return จำนวนจุด
     */
    public int getWaypointCount() { return waypoints.length; }

    /**
     * จุดเลี้ยวลำดับที่ระบุ
     *
     * @param i ลำดับจุดเลี้ยว
     * @return ตำแหน่ง {x, y} (พิกเซล)
     */
    public double[] getWaypoint(int i) { return waypoints[i].clone(); }

    /**
     * คืน index ของจุดวางป้อมที่ช่องนี้ หรือ -1 ถ้าไม่ใช่จุดวางป้อม
     *
     * @param col คอลัมน์
     * @param row แถว
     * @return ลำดับของจุดวางป้อม
     */
    public int spotIndexAt(int col, int row) {
        for (int i = 0; i < spots.length; i++) {
            if (spots[i][0] == col && spots[i][1] == row) return i;
        }
        return -1;
    }

    /**
     * แปลงทางเดินเป็น {@link PathTrack} ให้ศัตรูเดิน
     *
     * @return ทางเดิน
     */
    public PathTrack toTrack() { return new PathTrack(waypoints); }
}
