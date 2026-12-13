package ui.art;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * แมพหนึ่งด่านแบบเคลื่อนไหว: พื้นหลัง + ชิ้นส่วนเคลื่อนไหว (ลาวา คบไฟ ธง ฯลฯ จาก anim_atlas)
 * + เลเยอร์หน้า (ปราสาท/พีระมิด) ที่ต้องวาดทับศัตรู
 * ขนาด 1024 x 640 พิกเซล
 */
public final class MapArt {

    private record Patch(int x, int y, int w, int h, int ax, int ay) {}

    private final Image background;
    private final Image atlas;
    private final List<Patch> patches = new ArrayList<>();
    private final int animFrames;
    private final double animFrameSec;
    private final int atlasCols;

    private final Sheet front;
    private final double frontX;
    private final double frontY;
    private final double behindMaxX;     // ศัตรูที่ x <= ค่านี้ วาดก่อนเลเยอร์หน้า (แมพลม: เข้าประตูพีระมิด), ติดลบ = ไม่มี

    /**
     * โหลดภาพของแผนที่
     *
     * @param folder โฟลเดอร์ภาพของแผนที่ เช่น {@code "/maps/maps/map1_fire"}
     */
    public MapArt(String folder) {                       // เช่น "/maps/maps/map1_fire"
        background = Art.img(folder + "/background.png");
        Map<String, Object> anim = MiniJson.object(Art.json(folder + "/anim.json"));
        atlas = Art.img(folder + "/" + anim.get("atlas"));
        animFrames = (int) MiniJson.num(anim.get("frames"));
        animFrameSec = MiniJson.num(anim.get("frameMs")) / 1000.0;
        atlasCols = (int) MiniJson.num(anim.get("framesPerRow"));
        for (Object o : MiniJson.array(anim.get("patches"))) {
            Map<String, Object> p = MiniJson.object(o);
            patches.add(new Patch((int) MiniJson.num(p.get("x")), (int) MiniJson.num(p.get("y")),
                    (int) MiniJson.num(p.get("w")), (int) MiniJson.num(p.get("h")),
                    (int) MiniJson.num(p.get("atlasX")), (int) MiniJson.num(p.get("atlasY"))));
        }

        Map<String, Object> fl = MiniJson.object(Art.json(folder + "/front_layer/front_layer.json"));
        String key = fl.keySet().iterator().next();      // castle_front หรือ pyramid_front
        Map<String, Object> f = MiniJson.object(fl.get(key));
        String sheet = key.startsWith("pyramid") ? "pyramid_front_sheet.png" : "castle_front_sheet.png";
        int fw = (int) MiniJson.num(f.get("frameW"));
        int fh = (int) MiniJson.num(f.get("frameH"));
        front = new Sheet(Art.img(folder + "/front_layer/" + sheet), (int) MiniJson.num(f.get("frames")),
                fw, fh, 0, 0, 1000.0 / MiniJson.num(f.get("frameMs")), true);
        frontX = MiniJson.num(f.get("screenX"));
        frontY = MiniJson.num(f.get("screenY"));

        Map<String, Object> obj = MiniJson.object(Art.json(folder + "/objects.json"));
        behindMaxX = obj.containsKey("drawEnemyBehindPyramidIfScreenXAtMost")
                ? MiniJson.num(obj.get("drawEnemyBehindPyramidIfScreenXAtMost")) : -1;
    }

    /**
     * พื้นหลังพร้อมส่วนเคลื่อนไหว (วาดก่อนป้อมและศัตรู) ที่มุมบนซ้ายของแมพคือ (ox, oy)
     *
     * @param g พื้นที่วาด
     * @param t เวลา (วินาที) ใช้ขยับแอนิเมชัน
     * @param ox ระยะเลื่อนแนวนอน
     * @param oy ระยะเลื่อนแนวตั้ง
     */
    public void drawBack(GraphicsContext g, double t, double ox, double oy) {
        g.drawImage(background, ox, oy);
        int f = (int) (t / animFrameSec) % animFrames;
        for (Patch p : patches) {
            g.drawImage(atlas, p.ax() + (f % atlasCols) * p.w(), p.ay() + (f / atlasCols) * p.h(),
                    p.w(), p.h(), ox + p.x(), oy + p.y(), p.w(), p.h());
        }
    }

    /**
     * เลเยอร์หน้า (ปราสาท/พีระมิด) วาดทับศัตรู
     *
     * @param g พื้นที่วาด
     * @param t เวลา (วินาที) ใช้ขยับแอนิเมชัน
     * @param ox ระยะเลื่อนแนวนอน
     * @param oy ระยะเลื่อนแนวตั้ง
     */
    public void drawFront(GraphicsContext g, double t, double ox, double oy) {
        front.draw(g, t, ox + frontX, oy + frontY, false);
    }

    /**
     * ศัตรูที่ตำแหน่ง x นี้ควรวาดก่อนเลเยอร์หน้า (อยู่ "ในประตู") หรือไม่
     *
     * @param enemyX ตำแหน่ง x ของศัตรู
     * @return {@code true} ถ้าศัตรูต้องถูกวาดทับด้วยเลเยอร์หน้า
     */
    public boolean isBehindFront(double enemyX) { return behindMaxX >= 0 && enemyX <= behindMaxX; }
}
