# Guardians of the Five Cities

เกม Tower Defense (JavaFX) วิชา 2110215 Project — ป้องกันปราสาท 5 เมือง เมืองละ 10 เวฟ บอสออกเวฟสุดท้าย

## รันเกม
- รัน: ปุ่ม `application > run` ใน Gradle (`./gradlew run`)  |  เทสต์: `./gradlew test`  |  jar: `./gradlew jar` แล้ว `java -jar build/libs/guardians-of-the-five-cities-1.0.jar` (jar ให้ระบบอื่น: `./gradlew jar -PjfxPlatform=win`)
- Maven: `mvn javafx:run`, `mvn test`, `mvn package`
- ไฟล์หลัก: `src/main/java/ui/Main.java` (jar ใช้ `ui.Launcher`)

## โครงโฟลเดอร์
- `src/main/java/` โค้ด: `wave` (ด่าน เวฟ สถิติมอนสเตอร์) · `td.core` · `td.enemy` · `td.tower` · `td.effect` · `td.map` · `td.game` (logic ไม่พึ่ง JavaFX ทดสอบด้วย JUnit ได้) · `ui` (JavaFX)
- `src/test/java/` JUnit 5
- `src/main/resources/` รูปและเสียงทั้งหมด แยกโฟลเดอร์ตาม ZIP ของเพื่อน: `enemies/ maps/ towers/ ui/ sounds/`
  - `ui/medieval/backgrounds/main_menu_bg.png` พื้นหลังหน้า Main (มีชื่อเกมในรูป)
  - เครดิตเสียง `sounds/CREDITS.md` และสัญญาอนุญาตฟอนต์ `ui/fonts/OFL_*.txt` ต้องแจกไปกับเกม

## กติกาเกม
- หน้าจอ 1024 x 814: แถบบน 44 + แมพ 640 (16 x 10 ช่อง แถวบนสุดเป็นแถวตกแต่งว่าง) + ร้านค้า 130
- เริ่ม 200 เหรียญ 20 หัวใจ ป้อม 7 แบบ: Archer 50, Cannon 90, Fire 70, Wind 100, Ice 75, Poison 85, Dark 110
- ใช้ได้: Archer + Cannon + ป้อมของด่านที่ผ่านแล้ว + ป้อมของด่านปัจจุบัน ขายได้ 60%
- ชื่อ/ความสามารถ/จำนวนมอนต่อเวฟ/เหรียญมาจาก `monster_stats.xlsx` ส่วน HP และความเร็วใช้ค่าคงที่เท่ากันทุกด่านทุกเวฟ (ทหาร 40 HP, นักวิ่ง 25 HP, มอนพิเศษ/บอสกำหนดใน `wave/Stage.java`)

## ความสามารถมอนสเตอร์พิเศษ
Ifrit ฟื้นคืนชีพครั้งเดียว 30% HP · Skeleton Shieldbearer โล่ลดดาเมจเป้าเดี่ยวครึ่งหนึ่งจนโดน 6 ครั้ง ·
Ice Golem เกราะ -4 ต่อครั้ง โดนไฟเกราะแตก 3 วิ · Orc ไม่ติดสโลว์ HP < 50% เร็วขึ้น 30% ·
Ash Monk ทุก 4 วิ ล้างสถานะ + ฮีลรอบตัว (ตัวเอง 10% ตัวอื่น 5%)
- ความยาก: เหรียญเริ่มต้น 200 และตัวคูณเหรียญที่ได้ ตั้งใน src/main/java/td/core/GameBalance.java ส่วน HP/ความเร็วแก้ใน wave/Stage.java

- ดาวประจำด่าน (ตามหัวใจที่เหลือตอนชนะ): 1-9 หัวใจ = 1 ดาว, 10-14 = 2 ดาว, 15-20 = 3 ดาว (td/game/StarRating.java) เก็บค่าดีที่สุดของแต่ละด่านเฉพาะรอบที่เปิดเกมอยู่ แสดงในหน้าชนะและหน้าเลือกด่าน
- ความคืบหน้า (ด่านที่ผ่าน ป้อมที่ปลดล็อก ดาว) ไม่ถูกบันทึกลงเครื่อง: ปิดเกมแล้วเปิดใหม่ต้องเริ่มจากด่านแรกเสมอ
