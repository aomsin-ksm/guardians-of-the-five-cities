package td.enemy;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import td.core.Damageable;
import td.core.DamageType;
import td.core.HitKind;
import td.core.GameEvent;
import td.core.GameConstants;
import td.core.GameObject;
import td.core.GameWorld;
import td.core.PathTrack;
import td.effect.StatusEffect;
import wave.EnemyStats;

/**
 * แม่ของศัตรูทุกชนิด
 *
 * <p>ส่วนที่ลูกปรับพฤติกรรมได้ (polymorphism): {@link #modifyDamage}, {@link #preventDeath},
 * {@link #movementMultiplier}, {@link #isInvulnerable}, {@link #isImmuneTo},
 * {@link #onDeath}, {@link #onUpdate}, {@link #isBoss}
 * ส่วนที่ปิดไม่ให้แก้ (final): {@link #update} เพื่อให้ลำดับการทำงานในแต่ละเฟรมเหมือนกันทุกตัว
 */
public abstract class Enemy extends GameObject implements Damageable {

    private final String name;
    private final String assetId;
    private final EnemyStats stats;
    private GameWorld world;
    private boolean facingLeft;
    private final PathTrack track;
    private final List<StatusEffect> effects = new ArrayList<>();

    private double hp;
    private double progress;          // ระยะที่เดินไปแล้ว (พิกเซล)
    private boolean reachedBase;

    /**
     * สร้างศัตรู
     *
     * @param name ชื่อที่แสดงในเกม
     * @param assetId ชื่อไฟล์ภาพ เช่น {@code "fire/ifrit"}
     * @param stats ค่า HP ความเร็ว เหรียญ และชีวิตที่เสียเมื่อเข้าฐาน
     * @param track ทางเดินที่ศัตรูเดิน
     */
    protected Enemy(String name, String assetId, EnemyStats stats, PathTrack track) {
        super(track.positionAt(0)[0], track.positionAt(0)[1]);
        this.name = name;
        this.assetId = assetId;
        this.stats = stats;
        this.track = track;
        this.hp = stats.hp();
    }

    // ------------------------------------------------------------ วงจรต่อเฟรม

    @Override
    public final void update(double dt) {
        if (isDead() || reachedBase) return;

        for (Iterator<StatusEffect> it = effects.iterator(); it.hasNext(); ) {
            StatusEffect fx = it.next();
            fx.update(this, dt);
            if (fx.isExpired()) it.remove();
        }
        if (isDead()) return;

        onUpdate(dt);
        double before = getX();
        progress += currentSpeed() * GameConstants.TILE * dt;
        if (progress >= track.getLength()) {
            progress = track.getLength();
            reachedBase = true;
        }
        refreshPosition();
        if (getX() < before - 1e-9) facingLeft = true;
        else if (getX() > before + 1e-9) facingLeft = false;
    }

    /**
     * ใช้กับภาพเท่านั้น: ให้มอนที่ logic ตายแล้วเดินต่อตามทาง จนกว่ากระสุนบนจอจะบินมาถึง
     * (ไม่มีผลกับ logic เพราะมอนตัวนี้ถูกเอาออกจากโลกแล้ว)
     *
     * @param dt เวลาที่ผ่านไป (วินาที)
     */
    public void coastAfterDeath(double dt) {
        if (!isDead() || reachedBase) return;
        double before = getX();
        progress = Math.min(track.getLength() - 1, progress + currentSpeed() * GameConstants.TILE * dt);
        refreshPosition();
        if (getX() < before - 1e-9) facingLeft = true;
        else if (getX() > before + 1e-9) facingLeft = false;
    }

    /**
     * ตำแหน่งที่มอนจะไปถึงในอีก {@code seconds} วินาที ถ้าเดินด้วยความเร็วปัจจุบัน
     * (ใช้เล็งกระสุนแบบไม่ติดตามเป้า เช่น ลูกปืนใหญ่)
     *
     * @param seconds เวลาข้างหน้า (วินาที)
     * @return {x, y} บนทางเดิน
     */
    public double[] predictPosition(double seconds) {
        double d = Math.min(track.getLength(), progress + currentSpeed() * GameConstants.TILE * Math.max(0, seconds));
        return track.positionAt(d);
    }

    // ------------------------------------------------------------ จุดที่ลูก override ได้

    /**
     * เรียกก่อนเดินทุกเฟรม (ค่าเริ่มต้น: ไม่ทำอะไร)
     *
     * @param dt เวลาที่ผ่านไป (วินาที)
     */
    protected void onUpdate(double dt) {}

    /**
     * ปรับดาเมจก่อนหัก HP เช่น โล่ลดครึ่งหนึ่ง เกราะหักดาเมจ (ค่าเริ่มต้น: ไม่เปลี่ยน)
     *
     * @param amount ดาเมจที่เข้ามา
     * @param type ชนิดของดาเมจ
     * @param kind ลักษณะการโจมตี
     * @return ดาเมจหลังปรับแล้ว
     */
    protected double modifyDamage(double amount, DamageType type, HitKind kind) { return amount; }

    /**
     * เรียกเมื่อ HP หมด: คืน true ถ้ามีกลไกกันตาย (เช่น อิฟริตฟื้นคืนชีพ) ลูกต้องตั้ง HP ใหม่เอง
     *
     * @return {@code true} ถ้าศัตรูรอดตายจากกลไกพิเศษ
     */
    protected boolean preventDeath() { return false; }

    /**
     * ตัวคูณความเร็วจากความสามารถเฉพาะตัว (เช่น ออร์คเดือด)
     *
     * @return ตัวคูณความเร็ว (1.0 = ปกติ)
     */
    protected double movementMultiplier() { return 1.0; }

    /**
     * ไม่รับดาเมจชั่วคราว (เช่น ขณะอิฟริตฟื้นคืนชีพ)
     *
     * @return {@code true} ถ้าตอนนี้ไม่รับดาเมจ
     */
    protected boolean isInvulnerable() { return false; }

    /**
     * ภูมิต้านทานสถานะ เช่น หมาป่าหิมะไม่ติด "slow" (ค่าเริ่มต้น: ติดได้ทุกอย่าง)
     *
     * @param effectName ชื่อสถานะ เช่น {@code "slow"}
     * @return {@code true} ถ้าสถานะนั้นไม่ติด
     */
    public boolean isImmuneTo(String effectName) { return false; }

    /**
     * เรียกตอนตาย เช่น เมือกพิษแตกตัว (ค่าเริ่มต้น: ไม่ทำอะไร)
     *
     * @param world โลกของเกม
     */
    public void onDeath(GameWorld world) {}

    /**
     * ศัตรูตัวนี้เป็นบอสหรือไม่
     *
     * @return {@code true} ถ้าเป็นบอส
     */
    public boolean isBoss() { return false; }

    // ------------------------------------------------------------ ดาเมจและสถานะ

    @Override
    public void takeDamage(double amount, DamageType type, HitKind kind) {
        if (isDead() || amount <= 0 || isInvulnerable()) return;
        double adjusted = modifyDamage(amount, type, kind);
        if (adjusted <= 0) return;
        double multiplier = 1.0;
        for (StatusEffect fx : effects) multiplier *= fx.damageTakenMultiplier();
        hp = Math.max(0, hp - adjusted * multiplier);
        if (hp <= 0 && preventDeath()) return;
    }

    /**
     * ฟื้น HP (ไม่เกินสูงสุด)
     *
     * @param amount HP ที่ฟื้น
     */
    public void heal(double amount) { hp = Math.min(stats.hp(), hp + amount); }

    /** ล้างสถานะทั้งหมด (พระ Ash Monk ใช้) */
    public void clearEffects() { effects.clear(); }

    /**
     * ตั้ง HP โดยตรง (ใช้ตอนฟื้นคืนชีพ)
     *
     * @param value HP ใหม่
     */
    protected void setHp(double value) { hp = Math.max(0, Math.min(stats.hp(), value)); }

    /**
     * ติดสถานะให้ศัตรู ถ้ามีสถานะชนิดเดียวกันอยู่แล้วจะรวม (merge) กัน และถ้าศัตรูตัวนี้ต้านสถานะนั้นจะไม่ติด
     *
     * @param incoming สถานะที่จะติด
     */
    public void addEffect(StatusEffect incoming) {
        if (isImmuneTo(incoming.getName())) return;
        for (StatusEffect fx : effects) {
            if (fx.getName().equals(incoming.getName())) {
                fx.merge(incoming);
                return;
            }
        }
        effects.add(incoming);
    }

    /**
     * มีสถานะชนิดนี้อยู่หรือไม่
     *
     * @param effectName ชื่อสถานะ
     * @return {@code true} ถ้าติดอยู่
     */
    public boolean hasEffect(String effectName) { return getEffect(effectName) != null; }

    /**
     * สถานะชนิดนี้ที่ติดอยู่
     *
     * @param effectName ชื่อสถานะ
     * @return สถานะนั้น หรือ {@code null} ถ้าไม่ได้ติด
     */
    public StatusEffect getEffect(String effectName) {
        for (StatusEffect fx : effects) {
            if (fx.getName().equals(effectName)) return fx;
        }
        return null;
    }

    // ------------------------------------------------------------ ข้อมูลให้ HUD และเกม

    /**
     * ความเร็วตอนนี้ รวมความสามารถเฉพาะตัวและสถานะที่ติดอยู่
     *
     * @return ความเร็ว (ช่องต่อวินาที)
     */
    public double currentSpeed() {
        double speed = stats.speed() * movementMultiplier();
        for (StatusEffect fx : effects) speed *= fx.speedMultiplier();
        return speed;
    }

    /**
     * เหรียญที่ได้เมื่อฆ่าศัตรูตัวนี้ รวมตัวคูณจากสถานะ (เช่น สาป)
     *
     * @return เหรียญ
     */
    public int getReward() {
        double multiplier = 1.0;
        for (StatusEffect fx : effects) multiplier *= fx.rewardMultiplier();
        return (int) Math.round(stats.reward() * multiplier);
    }

    /**
     * ชีวิตของฐานที่เสียถ้าศัตรูตัวนี้เดินถึงฐาน
     *
     * @return จำนวนชีวิต
     */
    public int getLivesCost() { return stats.lives(); }
    /**
     * ชื่อศัตรู
     *
     * @return ชื่อที่แสดงในเกม
     */
    public String getName() { return name; }
    /**
     * ชื่อไฟล์ภาพ เช่น "fire/ifrit"
     *
     * @return ชื่อไฟล์ภาพ
     */
    public String getAssetId() { return assetId; }
    /**
     * กำลังหันหน้าไปทางซ้ายหรือไม่ (ใช้พลิกภาพ)
     *
     * @return {@code true} ถ้าหันซ้าย
     */
    public boolean isFacingLeft() { return facingLeft; }
    /**
     * HP ปัจจุบัน
     *
     * @return HP
     */
    public double getHp() { return hp; }
    /**
     * HP สูงสุด
     *
     * @return HP สูงสุด
     */
    public double getMaxHp() { return stats.hp(); }
    /**
     * ระยะที่เดินไปแล้วบนทางเดิน
     *
     * @return ระยะ (พิกเซล)
     */
    public double getProgress() { return progress; }
    /**
     * ถึงฐานแล้วหรือยัง
     *
     * @return {@code true} ถ้าเดินถึงปลายทาง
     */
    public boolean hasReachedBase() { return reachedBase; }
    @Override public boolean isDead() { return hp <= 0; }
    @Override public String getSpriteKey() { return "enemy_" + assetId; }

    // ------------------------------------------------------------ สำหรับคลาสลูกและแพ็กเกจเดียวกัน

    /**
     * ทางเดินที่ศัตรูใช้
     *
     * @return ทางเดิน
     */
    protected PathTrack getTrack() { return track; }

    /**
     * GameWorld เรียกตอนศัตรูเข้าฉาก
     *
     * @param world โลกที่ศัตรูอยู่
     */
    public void setWorld(GameWorld world) { this.world = world; }

    /**
     * โลกที่ศัตรูอยู่
     *
     * @return โลกของเกม หรือ {@code null} ถ้ายังไม่เข้าฉาก
     */
    protected GameWorld getWorld() { return world; }

    /**
     * ส่งเหตุการณ์ให้ GUI (ไม่ทำอะไรถ้ายังไม่อยู่ในโลก)
     *
     * @param kind ชนิดเหตุการณ์
     */
    protected void emit(GameEvent.Kind kind) {
        if (world != null) world.emit(new GameEvent(kind, this, getX(), getY(), null));
    }

    /**
     * ตั้งระยะที่เดินไปแล้ว (ใช้ตอนศัตรูถูกวางตำแหน่งใหม่)
     *
     * @param distance ระยะบนทางเดิน (พิกเซล)
     */
    protected void setProgress(double distance) {
        this.progress = Math.max(0, distance);
        refreshPosition();
    }

    private void refreshPosition() {
        double[] p = track.positionAt(progress);
        setPosition(p[0], p[1]);
    }
}
