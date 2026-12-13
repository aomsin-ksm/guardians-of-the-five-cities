/**
 * ศัตรู: คลาสแม่ {@link td.enemy.Enemy} และศัตรูแต่ละชนิด
 *
 * <p>{@link td.enemy.BasicEnemy} ไม่มีความสามารถพิเศษ {@link td.enemy.Boss} คือบอสท้ายด่าน
 * ส่วนศัตรูพิเศษประจำด่านแต่ละตัวมีความสามารถเฉพาะตัว (เช่น {@link td.enemy.Ifrit} ฟื้นคืนชีพ {@link td.enemy.ShieldBearer} มีโล่)
 * โดย override เมธอดของ Enemy ({@code modifyDamage}, {@code preventDeath} ฯลฯ) นี่คือ polymorphism ของเกม
 * {@link td.enemy.EnemyFactory} เลือกว่าจะสร้างศัตรูคลาสใดตามบทบาทและด่าน
 */
package td.enemy;
