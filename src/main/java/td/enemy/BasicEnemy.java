package td.enemy;

import td.core.PathTrack;
import wave.EnemyStats;

/** ศัตรูไม่มีความสามารถพิเศษ: Normal และ Fast ของทุกด่าน (ต่างกันที่ค่า EnemyStats) */
public class BasicEnemy extends Enemy {

    /**
     * สร้างศัตรู
     *
     * @param name ชื่อที่แสดงในเกม
     * @param assetId ชื่อไฟล์ภาพ เช่น {@code "fire/ifrit"}
     * @param stats ค่า HP ความเร็ว เหรียญ และชีวิตที่เสียเมื่อเข้าฐาน
     * @param track ทางเดินที่ศัตรูเดิน
     */
    public BasicEnemy(String name, String assetId, EnemyStats stats, PathTrack track) {
        super(name, assetId, stats, track);
    }
}
