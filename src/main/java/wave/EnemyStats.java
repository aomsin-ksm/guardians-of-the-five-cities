package wave;

/**
 * ค่าของศัตรูหนึ่งชนิด
 *
 * @param hp     พลังชีวิต
 * @param speed  ความเร็ว (ช่องต่อวินาที)
 * @param reward เงินที่ได้เมื่อฆ่า
 * @param lives  หัวใจที่เสียเมื่อศัตรูเข้าถึงฐาน
 */
public record EnemyStats(double hp, double speed, int reward, int lives) {}
