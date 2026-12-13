package wave;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ควบคุมจังหวะ 10 รอบ ไม่ผูกกับ GUI (ทดสอบด้วย JUnit ได้)
 *
 * <pre>
 *   WAITING  --startNextWave() หรือนับถอยหลังครบ--> SPAWNING
 *   SPAWNING --ปล่อยครบทุกตัว--> CLEARING
 *   CLEARING --ไม่เหลือศัตรู--> WAITING (รอบถัดไป) หรือ FINISHED (หลังรอบที่ 10)
 * </pre>
 *
 * การใช้งานใน game loop:
 * <pre>
 *   for (EnemyType type : waves.update(dt, enemies.size())) {
 *       enemies.add(createEnemy(type, stage));
 *   }
 * </pre>
 * ต้องเพิ่มศัตรูที่ได้ลงในรายการก่อนเรียก update ครั้งถัดไป และ aliveEnemies
 * ต้องนับทุกตัวที่ยังอยู่ รวมตัวที่บอสเรียกหรือแตกออกมา ไม่อย่างนั้นรอบจะจบเร็วเกินไป
 */
public class WaveManager {

    /** สถานะของตัวควบคุมรอบ: WAITING = รอเริ่มรอบ, SPAWNING = กำลังปล่อยศัตรู, CLEARING = ปล่อยครบแล้วและรอให้ฆ่าศัตรูหมด, FINISHED = จบครบทุกรอบ */
    public enum State {
        /** รอเริ่มรอบ (ผู้เล่นกดเริ่มเอง หรือรอนับถอยหลัง) */
        WAITING,
        /** กำลังปล่อยศัตรูของรอบนี้ทีละตัว */
        SPAWNING,
        /** ปล่อยครบแล้ว รอให้ศัตรูทั้งหมดถูกฆ่าหรือถึงฐาน */
        CLEARING,
        /** จบครบทุกรอบแล้ว */
        FINISHED
    }

    /** เวลานับถอยหลังก่อนรอบถัดไปเริ่มเอง (วินาที) รอบที่ 1 รอให้ผู้เล่นกดเริ่ม */
    public static final double PREPARE_TIME = 10.0;

    /** สร้างตัวควบคุมรอบที่ยังไม่เริ่ม */
    public WaveManager() { }

    private State state = State.WAITING;
    private int wave = 0;                       // 0 = ยังไม่เริ่ม, 1..10 = รอบปัจจุบัน/ล่าสุด
    private double prepareTimer = PREPARE_TIME;

    private List<WaveTemplate.SpawnEvent> timeline = List.of();
    private int nextEvent = 0;
    private double waveClock = 0;

    /**
     * เริ่มรอบถัดไปทันที (ปุ่ม Start Wave) คืน false ถ้าตอนนี้เริ่มไม่ได้
     *
     * @return {@code true} ถ้าเริ่มรอบถัดไปได้
     */
    public boolean startNextWave() {
        if (state != State.WAITING || wave >= WaveTemplate.WAVE_COUNT) return false;
        wave++;
        timeline = WaveTemplate.timelineOf(wave);
        nextEvent = 0;
        waveClock = 0;
        state = State.SPAWNING;
        return true;
    }

    /**
     * เรียกทุกเฟรม
     *
     * @param dt           เวลาจากเฟรมก่อน (วินาที)
     * @param aliveEnemies จำนวนศัตรูที่ยังอยู่ในเกม
     * @return บทบาทของศัตรูที่ต้องสร้างในเฟรมนี้ (อาจว่าง)
     */
    public List<EnemyType> update(double dt, int aliveEnemies) {
        List<EnemyType> spawned = new ArrayList<>();

        // หลังจบรอบที่ 1 รอบถัดไปเริ่มเองเมื่อนับถอยหลังครบ
        if (state == State.WAITING && wave > 0) {
            prepareTimer -= dt;
            if (prepareTimer <= 0) startNextWave();
        }

        if (state == State.SPAWNING) {
            waveClock += dt;
            while (nextEvent < timeline.size() && timeline.get(nextEvent).time() <= waveClock) {
                spawned.add(timeline.get(nextEvent).type());
                nextEvent++;
            }
            if (nextEvent >= timeline.size()) state = State.CLEARING;
            return spawned;     // ยังไม่ตัดสินจบรอบในเฟรมที่เพิ่งปล่อยตัวสุดท้าย
        }

        if (state == State.CLEARING && aliveEnemies == 0) {
            if (wave == WaveTemplate.WAVE_COUNT) {
                state = State.FINISHED;
            } else {
                state = State.WAITING;
                prepareTimer = PREPARE_TIME;
            }
        }
        return spawned;
    }

    // ---------------------------------------------------------------- ข้อมูลให้ UI

    /**
     * สถานะปัจจุบันของตัวควบคุมรอบ
     *
     * @return สถานะปัจจุบัน
     */
    public State getState() { return state; }

    /**
     * รอบปัจจุบัน (หรือรอบล่าสุดที่เล่น) 0 ถ้ายังไม่เริ่ม
     *
     * @return หมายเลขรอบ (0 ถึง 10)
     */
    public int getWave() { return wave; }

    /**
     * ชนะครบทุกรอบแล้วหรือไม่
     *
     * @return {@code true} ถ้าจบครบทุกรอบ
     */
    public boolean isFinished() { return state == State.FINISHED; }

    /**
     * กำลังเล่นรอบสุดท้าย (รอบบอส)
     *
     * @return {@code true} ถ้ากำลังเล่นรอบบอส
     */
    public boolean isBossWave() {
        return wave == WaveTemplate.WAVE_COUNT && state != State.WAITING && state != State.FINISHED;
    }

    /**
     * วินาทีที่เหลือก่อนรอบถัดไปเริ่มเอง (ใช้เมื่อ state == WAITING และ wave > 0)
     *
     * @return เวลาที่เหลือ (วินาที)
     */
    public double getSecondsUntilNextWave() { return Math.max(0, prepareTimer); }

    /**
     * ตัวอย่างศัตรูของรอบถัดไป (ว่างถ้าไม่มีรอบถัดไป)
     *
     * @return จำนวนศัตรูของแต่ละบทบาทในรอบถัดไป
     */
    public Map<EnemyType, Integer> previewNextWave() {
        int next = wave + 1;
        return next > WaveTemplate.WAVE_COUNT ? Map.of() : WaveTemplate.countsOf(next);
    }

    /**
     * รอบถัดไปเป็นรอบบอสหรือไม่
     *
     * @return {@code true} ถ้ารอบถัดไปคือรอบสุดท้าย
     */
    public boolean isNextWaveBoss() {
        return wave + 1 == WaveTemplate.WAVE_COUNT;
    }
}
