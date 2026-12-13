package td.core;

/** ทางเดินของศัตรู เป็นเส้นตรงต่อกันหลายท่อน ถามตำแหน่งจากระยะที่เดินไปแล้ว (พิกเซล) */
public class PathTrack {

    private final double[][] points;
    private final double[] cumulative;   // ระยะสะสมถึงจุดที่ i

    /**
     * สร้างทางเดินจากจุดเลี้ยว
     *
     * @param waypoints จุดเลี้ยวแบบ {x, y} (พิกเซล) อย่างน้อย 2 จุด
     * @throws IllegalArgumentException ถ้ามีจุดน้อยกว่า 2 จุด
     */
    public PathTrack(double[][] waypoints) {
        if (waypoints.length < 2) {
            throw new IllegalArgumentException("ต้องมี waypoint อย่างน้อย 2 จุด");
        }
        points = new double[waypoints.length][];
        cumulative = new double[waypoints.length];
        for (int i = 0; i < waypoints.length; i++) {
            points[i] = waypoints[i].clone();
            if (i > 0) {
                cumulative[i] = cumulative[i - 1]
                        + Math.hypot(points[i][0] - points[i - 1][0], points[i][1] - points[i - 1][1]);
            }
        }
    }

    /**
     * สร้างจากมุมเลี้ยวแบบ {col,row} ของตารางช่อง โดยใช้กึ่งกลางช่อง
     *
     * @param cells มุมเลี้ยวแบบ {col, row}
     *
     * @return ทางเดินที่ผ่านกึ่งกลางของแต่ละช่อง
     */
    public static PathTrack fromCells(int[][] cells) {
        double[][] p = new double[cells.length][2];
        for (int i = 0; i < cells.length; i++) {
            p[i][0] = cells[i][0] * GameConstants.TILE + GameConstants.TILE / 2.0;
            p[i][1] = cells[i][1] * GameConstants.TILE + GameConstants.TILE / 2.0;
        }
        return new PathTrack(p);
    }

    /**
     * ความยาวทางเดินทั้งหมด
     *
     * @return ความยาว (พิกเซล)
     */
    public double getLength() { return cumulative[cumulative.length - 1]; }

    /**
     * ตำแหน่ง {x, y} ที่ระยะ distance (ถ้าเกินปลายทางจะได้ปลายทาง)
     *
     * @param distance ระยะที่เดินไปแล้วจากจุดเริ่ม (พิกเซล)
     * @return ตำแหน่ง {x, y}
     */
    public double[] positionAt(double distance) {
        double d = Math.max(0, Math.min(distance, getLength()));
        for (int i = 1; i < points.length; i++) {
            if (d <= cumulative[i]) {
                double seg = cumulative[i] - cumulative[i - 1];
                double t = seg == 0 ? 0 : (d - cumulative[i - 1]) / seg;
                return new double[] {
                        points[i - 1][0] + (points[i][0] - points[i - 1][0]) * t,
                        points[i - 1][1] + (points[i][1] - points[i - 1][1]) * t };
            }
        }
        return points[points.length - 1].clone();
    }
}
