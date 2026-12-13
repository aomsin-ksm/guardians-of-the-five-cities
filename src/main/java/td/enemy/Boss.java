package td.enemy;

import td.core.PathTrack;
import wave.EnemyStats;

/** บอสท้ายด่าน (รอบที่ 10) */
public class Boss extends Enemy {

    /**
     * สร้างศัตรู
     *
     * @param name ชื่อที่แสดงในเกม
     * @param assetId ชื่อไฟล์ภาพ เช่น {@code "fire/ifrit"}
     * @param stats ค่า HP ความเร็ว เหรียญ และชีวิตที่เสียเมื่อเข้าฐาน
     * @param track ทางเดินที่ศัตรูเดิน
     */
    public Boss(String name, String assetId, EnemyStats stats, PathTrack track) {
        super(name, assetId, stats, track);
    }

    @Override public boolean isBoss() { return true; }
}
