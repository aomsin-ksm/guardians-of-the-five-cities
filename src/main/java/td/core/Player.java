package td.core;

/** เงินและหัวใจของผู้เล่น (ส่วนบน HUD ของหน้าเกม) */
public class Player {

    private int coins;
    private int lives;
    private final int maxLives;

    /**
     * สร้างผู้เล่น
     *
     * @param coins เหรียญเริ่มต้น
     * @param lives ชีวิตของฐานตอนเริ่ม (ใช้เป็นค่าสูงสุดด้วย)
     */
    public Player(int coins, int lives) {
        this.coins = coins;
        this.lives = lives;
        this.maxLives = lives;
    }

    /**
     * เงินพอจ่ายหรือไม่
     *
     * @param cost ราคาที่ต้องจ่าย
     * @return {@code true} ถ้ามีเหรียญไม่น้อยกว่าราคา
     */
    public boolean canAfford(int cost) { return coins >= cost; }

    /**
     * หักเงิน คืน false ถ้าเงินไม่พอ (ไม่หักอะไรเลย)
     *
     * @param cost ราคาที่ต้องจ่าย
     * @return {@code true} ถ้าจ่ายสำเร็จ
     */
    public boolean spend(int cost) {
        if (cost < 0 || !canAfford(cost)) return false;
        coins -= cost;
        return true;
    }

    /**
     * รับเหรียญ ค่าติดลบหรือศูนย์จะถูกเมิน
     *
     * @param amount จำนวนเหรียญที่ได้
     */
    public void earn(int amount) {
        if (amount > 0) coins += amount;
    }

    /**
     * เสียชีวิตของฐาน ชีวิตไม่ต่ำกว่า 0
     *
     * @param amount จำนวนชีวิตที่เสีย
     */
    public void loseLives(int amount) {
        if (amount > 0) lives = Math.max(0, lives - amount);
    }

    /**
     * แพ้แล้วหรือยัง
     *
     * @return {@code true} ถ้าชีวิตหมด
     */
    public boolean isDefeated() { return lives <= 0; }

    /**
     * เหรียญที่มีอยู่
     *
     * @return จำนวนเหรียญ
     */
    public int getCoins() { return coins; }
    /**
     * ชีวิตที่เหลือ
     *
     * @return จำนวนชีวิต
     */
    public int getLives() { return lives; }
    /**
     * ชีวิตตอนเริ่ม
     *
     * @return จำนวนชีวิตสูงสุด
     */
    public int getMaxLives() { return maxLives; }
}
