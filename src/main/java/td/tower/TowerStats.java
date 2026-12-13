package td.tower;

/**
 * ค่าของป้อม ตรงกับกล่องข้อมูลในหน้าเกม
 *
 * @param name        ชื่อป้อม
 * @param price       ราคาซื้อ
 * @param damage      ดาเมจต่อครั้ง
 * @param cooldown    ยิงทุกกี่วินาที
 * @param range       ระยะ (ช่อง)
 * @param description คำอธิบายสั้น
 */
public record TowerStats(String name, int price, double damage, double cooldown,
                         double range, String description) {}
