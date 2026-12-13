package td.game;

/**
 * ให้ดาวตามหัวใจ (ชีวิตฐาน) ที่เหลือตอนชนะด่าน
 * <pre>
 *   15 - 20 หัวใจ = 3 ดาว
 *   10 - 14 หัวใจ = 2 ดาว
 *    1 -  9 หัวใจ = 1 ดาว
 * </pre>
 */
public final class StarRating {

    /** จำนวนดาวสูงสุดต่อด่าน */
    public static final int MAX_STARS = 3;
    /** ชีวิตที่เหลือขั้นต่ำเพื่อได้ 3 ดาว */
    public static final int THREE_STAR_MIN_LIVES = 15;
    /** ชีวิตที่เหลือขั้นต่ำเพื่อได้ 2 ดาว */
    public static final int TWO_STAR_MIN_LIVES = 10;

    private StarRating() {}

    /**
     * จำนวนดาว (0 = ไม่เหลือหัวใจเลย คือแพ้)
     *
     * @param livesLeft ชีวิตที่เหลือตอนจบด่าน
     * @return จำนวนดาว (0 ถึง 3)
     */
    public static int starsFor(int livesLeft) {
        if (livesLeft >= THREE_STAR_MIN_LIVES) return 3;
        if (livesLeft >= TWO_STAR_MIN_LIVES) return 2;
        if (livesLeft >= 1) return 1;
        return 0;
    }
}
