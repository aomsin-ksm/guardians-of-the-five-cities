package ui.art;

import java.util.Map;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/** แผ่นสไปรต์แอนิเมชัน (เฟรมเรียงซ้ายไปขวา ขึ้นแถวใหม่เมื่อเต็มความกว้าง) พร้อมจุดอ้างอิง (pivot) */
public final class Sheet {

    private final Image img;
    private final int frames;
    private final int fw;
    private final int fh;
    private final int cols;
    private final double pivotX;
    private final double pivotY;
    private final double fps;
    private final boolean loop;

    /**
     * สร้างชีตภาพแอนิเมชัน
     *
     * @param img ภาพรวมทุกเฟรม
     * @param frames จำนวนเฟรม
     * @param fw ความกว้างของหนึ่งเฟรม
     * @param fh ความสูงของหนึ่งเฟรม
     * @param pivotX จุดอ้างอิงแนวนอนในเฟรม
     * @param pivotY จุดอ้างอิงแนวตั้งในเฟรม
     * @param fps จำนวนเฟรมต่อวินาที
     * @param loop เล่นวนซ้ำหรือไม่
     */
    public Sheet(Image img, int frames, int fw, int fh, double pivotX, double pivotY, double fps, boolean loop) {
        this.img = img;
        this.frames = frames;
        this.fw = fw;
        this.fh = fh;
        this.cols = Math.max(1, (int) (img.getWidth() / fw));
        this.pivotX = pivotX;
        this.pivotY = pivotY;
        this.fps = fps;
        this.loop = loop;
    }

    /**
     * สร้างจากรายการ JSON เช่น {"file","frames","frameW","frameH","pivotX","pivotY","fps","loop"}
     *
     * @param folder โฟลเดอร์ของไฟล์ภาพ
     * @param a รายการข้อมูลของแอนิเมชันหนึ่งอัน
     * @return ชีตภาพ
     */
    public static Sheet fromJson(String folder, Map<String, Object> a) {
        int fw = (int) MiniJson.num(a.get("frameW"));
        int fh = (int) MiniJson.num(a.get("frameH"));
        double px = a.containsKey("pivotX") ? MiniJson.num(a.get("pivotX")) : fw / 2.0;
        double py = a.containsKey("pivotY") ? MiniJson.num(a.get("pivotY")) : fh;
        double fps = a.containsKey("fps") ? MiniJson.num(a.get("fps")) : 12.5;
        boolean loop = !Boolean.FALSE.equals(a.get("loop"));
        return new Sheet(Art.img(folder + "/" + a.get("file")), (int) MiniJson.num(a.get("frames")),
                fw, fh, px, py, fps, loop);
    }

    /**
     * false ถ้าภาพจริงหาย/โหลดไม่ได้ (ได้ภาพว่างเล็ก ๆ แทน)
     *
     * @return {@code true} ถ้าใช้งานได้
     */
    public boolean isUsable() { return img.getWidth() >= fw && img.getHeight() >= fh; }

    /**
     * จำนวนเฟรม
     *
     * @return จำนวนเฟรม
     */
    public int getFrames() { return frames; }
    /**
     * ความกว้างของหนึ่งเฟรม
     *
     * @return ความกว้าง (พิกเซล)
     */
    public int getFrameWidth() { return fw; }
    /**
     * ความสูงของหนึ่งเฟรม
     *
     * @return ความสูง (พิกเซล)
     */
    public int getFrameHeight() { return fh; }
    /**
     * ตำแหน่งจุดอ้างอิงแนวตั้งในเฟรม
     *
     * @return ค่า y ของจุดอ้างอิง
     */
    public double getPivotY() { return pivotY; }
    /**
     * ความยาวของแอนิเมชันหนึ่งรอบ
     *
     * @return เวลา (วินาที)
     */
    public double getDuration() { return frames / fps; }

    /**
     * เฟรมที่ควรแสดงเมื่อผ่านไป t วินาที
     *
     * @param t เวลา (วินาที)
     * @return ลำดับเฟรม
     */
    public int frameAt(double t) {
        int f = (int) Math.floor(Math.max(0, t) * fps);
        return loop ? f % frames : Math.min(f, frames - 1);
    }

    /**
     * แอนิเมชันที่ไม่วนซ้ำเล่นจบแล้วหรือยัง
     *
     * @param t เวลาที่เล่นมา (วินาที)
     * @return {@code true} ถ้าเล่นจบ
     */
    public boolean isFinished(double t) { return !loop && t * fps >= frames; }

    /**
     * วางจุด pivot ของเฟรมไว้ที่ (x, y)
     *
     * @param g พื้นที่วาด
     * @param t เวลา (วินาที)
     * @param x ตำแหน่ง x ของจุดอ้างอิง
     * @param y ตำแหน่ง y ของจุดอ้างอิง
     * @param flip กลับซ้ายขวาหรือไม่
     */
    public void draw(GraphicsContext g, double t, double x, double y, boolean flip) {
        drawFrame(g, frameAt(t), x, y, flip, 0);
    }

    /**
     * วาดเฟรมที่ f ขยาย scale เท่า โดยจุด pivot อยู่ที่ (x, y)
     *
     * @param g พื้นที่วาด
     * @param f ลำดับเฟรม
     * @param x ตำแหน่ง x ของจุดอ้างอิง
     * @param y ตำแหน่ง y ของจุดอ้างอิง
     * @param scale ตัวขยาย
     */
    public void drawFrameScaled(GraphicsContext g, int f, double x, double y, double scale) {
        double sx = (f % cols) * fw;
        double sy = (f / cols) * fh;
        g.drawImage(img, sx, sy, fw, fh, x - pivotX * scale, y - pivotY * scale, fw * scale, fh * scale);
    }

    /**
     * วาดเฟรมที่ระบุ
     *
     * @param g พื้นที่วาด
     * @param f ลำดับเฟรม
     * @param x ตำแหน่ง x ของจุดอ้างอิง
     * @param y ตำแหน่ง y ของจุดอ้างอิง
     * @param flip กลับซ้ายขวาหรือไม่
     * @param row แถวของภาพที่ใช้ (กรณีภาพมีหลายแถว)
     */
    public void drawFrame(GraphicsContext g, int f, double x, double y, boolean flip, int row) {
        double sx = (f % cols) * fw;
        double sy = (f / cols + row) * fh;
        if (flip) {
            g.save();
            g.translate(x, y);
            g.scale(-1, 1);
            g.drawImage(img, sx, sy, fw, fh, -pivotX, -pivotY, fw, fh);
            g.restore();
        } else {
            g.drawImage(img, sx, sy, fw, fh, x - pivotX, y - pivotY, fw, fh);
        }
    }
}
