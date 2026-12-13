package ui.art;

import java.util.EnumMap;
import java.util.Map;

import javafx.scene.image.Image;
import td.tower.TowerType;

/** ภาพของป้อมหนึ่งชนิด โหลดตามข้อมูลใน towers/towers.json */
public final class TowerArt {

    private static final Map<TowerType, TowerArt> CACHE = new EnumMap<>(TowerType.class);
    private static final String ROOT = "/towers";

    /** แอนิเมชันป้อมตอนไม่ได้ยิง */
    public final Sheet idle;
    /** แอนิเมชันป้อมตอนยิง */
    public final Sheet attack;
    /** เฟรมของแอนิเมชันยิงที่กระสุนออกจากป้อม */
    public final int fireOnFrame;
    /** ตำแหน่ง x ของปากกระบอกบนภาพป้อม (จุดที่กระสุนออก) */
    public final double muzzleX;
    /** ตำแหน่ง y ของปากกระบอกบนภาพป้อม (จุดที่กระสุนออก) */
    public final double muzzleY;
    /** ไอคอนป้อมในร้านค้า */
    public final Image icon;
    /** แอนิเมชันกระสุน */
    public final Sheet projectile;
    /** กระสุนหมุนหันไปตามทิศทางบินหรือไม่ */
    public final boolean projectileRotates;
    /** กระสุนบินเป็นวิถีโค้งหรือไม่ */
    public final boolean projectileArc;
    /** เอฟเฟกต์ตอนกระสุนโดนเป้า */
    public final Sheet hit;
    /** เอฟเฟกต์ตอนสร้างป้อม */
    public final Sheet build;
    /** เอฟเฟกต์ตอนขายป้อม */
    public final Sheet sell;

    private TowerArt(TowerType type) {
        Map<String, Object> t = MiniJson.object(MiniJson.object(Art.json(ROOT + "/towers.json")).get("towers"));
        Map<String, Object> d = MiniJson.object(t.get(type.key()));
        idle = Sheet.fromJson(ROOT, withFps(MiniJson.object(d.get("idle")), 12.5, true));
        Map<String, Object> atk = MiniJson.object(d.get("attack"));
        attack = Sheet.fromJson(ROOT, withFps(atk, 12.5, false));
        fireOnFrame = (int) MiniJson.num(atk.get("fireOnFrame"));
        var mz = MiniJson.array(d.get("muzzle"));
        muzzleX = MiniJson.num(mz.get(0));
        muzzleY = MiniJson.num(mz.get(1));
        icon = Art.img(ROOT + "/" + d.get("icon"));
        Map<String, Object> pr = MiniJson.object(d.get("projectile"));
        projectile = new Sheet(Art.img(ROOT + "/" + pr.get("file")), (int) MiniJson.num(pr.get("frames")),
                (int) MiniJson.num(pr.get("frameW")), (int) MiniJson.num(pr.get("frameH")),
                MiniJson.num(pr.get("frameW")) / 2, MiniJson.num(pr.get("frameH")) / 2, 12.5, true);
        projectileRotates = Boolean.TRUE.equals(pr.get("rotateToVelocity"));
        projectileArc = Boolean.TRUE.equals(pr.get("arc"));
        Map<String, Object> h = MiniJson.object(d.get("hit"));
        var c = MiniJson.array(h.get("centre"));
        hit = new Sheet(Art.img(ROOT + "/" + h.get("file")), (int) MiniJson.num(h.get("frames")),
                (int) MiniJson.num(h.get("frameW")), (int) MiniJson.num(h.get("frameH")),
                MiniJson.num(c.get(0)), MiniJson.num(c.get(1)), 12.5, false);
        build = new Sheet(Art.img(ROOT + "/fx/build/" + type.key() + "_build.png"), 16, 96, 128, 0, 0, 12.5, false);
        sell = new Sheet(Art.img(ROOT + "/fx/sell/" + type.key() + "_sell.png"), 14, 96, 128, 0, 0, 12.5, false);
    }

    private static Map<String, Object> withFps(Map<String, Object> m, double fps, boolean loop) {
        Map<String, Object> c = new java.util.LinkedHashMap<>(m);
        c.put("pivotX", 0.0);
        c.put("pivotY", 0.0);
        c.put("fps", fps);
        c.put("loop", loop);
        return c;
    }

    /**
     * ภาพของป้อมตามชนิด (โหลดครั้งแรกแล้วเก็บไว้ใช้ซ้ำ)
     *
     * @param type ชนิดป้อม
     * @return ชุดภาพของป้อมชนิดนั้น
     */
    public static TowerArt of(TowerType type) {
        return CACHE.computeIfAbsent(type, TowerArt::new);
    }

    // ------------------------------------------------------------ สถานะบนตัวศัตรู

    private static Sheet burn, chill, curse, poison, poisonBadge, curseGold;

    /**
     * เอฟเฟกต์สถานะติดไฟบนตัวศัตรู
     *
     * @return ภาพเอฟเฟกต์
     */
    public static Sheet burn() { return burn != null ? burn : (burn = status("burn", 32, 32, 6, 16, 16)); }
    /**
     * เอฟเฟกต์สถานะชะลอบนตัวศัตรู
     *
     * @return ภาพเอฟเฟกต์
     */
    public static Sheet chill() { return chill != null ? chill : (chill = status("chill", 32, 32, 6, 16, 16)); }
    /**
     * เอฟเฟกต์สถานะสาปบนตัวศัตรู
     *
     * @return ภาพเอฟเฟกต์
     */
    public static Sheet curse() { return curse != null ? curse : (curse = status("curse", 32, 32, 6, 16, 16)); }
    /**
     * เอฟเฟกต์ออร่าสถานะพิษรอบตัวศัตรู
     *
     * @return ภาพเอฟเฟกต์
     */
    public static Sheet poisonAura() {
        return poison != null ? poison : (poison = status("poison_levels", 64, 64, 6, 32, 32));
    }
    /**
     * ป้ายแสดงจำนวนชั้นพิษเหนือศัตรู
     *
     * @return ภาพเอฟเฟกต์
     */
    public static Sheet poisonBadge() {
        return poisonBadge != null ? poisonBadge : (poisonBadge = status("poison_badge", 48, 24, 5, 24, 12));
    }
    /**
     * เอฟเฟกต์เหรียญทองเมื่อฆ่าศัตรูที่โดนสาป
     *
     * @return ภาพเอฟเฟกต์
     */
    public static Sheet curseGold() {
        return curseGold != null ? curseGold : (curseGold = new Sheet(Art.img(ROOT + "/fx/curse_gold.png"),
                8, 64, 64, 32, 40, 12.5, false));
    }

    private static Sheet status(String file, int w, int h, int frames, double px, double py) {
        return new Sheet(Art.img(ROOT + "/status/" + file + ".png"), frames, w, h, px, py, 12.5, true);
    }
}
