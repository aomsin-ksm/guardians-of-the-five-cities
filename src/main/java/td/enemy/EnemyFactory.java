package td.enemy;

import td.core.GameBalance;
import td.core.PathTrack;
import wave.EnemyStats;
import wave.EnemyType;
import wave.Stage;

/** สร้างศัตรูจาก "บทบาท" ที่ WaveManager ส่งมา + ด่าน + รอบ จุดเดียวที่รู้ว่าด่านไหนใช้คลาสอะไร */
public final class EnemyFactory {

    private EnemyFactory() {}

    /**
     * สร้างศัตรูตามบทบาทและด่าน
     *
     * @param type บทบาทของศัตรู
     * @param stage ด่านที่เล่น
     * @param track ทางเดิน
     * @return ศัตรูที่สร้างแล้ว
     */
    public static Enemy create(EnemyType type, Stage stage, PathTrack track) {
        String name = stage.nameFor(type);
        String asset = stage.assetOf(type);
        EnemyStats stats = GameBalance.apply(stage.statsFor(type), stage);
        return switch (type) {
            case NORMAL, FAST -> new BasicEnemy(name, asset, stats, track);
            case BOSS -> new Boss(name, asset, stats, track);
            case SPECIAL -> switch (stage) {
                case FIRE -> new Ifrit(name, asset, stats, track);
                case WIND -> new ShieldBearer(name, asset, stats, track);
                case ICE -> new IceGolem(name, asset, stats, track);
                case POISON -> new Orc(name, asset, stats, track);
                case DARK -> new AshMonk(name, asset, stats, track);
            };
        };
    }
}
