package td.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import td.enemy.Enemy;
import td.tower.Tower;

/**
 * โลกของเกมหนึ่งด่าน เก็บรายการป้อมกับศัตรู และประสานงานกันทุกเฟรม
 * GUI อ่านสถานะผ่าน getter ส่วนการเปลี่ยนแปลงทำผ่านเมธอดของคลาสนี้เท่านั้น
 */
public class GameWorld {

    private final PathTrack track;
    private final Player player;
    private final Random random;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Enemy> pendingSpawns = new ArrayList<>();   // กันแก้ลิสต์ระหว่างวน
    private final List<Tower> towers = new ArrayList<>();
    private final List<GameEvent> events = new ArrayList<>();

    /**
     * สร้างโลกของด่านหนึ่ง
     *
     * @param track ทางเดินของศัตรู
     * @param player ผู้เล่น (เหรียญและชีวิต)
     * @param random ตัวสุ่มที่ใช้ในเกม (ส่งเข้ามาเพื่อให้ทดสอบซ้ำได้)
     */
    public GameWorld(PathTrack track, Player player, Random random) {
        this.track = track;
        this.player = player;
        this.random = random;
    }

    // ------------------------------------------------------------ คำสั่งจากผู้เล่นและ WaveManager

    /**
     * เพิ่มศัตรูเข้าโลก (จะเข้าฉากจริงในเฟรมถัดไป)
     *
     * @param enemy ศัตรูที่จะปล่อย
     */
    public void spawnEnemy(Enemy enemy) { pendingSpawns.add(enemy); }

    /**
     * วางป้อมพื้นฐานหรือป้อมอื่นจากร้านค้า คืน false ถ้าเงินไม่พอ
     *
     * @param tower ป้อมที่จะวาง
     * @return {@code true} ถ้าซื้อและวางสำเร็จ
     */
    public boolean placeTower(Tower tower) {
        if (!player.spend(tower.getPrice())) return false;
        towers.add(tower);
        tower.setWorld(this);
        emit(new GameEvent(GameEvent.Kind.TOWER_PLACED, tower, tower.getX(), tower.getY(), null));
        return true;
    }

    /**
     * ขายป้อม ได้เหรียญคืนตามราคาขาย
     *
     * @param tower ป้อมที่จะขาย
     * @return {@code true} ถ้ามีป้อมนี้อยู่และขายสำเร็จ
     */
    public boolean sellTower(Tower tower) {
        if (!towers.remove(tower)) return false;
        player.earn(tower.getSellValue());
        emit(new GameEvent(GameEvent.Kind.TOWER_SOLD, tower, tower.getX(), tower.getY(), null));
        return true;
    }

    // ------------------------------------------------------------ game loop

    /**
     * เดินโลกไปหนึ่งเฟรม: ศัตรูใหม่เข้าฉาก ป้อมยิง ศัตรูเดิน จากนั้นจัดการศัตรูที่ตาย (ให้เหรียญ) หรือถึงฐาน (เสียชีวิต)
     *
     * @param dt เวลาที่ผ่านไป (วินาที)
     */
    public void update(double dt) {
        for (Enemy e : pendingSpawns) {
            e.setWorld(this);
            enemies.add(e);
            emit(new GameEvent(GameEvent.Kind.ENEMY_SPAWNED, e, e.getX(), e.getY(), null));
        }
        pendingSpawns.clear();

        for (Tower t : towers) t.update(dt);

        for (var it = enemies.iterator(); it.hasNext(); ) {
            Enemy e = it.next();
            e.update(dt);
            if (e.isDead()) {
                player.earn(e.getReward());
                e.onDeath(this);            // polymorphism: ศัตรูบางชนิดทำอะไรตอนตาย
                emit(new GameEvent(GameEvent.Kind.ENEMY_DIED, e, e.getX(), e.getY(), null));
                it.remove();
            } else if (e.hasReachedBase()) {
                player.loseLives(e.getLivesCost());
                emit(new GameEvent(GameEvent.Kind.BASE_HIT, e, e.getX(), e.getY(), null));
                it.remove();
            }
        }
    }

    // ------------------------------------------------------------ เหตุการณ์สำหรับ GUI

    /**
     * logic ส่งเหตุการณ์ (ยิง ตาย ฯลฯ) เข้าคิว
     *
     * @param event เหตุการณ์ที่เกิดขึ้น
     */
    public void emit(GameEvent event) { events.add(event); }

    /**
     * GUI เรียกทุกเฟรมเพื่อเอาเหตุการณ์ที่เกิดขึ้นไปวาด/เล่นเสียง (คิวจะถูกล้าง)
     *
     * @return เหตุการณ์ที่สะสมไว้ (คิวถูกล้างหลังเรียก)
     */
    public List<GameEvent> drainEvents() {
        List<GameEvent> out = new ArrayList<>(events);
        events.clear();
        return out;
    }

    // ------------------------------------------------------------ ข้อมูลให้ป้อมและ GUI

    /**
     * ศัตรูที่ป้อมยิงได้: ช่องที่ศัตรูยืนอยู่ต้องอยู่ในระยะแบบบล็อก (ดู {@link TileRange})
     *
     * @param towerX ตำแหน่ง x กลางป้อม (พิกเซล)
     * @param towerY ตำแหน่ง y กลางป้อม (พิกเซล)
     * @param radius ระยะยิง (พิกเซล)
     * @return ศัตรูที่อยู่ในระยะ
     */
    public List<Enemy> enemiesInTowerRange(double towerX, double towerY, double radius) {
        List<Enemy> result = new ArrayList<>();
        for (Enemy e : enemies) {
            if (!e.isDead() && TileRange.contains(towerX, towerY, radius, e.getX(), e.getY())) result.add(e);
        }
        return result;
    }

    /**
     * ศัตรูที่อยู่ในวงกลมรัศมี radius (ใช้กับความสามารถของศัตรู ไม่ใช่ระยะยิงของป้อม)
     *
     * @param x ตำแหน่ง x กลางวง (พิกเซล)
     * @param y ตำแหน่ง y กลางวง (พิกเซล)
     * @param radius รัศมีวงกลม (พิกเซล)
     * @return ศัตรูที่อยู่ในวง
     */
    public List<Enemy> enemiesInRange(double x, double y, double radius) {
        List<Enemy> result = new ArrayList<>();
        for (Enemy e : enemies) {
            if (!e.isDead() && Math.hypot(e.getX() - x, e.getY() - y) <= radius) result.add(e);
        }
        return result;
    }

    /**
     * ศัตรูที่ยังอยู่ รวมตัวที่รอเข้าฉาก (WaveManager ใช้เช็กว่ารอบจบหรือยัง)
     *
     * @return จำนวนศัตรูที่ยังอยู่
     */
    public int aliveEnemyCount() { return enemies.size() + pendingSpawns.size(); }

    /**
     * ศัตรูที่อยู่ในโลก (อ่านได้อย่างเดียว)
     *
     * @return รายการศัตรู
     */
    public List<Enemy> getEnemies() { return Collections.unmodifiableList(enemies); }
    /**
     * ป้อมที่วางอยู่ (อ่านได้อย่างเดียว)
     *
     * @return รายการป้อม
     */
    public List<Tower> getTowers() { return Collections.unmodifiableList(towers); }
    /**
     * ผู้เล่น
     *
     * @return ผู้เล่นของด่านนี้
     */
    public Player getPlayer() { return player; }
    /**
     * ทางเดินของศัตรู
     *
     * @return ทางเดิน
     */
    public PathTrack getTrack() { return track; }
    /**
     * ตัวสุ่มของเกม
     *
     * @return ตัวสุ่ม
     */
    public Random getRandom() { return random; }
}
