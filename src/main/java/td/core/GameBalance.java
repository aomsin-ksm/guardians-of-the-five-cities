package td.core;

import wave.EnemyStats;
import wave.Stage;

/**
 * ตัวปรับความยากของเกม แก้ตัวเลขที่นี่ที่เดียว
 */
public final class GameBalance {

    /** เหรียญที่ผู้เล่นมีตอนเริ่มด่าน */
    public static final int START_COINS = 200;
    /** ตัวคูณเหรียญที่ได้เมื่อฆ่าศัตรู สามารถปรับตัวเลขนี้เพื่อให้เกมง่ายหรือยากขึ้น */
    public static final double GOLD_SCALE = 2.0;

    private GameBalance() {}

    /**
     * ใช้ตัวคูณเหรียญกับค่าของมอนสเตอร์ HP และความเร็วคงเดิม
     *
     * @param base ค่าพื้นฐานของศัตรู
     * @param stage ด่านที่ศัตรูอยู่
     * @return ค่าศัตรูที่คูณเหรียญแล้ว
     */
    public static EnemyStats apply(EnemyStats base, Stage stage) {
        return new EnemyStats(base.hp(), base.speed(), (int) Math.round(base.reward() * GOLD_SCALE), base.lives());
    }
}
