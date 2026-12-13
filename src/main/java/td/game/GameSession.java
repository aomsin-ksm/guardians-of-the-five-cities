package td.game;

import java.util.Random;

import td.core.GameConstants;
import td.core.GameWorld;
import td.core.Player;
import td.enemy.EnemyFactory;
import td.map.StageMap;
import td.map.StageMaps;
import td.tower.TowerType;
import td.tower.Tower;
import td.tower.TowerFactory;
import wave.EnemyType;
import wave.Stage;
import wave.WaveManager;

/**
 * เกมหนึ่งด่านตั้งแต่เริ่มจนจบ รวม map + world + wave + player ไว้ที่เดียว
 * GUI เรียก update(dt) ทุกเฟรมแล้วอ่านค่าไปวาด
 */
public class GameSession {

    /** สถานะของเกมหนึ่งด่าน: RUNNING = กำลังเล่น, PAUSED = หยุดชั่วคราว, WON = ชนะ, LOST = แพ้ */
    public enum State {
        /** กำลังเล่น */
        RUNNING,
        /** หยุดชั่วคราว */
        PAUSED,
        /** ชนะด่านแล้ว (จบครบทุกรอบและฐานยังไม่แตก) */
        WON,
        /** แพ้ (ชีวิตของฐานหมด) */
        LOST
    }

    /** เหรียญเริ่มต้นของผู้เล่น */
    public static final int START_COINS = td.core.GameBalance.START_COINS;
    /** ชีวิตของฐานตอนเริ่ม */
    public static final int START_LIVES = 20;

    private final Stage stage;
    private final StageMap map;
    private final GameWorld world;
    private final WaveManager waves = new WaveManager();
    private State state = State.RUNNING;

    /**
     * เริ่มเกมด่านใหม่ด้วยเหรียญและชีวิตเริ่มต้น
     *
     * @param stage ด่านที่จะเล่น
     * @param random ตัวสุ่ม
     */
    public GameSession(Stage stage, Random random) {
        this(stage, new Player(START_COINS, START_LIVES), random);
    }

    /**
     * เริ่มเกมด่านใหม่ด้วยผู้เล่นที่กำหนดเอง
     *
     * @param stage ด่านที่จะเล่น
     * @param player ผู้เล่น (เหรียญและชีวิต)
     * @param random ตัวสุ่ม
     */
    public GameSession(Stage stage, Player player, Random random) {
        this.stage = stage;
        this.map = StageMaps.of(stage);
        this.world = new GameWorld(map.toTrack(), player, random);
    }

    /**
     * เดินเกมไป dt วินาที (ไม่ทำอะไรถ้าหยุดชั่วคราวหรือจบแล้ว)
     *
     * @param dt เวลาที่ผ่านไปจากเฟรมก่อน (วินาที)
     */
    public void update(double dt) {
        if (state != State.RUNNING) return;
        for (EnemyType type : waves.update(dt, world.aliveEnemyCount())) {
            world.spawnEnemy(EnemyFactory.create(type, stage, world.getTrack()));
        }
        world.update(dt);
        if (world.getPlayer().isDefeated()) {
            state = State.LOST;
        } else if (waves.isFinished()) {
            state = State.WON;
        }
    }

    // ------------------------------------------------------------ คำสั่งผู้เล่น

    /** หยุดเกมชั่วคราว (ทำได้เมื่อกำลังเล่นอยู่) */
    public void pause() { if (state == State.RUNNING) state = State.PAUSED; }

    /** เล่นต่อหลังหยุดชั่วคราว */
    public void resume() { if (state == State.PAUSED) state = State.RUNNING; }

    /**
     * ปุ่ม Start Wave / ข้ามเวลารอ
     *
     * @return {@code true} ถ้าเริ่มรอบถัดไปได้
     */
    public boolean skipWait() { return state == State.RUNNING && waves.startNextWave(); }

    /**
     * ซื้อและวางป้อมที่จุดวางป้อม จ่ายเต็มราคา คืน false ถ้าจุดไม่ว่าง เงินไม่พอ หรือ index ผิด
     *
     * @param spotIndex ลำดับของจุดวางป้อม
     * @param type ชนิดป้อมที่จะซื้อ
     * @return {@code true} ถ้าวางสำเร็จ
     */
    public boolean placeAt(int spotIndex, TowerType type) {
        if (state != State.RUNNING && state != State.PAUSED) return false;
        if (spotIndex < 0 || spotIndex >= map.getSpotCount() || towerAtSpot(spotIndex) != null) return false;
        int[] s = map.getSpot(spotIndex);
        return world.placeTower(TowerFactory.create(type, centerX(s[0]), centerY(s[1])));
    }

    /**
     * ขายป้อมและได้เหรียญคืน
     *
     * @param tower ป้อมที่จะขาย
     * @return {@code true} ถ้าขายสำเร็จ
     */
    public boolean sell(Tower tower) { return world.sellTower(tower); }

    /**
     * ป้อมที่ตั้งอยู่ที่จุดนี้ หรือ null
     *
     * @param spotIndex ลำดับของจุดวางป้อม
     * @return ป้อมที่อยู่ที่จุดนั้น
     */
    public Tower towerAtSpot(int spotIndex) {
        int[] s = map.getSpot(spotIndex);
        for (Tower t : world.getTowers()) {
            if (t.getX() == centerX(s[0]) && t.getY() == centerY(s[1])) return t;
        }
        return null;
    }

    private static double centerX(int col) { return col * GameConstants.TILE + GameConstants.TILE / 2.0; }
    private static double centerY(int row) { return row * GameConstants.TILE + GameConstants.TILE / 2.0; }

    // ------------------------------------------------------------ ข้อมูลให้ UI

    /**
     * ด่านที่กำลังเล่น
     *
     * @return ด่าน
     */
    public Stage getStage() { return stage; }
    /**
     * แผนที่ของด่าน
     *
     * @return แผนที่
     */
    public StageMap getMap() { return map; }
    /**
     * โลกของเกม
     *
     * @return โลกของเกม
     */
    public GameWorld getWorld() { return world; }
    /**
     * ตัวควบคุมรอบ (wave)
     *
     * @return ตัวควบคุมรอบ
     */
    public WaveManager getWaves() { return waves; }
    /**
     * ผู้เล่น
     *
     * @return ผู้เล่น
     */
    public Player getPlayer() { return world.getPlayer(); }
    /**
     * สถานะของเกม
     *
     * @return สถานะปัจจุบัน
     */
    public State getState() { return state; }
}
