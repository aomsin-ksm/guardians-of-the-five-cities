package wave;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * ตารางศัตรู 10 รอบ ใช้ร่วมกันทุกด่าน บอกว่าแต่ละรอบต้องปล่อยศัตรูบทบาทไหนกี่ตัว และปล่อยห่างกันกี่วินาที
 *
 * <p>ตารางเขียนด้วยบทบาท (NORMAL, FAST, SPECIAL, BOSS) ส่วนศัตรูจริงของแต่ละด่านมาจาก {@link Stage} ในแต่ละรอบศัตรูออกต่อเนื่องตามลำดับ Normal, Fast, Special, Boss
 * <p>กติกา: BOSS ออกเฉพาะรอบสุดท้ายหนึ่งตัว และเป็นตัวสุดท้ายที่ปล่อย ตรวจอัตโนมัติด้วยเมธอด {@code validate()} ตอนโหลดคลาส
 */
public final class WaveTemplate {

    /** จำนวนรอบทั้งหมดของหนึ่งด่าน */
    public static final int WAVE_COUNT = 10;

    /** ระยะห่างการเกิดของศัตรูในแต่ละรอบ (วินาที) HP และความเร็วของมอนสเตอร์คงที่ ไม่ขึ้นกับรอบ */
    private static final double[] GAPS = {1.0, 0.9, 0.9, 0.8, 0.8, 0.75, 0.7, 0.7, 0.6, 0.6};

    /**
     * ระยะห่างระหว่างการปล่อยศัตรูแต่ละตัวในรอบที่ระบุ
     *
     * @param wave หมายเลขรอบ (1 ถึง 10)
     * @return ระยะห่าง (วินาที)
     */
    public static double gapOf(int wave) { spec(wave); return GAPS[wave - 1]; }

    /**
     * เหตุการณ์ปล่อยศัตรูหนึ่งตัว
     *
     * @param time เวลาที่ปล่อย นับจากเริ่มรอบ (วินาที)
     * @param type บทบาทของศัตรูที่ปล่อย
     */
    public record SpawnEvent(double time, EnemyType type) {}

    /** จำนวนศัตรูแต่ละบทบาทของหนึ่งรอบ */
    private record Spec(int normal, int fast, int special, int boss) {}

    // ---- ตารางรอบ (แก้ตัวเลขตรงนี้ที่เดียว) ----
    private static final List<Spec> WAVES = List.of(
            new Spec(8, 0, 0, 0),     // 1
            new Spec(10, 0, 0, 0),    // 2
            new Spec(8, 4, 0, 0),     // 3
            new Spec(10, 6, 0, 0),    // 4
            new Spec(8, 4, 2, 0),     // 5
            new Spec(12, 6, 2, 0),   // 6
            new Spec(10, 8, 3, 0),    // 7
            new Spec(14, 8, 4, 0),    // 8
            new Spec(16, 10, 5, 0),   // 9
            new Spec(10, 6, 3, 1)     // 10 (มีบอส)
    );

    static {
        validate();
    }

    private WaveTemplate() {}

    private static Spec spec(int wave) {
        if (wave < 1 || wave > WAVE_COUNT) {
            throw new IllegalArgumentException("wave must be 1.." + WAVE_COUNT + " but was " + wave);
        }
        return WAVES.get(wave - 1);
    }

    /**
     * ไทม์ไลน์การปล่อยศัตรูของรอบ เรียงตามเวลา
     *
     * @param wave หมายเลขรอบ (1 ถึง 10)
     * @return รายการเวลาปล่อยศัตรู เรียงตามเวลา
     */
    public static List<SpawnEvent> timelineOf(int wave) {
        Spec s = spec(wave);
        List<SpawnEvent> events = new ArrayList<>();
        int i = 0;
        for (EnemyType type : EnemyType.values()) {
            int n = countOf(s, type);
            for (int k = 0; k < n; k++) events.add(new SpawnEvent((i++) * gapOf(wave), type));
        }
        return events;
    }

    private static int countOf(Spec s, EnemyType type) {
        return switch (type) {
            case NORMAL -> s.normal();
            case FAST -> s.fast();
            case SPECIAL -> s.special();
            case BOSS -> s.boss();
        };
    }

    /**
     * จำนวนศัตรูแต่ละบทบาทในรอบ
     *
     * @param wave หมายเลขรอบ (1 ถึง 10)
     * @return จำนวนศัตรูของแต่ละบทบาท
     */
    public static Map<EnemyType, Integer> countsOf(int wave) {
        Spec s = spec(wave);
        Map<EnemyType, Integer> counts = new EnumMap<>(EnemyType.class);
        for (EnemyType t : EnemyType.values()) {
            if (countOf(s, t) > 0) counts.put(t, countOf(s, t));
        }
        return counts;
    }

    /**
     * จำนวนศัตรูรวมทุกบทบาทในรอบที่ระบุ
     *
     * @param wave หมายเลขรอบ (1 ถึง 10)
     * @return จำนวนศัตรูทั้งหมดของรอบนั้น
     */
    public static int totalOf(int wave) {
        int total = 0;
        for (int n : countsOf(wave).values()) total += n;
        return total;
    }

    /**
     * เงินรวมที่ได้ถ้าฆ่าศัตรูครบทั้งรอบในด่านนั้น
     *
     * @param wave หมายเลขรอบ (1 ถึง 10)
     * @param stage ด่านที่เล่น
     * @return เหรียญรวม
     */
    public static int goldOf(int wave, Stage stage) {
        int sum = 0;
        for (Map.Entry<EnemyType, Integer> e : countsOf(wave).entrySet()) {
            sum += e.getValue() * stage.statsFor(e.getKey()).reward();
        }
        return sum;
    }

    // ---------------------------------------------------------------- ตรวจกติกา

    /** บอสต้องมีเฉพาะรอบสุดท้าย 1 ตัว และเป็นตัวสุดท้ายที่ออก */
    static void validate() {
        if (WAVES.size() != WAVE_COUNT) {
            throw new IllegalStateException("need " + WAVE_COUNT + " waves but found " + WAVES.size());
        }
        for (int w = 1; w <= WAVE_COUNT; w++) {
            int bosses = countsOf(w).getOrDefault(EnemyType.BOSS, 0);
            if (w < WAVE_COUNT && bosses != 0) {
                throw new IllegalStateException("wave " + w + " has a boss (boss only in the last wave)");
            }
            if (w == WAVE_COUNT && bosses != 1) {
                throw new IllegalStateException("last wave needs exactly 1 boss but has " + bosses);
            }
        }
        List<SpawnEvent> last = timelineOf(WAVE_COUNT);
        if (last.get(last.size() - 1).type() != EnemyType.BOSS) {
            throw new IllegalStateException("boss must spawn last in the final wave");
        }
    }
}
