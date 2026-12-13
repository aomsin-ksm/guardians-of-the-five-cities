package wave;

/**
 * ด่านของเกม มี 5 ด่าน เรียงจากง่ายไปยาก แต่ละด่านเป็นเมืองหนึ่งเมืองที่มีธีมธาตุของตัวเอง (ไฟ ลม น้ำแข็ง พิษ มืด) และมีศัตรู 4 บทบาทประจำด่าน ได้แก่ Normal (พื้นฐาน), Fast (วิ่งเร็ว), Special (มีความสามารถพิเศษ) และ Boss (ออกรอบสุดท้าย)
 *
 * <p>เหรียญที่ศัตรูให้ = {@code ROUND(เหรียญฐานของบทบาท x ตัวคูณเหรียญของด่าน)} ส่วน HP กับความเร็วเป็นค่าคงที่ของศัตรูแต่ละตัว ไม่ถูกคูณตามด่านหรือตามรอบ
 * <p>เมื่อชนะด่านหนึ่ง ผู้เล่นจะปลดล็อกป้อมธาตุของด่านนั้นและเปิดด่านถัดไป
 */
public enum Stage {

    //   ชื่อเมือง       โฟลเดอร์  HPด่าน(ไม่ใช้แล้ว) goldด่าน  ชื่อ,asset, HP, ความเร็ว(ช่อง/วินาที)  (x4 ตามลำดับ Normal, Fast, Special, Boss)
    /** ด่าน 1 เมืองภูเขาไฟ (ธาตุไฟ) ปลดล็อกป้อมไฟเมื่อชนะ */
    FIRE("Volcano City", "fire", 1.0, 1.0,
            new Monster("Fire Guardian", "fire_guardian", 40, 1.0),
            new Monster("Brass Bull", "brass_bull", 25, 2.0),
            new Monster("Ifrit", "ifrit", 90, 1.5),
            new Monster("Fire Salamander", "fire_salamander", 1500, 0.5)),

    /** ด่าน 2 เมืองทะเลทราย (ธาตุลม) ปลดล็อกป้อมลมเมื่อชนะ */
    WIND("Desert City", "wind", 1.5, 1.15,
            new Monster("Skeleton Warrior", "skeleton_warrior", 50, 1.0),
            new Monster("Skeletal Scorpion", "skeletal_scorpion", 35, 2.0),
            new Monster("Skeleton Shieldbearer", "skeleton_shieldbearer", 90, 1.2),
            new Monster("Skeleton Warlord", "skeleton_warlord", 1800, 0.5)),

    /** ด่าน 3 เมืองธารน้ำแข็ง (ธาตุน้ำแข็ง) ปลดล็อกป้อมน้ำแข็งเมื่อชนะ */
    ICE("Glacier City", "ice", 2.2, 1.3,
            new Monster("Ice Gnome", "ice_gnome", 60, 1.0),
            new Monster("Ice Warg", "ice_warg", 40, 2.0),
            new Monster("Ice Golem", "ice_golem", 100, 1.2),
            new Monster("Ice Queen", "ice_queen", 1500, 0.5)),

    /** ด่าน 4 เมืองป่า (ธาตุพิษ) ปลดล็อกป้อมพิษเมื่อชนะ */
    POISON("Forest City", "poison", 3.2, 1.45,
            new Monster("Goblin", "goblin", 60, 1.0),
            new Monster("Black Panther", "black_panther", 60, 2.0),
            new Monster("Orc", "orc", 160, 0.9),
            new Monster("Ogre", "ogre", 1500, 0.5)),

    /** ด่าน 5 เมืองเวทมนตร์ (ธาตุมืด) เป็นด่านสุดท้าย ปลดล็อกป้อมมืดเมื่อชนะ */
    DARK("Magic City", "dark", 4.5, 1.6,
            new Monster("Crown Soldier", "crown_soldier", 60, 1.0),
            new Monster("Rowan", "rowan", 60, 2.0),
            new Monster("Ash Monk", "ash_monk", 160, 1.5),
            new Monster("Crown Guardian", "crown_guardian", 1800, 0.5));

    /**
     * ข้อมูลศัตรูหนึ่งตัวของด่าน
     *
     * @param name ชื่อที่แสดงในเกม
     * @param assetId ชื่อไฟล์ภาพของศัตรูตัวนี้ (ไม่รวมโฟลเดอร์)
     * @param hp พลังชีวิตเริ่มต้น
     * @param speed ความเร็วเดิน (ช่องต่อวินาที)
     */
    public record Monster(String name, String assetId, double hp, double speed) {}

    /** ขนาดของหนึ่งช่องบนแผนที่ (พิกเซล) */
    public static final double PIXELS_PER_TILE = 64;

    /** ชื่อเมืองของด่านที่แสดงบนหน้าจอ */
    public final String displayName;     // ชื่อเมือง (ชื่อแมพ)
    /** ชื่อโฟลเดอร์ที่เก็บภาพของด่านนี้ เช่น {@code "fire"} */
    public final String folder;          // ชื่อโฟลเดอร์ asset: fire / wind / ...
    /** ตัวคูณ HP ของด่าน (ปัจจุบันไม่ได้ใช้คำนวณ เก็บไว้เพื่ออ้างอิง) */
    public final double mapHpMult;
    /** ตัวคูณเหรียญของด่าน ด่านที่ยากกว่าให้เหรียญต่อศัตรูมากกว่า */
    public final double mapGoldMult;
    private final Monster[] monsters;

    Stage(String displayName, String folder, double mapHpMult, double mapGoldMult, Monster... monsters) {
        this.displayName = displayName;
        this.folder = folder;
        this.mapHpMult = mapHpMult;
        this.mapGoldMult = mapGoldMult;
        this.monsters = monsters;
    }

    /**
     * ข้อมูลศัตรูของบทบาทที่ระบุในด่านนี้
     *
     * @param type บทบาทของศัตรู
     * @return ข้อมูลศัตรูตัวนั้น
     */
    public Monster monsterFor(EnemyType type) { return monsters[type.ordinal()]; }

    /**
     * ค่าจริงของศัตรูตามบทบาท: HP และความเร็วคงที่ ไม่คูณตามด่านหรือรอบ ส่วนเหรียญคำนวณจากเหรียญฐานของบทบาทและตัวคูณของด่าน
     *
     * @param type บทบาทของศัตรู
     * @return ค่าของศัตรู (HP ความเร็ว เหรียญ ชีวิตที่เสีย)
     */
    public EnemyStats statsFor(EnemyType type) {
        Monster m = monsterFor(type);
        int gold = (int) Math.round(type.baseGold * mapGoldMult);
        return new EnemyStats(m.hp(), m.speed(), gold, type.lives);
    }

    /**
     * ชื่อศัตรูของบทบาทที่ระบุในด่านนี้
     *
     * @param type บทบาทของศัตรู
     * @return ชื่อศัตรู
     */
    public String nameFor(EnemyType type) { return monsterFor(type).name(); }

    /**
     * ชื่อไฟล์ภาพ เช่น "fire/ifrit"
     *
     * @param type บทบาทของศัตรู
     * @return ชื่อไฟล์ภาพรวมโฟลเดอร์
     */
    public String assetOf(EnemyType type) { return folder + "/" + monsterFor(type).assetId(); }

    /**
     * ชื่อบอสของด่านนี้
     *
     * @return ชื่อบอส
     */
    public String bossName() { return nameFor(EnemyType.BOSS); }
}
