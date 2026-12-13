package ui.art;

import java.util.HashMap;
import java.util.Map;

/** ภาพของศัตรูหนึ่งตัว (เช่น "fire/ifrit") อ่านจากไฟล์ {@code <ชื่อ>.json} ในโฟลเดอร์ของมอนสเตอร์ */
public final class EnemyArt {

    private static final Map<String, EnemyArt> CACHE = new HashMap<>();
    private static Map<String, Sheet> fx;

    /** แอนิเมชันเดิน */
    public final Sheet walk;
    /** แอนิเมชันตาย */
    public final Sheet death;
    /** แอนิเมชันโล่ที่ถืออยู่ (มีเฉพาะ Skeleton Shieldbearer ตัวอื่นเป็น {@code null}) */
    public final Sheet shield;       // เฉพาะ shieldbearer (ไม่มี = null)
    /** แอนิเมชันโล่ถูกโจมตี */
    public final Sheet shieldHit;
    /** แอนิเมชันโล่แตกหลุดออก */
    public final Sheet shieldDrop;

    private EnemyArt(String assetId) {
        String folder = "/enemies/" + assetId;
        String id = assetId.substring(assetId.indexOf('/') + 1);
        Map<String, Object> anims = MiniJson.object(MiniJson.object(Art.json(folder + "/" + id + ".json")).get("animations"));
        walk = sheet(folder, anims, "walk");
        death = sheet(folder, anims, "death");
        shield = sheet(folder, anims, "shield");
        shieldHit = sheet(folder, anims, "shield_hit");
        shieldDrop = sheet(folder, anims, "shield_drop");
    }

    private static Sheet sheet(String folder, Map<String, Object> anims, String name) {
        return anims.containsKey(name) ? Sheet.fromJson(folder, MiniJson.object(anims.get(name))) : null;
    }

    /**
     * ภาพของศัตรูตามชื่อไฟล์ (โหลดครั้งแรกแล้วเก็บไว้ใช้ซ้ำ)
     *
     * @param assetId ชื่อไฟล์ภาพ เช่น {@code "fire/ifrit"}
     * @return ชุดภาพของศัตรูตัวนั้น
     */
    public static EnemyArt of(String assetId) {
        return CACHE.computeIfAbsent(assetId, EnemyArt::new);
    }

    /**
     * เอฟเฟกต์ความสามารถ: ifrit_revive, golem_armor_break, golem_armor_regrow, monk_pulse, heal_sparkle, orc_enrage, orc_rage_aura
     *
     * @param name ชื่อเอฟเฟกต์
     * @return ภาพเอฟเฟกต์
     */
    public static Sheet fx(String name) {
        if (fx == null) {
            fx = new HashMap<>();
            Map<String, Object> anims = MiniJson.object(MiniJson.object(Art.json("/enemies/fx/fx.json")).get("animations"));
            for (var e : anims.entrySet()) fx.put(e.getKey(), Sheet.fromJson("/enemies/fx", MiniJson.object(e.getValue())));
        }
        return fx.get(name);
    }
}
