# UI Kit v3 (ธีม medieval ทุกหน้า, ไม่มีพื้นไม้)

ทุกไฟล์เป็น PNG พื้นหลังใส สไตล์พิกเซลเดียวกับป้อมและแมพ ภาพตัวอย่างทุกหน้าอยู่ใน `preview/`

## โครงสร้าง

| โฟลเดอร์ | มีอะไร |
|---|---|
| `fonts/` | Jersey 10, Pixelify Sans TD (Pixelify Sans ที่แก้เลข 2 และ 5 ให้อ่านง่าย), Silkscreen (ใช้ฟรีตามสัญญาอนุญาต OFL ใส่ไฟล์ `OFL_*.txt` ไปด้วยตอนแจกเกม) |
| `icons/32`, `icons/64` | ไอคอน 40 แบบ (`shop` = แผงร้านค้าหลังคาลาย, `shop_chest` = หีบสมบัติ ใช้แทนกันได้) (เหรียญ หัวใจ pause speed เสียง ดาบ wave บอส กุญแจ ร้านค้า ธาตุ ฯลฯ) |
| `anim/` | เหรียญหมุน 6 เฟรม, หัวใจเต้น 2 เฟรม |
| `bars/` | หลอดเลือดศัตรูและบอส |
| `medieval/` | ชิ้นส่วนธีมใหม่ทั้งหมด (ดูด้านล่าง) |

## ชิ้นส่วนธีม medieval

| ไฟล์ | ใช้กับ | ขนาด / มุม 9-slice |
|---|---|---|
| `hud/hud_bar.png` | แถบบนในเกม พื้นม่วงเข้มขอบทองนูน (แบบเดียวกับ tooltip) | สูง 44 px, มุม 12 |
| `hud/plaque.png` | ป้ายกรอบทองรองไอคอน + ตัวเลข (เงิน หัวใจ wave) และกรอบรูปแมพในการ์ด | มุม 10 (สูงแนะนำ 32) |
| `buttons/btn_<สี>_<สถานะ>.png` | ปุ่มขอบทอง หมุดมุม สี `plum` (ปุ่มทั่วไป) / `teal` (ปุ่มหลัก: Play, Start, Continue, Next Stage, Try Again) / `crimson` (Sell) / `royal` (สำรอง); สถานะ `normal` / `hover` / `pressed` + `btn_disabled.png` | มุม 10 |
| `dialog/dialog_frame.png` | กล่อง Pause / Victory / Defeat กรอบทองสองชั้น ลายทองที่มุม ฝังทับทิม พื้นม่วงเข้ม | มุม 28 |
| `banners/scroll_parchment.png` | ม้วนกระดาษหัวข้อ (Select Stage, Paused, ป้าย wave) ตัวอักษรสีน้ำตาลเข้ม | 480x120, ยืดแนวนอนได้ด้วยมุม 72 |
| `banners/scroll_gold.png` / `scroll_crimson.png` / `scroll_dark.png` | หัวข้อ Victory / Defeat / สำรอง | เหมือนข้างบน |
| `banners/pennant_boss.png` | ธงผ้าแดงห้อย สำหรับประกาศ Boss Wave | 336x248 |
| `crests/crest_victory.png` | ตราโล่ ดาบไขว้ มงกุฎ ช่อมะกอก (วางเหนือกล่อง Victory) | 144x144 |
| `crests/crest_defeat.png` | โล่ร้าว ดาบหัก หัวกะโหลก (วางเหนือกล่อง Defeat) | 144x144 |
| `crests/wave_emblem.png` / `wave_emblem_boss.png` | เหรียญตราสองข้างป้าย wave / ตรงกลางธงบอส | 72x72 |
| `cards/stage_card_<ธาตุ>.png` (+ `_locked`) | การ์ดเลือกด่าน แผ่นหิน มุมทอง อัญมณีสีธาตุด้านบน | มุม 20 |
| `backgrounds/menu_castle_hall.png` | พื้นหลังหน้าเมนู ผนังหินห้องโถงปราสาท มีคบไฟสองข้าง | 1024x806 |

**สีตัวอักษรที่ใช้ในตัวอย่าง:**

- ทองบนพื้นเข้ม: `#F0D080`
- ครีม: `#ECE2C8`
- น้ำตาลบนกระดาษ: `#3A2210`
- ใส่เงาดำเลื่อน 2 px ใต้ตัวอักษร

## ร้านค้า (`medieval/shop/`)

| ไฟล์ | ใช้กับ | มุม 9-slice |
|---|---|---|
| `shop_bar.png` | แถบร้านค้าด้านล่าง สูง 130 px (ช่องป้อมเว้นจากขอบบน 14 px) | 12 |
| `tooltip.png` | กล่องข้อมูลป้อม | 12 |
| `shop_slot_normal / selected / locked / cant_afford.png` | ช่องป้อม 80x80 วางไอคอนป้อม 64x64 ตรงกลาง (ระยะขอบ 8 px) (`selected` = ขอบทองหนา, `cant_afford` = ขอบแดง, `locked` = ขอบเทา) | ไม่ต้องยืด |

- ปุ่ม Sell ใช้ `btn_crimson_*`
- ขนาดหน้าต่างเกมรวม: แถบบน 44 + แมพ 640 + ร้านค้า 130 = 814 px
- เส้นคั่นในแถบเป็นเส้นสี `#8A6A3A` วาดด้วยโค้ด
- แสงเรืองรอบช่องที่เลือก: สี่เหลี่ยมมุมมนสีทอง alpha 90 เบลอเล็กน้อย หรือจะข้ามไปก็ได้

## ป้ายประกาศ wave

**แบบปกติ:**

- ม้วนกระดาษ `Wave N` กว้าง 460 px กลางจอ ค่อนไปทางบน
- มี `wave_emblem` ซ้ายขวา
- ใต้ม้วนกระดาษเป็น `plaque` บอกศัตรูใน wave นี้

**แบบบอส:**

- `pennant_boss` + `wave_emblem_boss` + ข้อความ `BOSS WAVE`
- ใต้ธงเป็น plaque ชื่อบอส

**แอนิเมชันในโค้ด** (ดู `preview/wave_announce_anim.gif`, 80 ms ต่อเฟรม):

| ช่วง | เฟรม | ทำอะไร |
|---|---|---|
| เข้า | 7 | เลื่อนลง 30 px พร้อมจางเข้า |
| ค้าง | 14 | ประมาณ 1.1 วินาที |
| ออก | 6 | จางออก |

```java
float t = timeSinceWaveStart;                   // วินาที
float alpha = t < 0.5f ? t / 0.5f : (t < 1.6f ? 1f : Math.max(0f, 1f - (t - 1.6f) / 0.5f));
int dy = t < 0.5f ? (int) (-30 * (1 - t / 0.5f)) : 0;
g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
// วาด scroll + emblem + ข้อความที่ y + dy
g2.setComposite(AlphaComposite.SrcOver);
```

**แอนิเมชันป้ายบอส** (ดู `preview/boss_wave_announce_anim.gif`, 80 ms ต่อเฟรม):

| ช่วง | เฟรม | ทำอะไร |
|---|---|---|
| คลี่ธง | 8 | ธงคลี่ลงจากราว (ease-out) วาดเฉพาะส่วนบน `pennant.getSubimage(0, 0, w, h * p)` ตราโผล่เมื่อคลี่เกินครึ่ง |
| กระแทก | 6 | ตัวอักษร BOSS WAVE โผล่ใน 2 เฟรม, จอสั่น ±5 px แล้วค่อยๆ หยุด, ขอบจอแดงวาบแล้วจาง, ป้ายชื่อบอสจางเข้า |
| ค้าง | 18 | ตราเรืองแสงเป็นจังหวะ (sin), ขอบจอแดงอ่อนๆ เต้นตาม |
| ม้วนกลับ | 7 | ธงม้วนขึ้น ตัวอักษรกับป้ายจางออก |

```java
// p = ความคืบหน้า 0..1 ของช่วงคลี่ธง
int h = Math.max(14, (int) (pennant.getHeight() * (1 - (1 - p) * (1 - p))));
g2.drawImage(pennant.getSubimage(0, 0, pennant.getWidth(), h), x, y, null);
// สั่นจอ: g2.translate(shakeX, shakeY) ก่อนวาดทั้งฉาก
// ขอบแดง: วาดสี่เหลี่ยมขอบหนา 6 px ซ้อนกัน 24 ชั้น สี (200,20,30) alpha ลดลงจากขอบเข้าหากลาง
```

## วาด 9-slice ใน Java

```java
static void nine(Graphics2D g, BufferedImage s, int x, int y, int w, int h, int k) {
    int sw = s.getWidth(), sh = s.getHeight();
    int[] sx = {0, k, sw - k, sw}, sy = {0, k, sh - k, sh};
    int[] dx = {x, x + k, x + w - k, x + w}, dy = {y, y + k, y + h - k, y + h};
    for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++)
        g.drawImage(s, dx[i], dy[j], dx[i + 1], dy[j + 1], sx[i], sy[j], sx[i + 1], sy[j + 1], null);
}
```

- ม้วนกระดาษยืดได้เฉพาะแนวนอน ใช้ `k = 72` กับความกว้าง แต่ให้ความสูงคงเดิม (120)

## ฟอนต์

```java
Font jersey = Font.createFont(Font.TRUETYPE_FONT, new File("ui/fonts/Jersey10-Regular.ttf"));
Font title = jersey.deriveFont(60f), hud = jersey.deriveFont(28f);
g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
```

| ฟอนต์ | ใช้กับ | ขนาด |
|---|---|---|
| Jersey 10 | หัวข้อและปุ่ม | 28–64 |
| Jersey 10 | ตัวเลขบนแถบบน | 28 |
| Pixelify Sans | ข้อความทั่วไป | 16–20 |
| Silkscreen | ป้ายตัวเล็ก | 13 |

ฟอนต์ทั้งหมดไม่มีอักษรไทย

## หลอดเลือด (`bars/`)

**ศัตรู:**

- กรอบ `hp_frame.png` ขนาด 48x10
- แถบ `hp_fill_green / yellow / red / shield / boss.png` ขนาด 44x6 วางที่ (กรอบ + 2, กรอบ + 2)
- ตัดความกว้างแถบตามสัดส่วนเลือด

**บอส:**

- กรอบ `boss_bar_frame.png` ขนาด 256x24
- แถบ `boss_bar_fill.png` ขนาด 232x8 วางที่ (กรอบ + 24, กรอบ + 8)

## เอฟเฟคศัตรูถึงปราสาท (`fx/`, ดู `preview/base_hit_preview.gif`)

| ไฟล์ | เฟรม | วางที่ |
|---|---|---|
| `base_hit_burst.png` | 12 เฟรม เฟรมละ 112x96 (ไฟแดงวาบ คลื่นกระแทกตามพื้น เศษหินกระเด็น ฝุ่น และหัวใจร้าวลอยขึ้น) | ให้จุด (56, 72) ของเฟรมอยู่ที่ฐานประตูปราสาท เช่นแมพไฟ: มุมบนซ้าย = (958 - 56, 500 - 72) ในพิกัดแมพ |
| `heart_break_32.png` / `_64.png` | 10 เฟรม (ขาววาบ → ร้าว → แตกสองซีกร่วง → หัวใจเด้งกลับ) | ทับไอคอนหัวใจบนแถบบน |

**ทำในโค้ดพร้อมกัน** (ตอนศัตรูถึงจุดสุดท้ายของ waypoint):

1. ลดหัวใจ 1 แล้วเล่นเสียง `base_hit.wav` หรือ `base_hit_voice.wav`
2. เล่น `base_hit_burst` ที่ประตู (วาดหลัง `front_layer`) และ `heart_break` ที่ไอคอนหัวใจ
3. ขอบจอแดง 10 เฟรม: แบบเดียวกับป้ายบอส (กรอบหนา 6 px 24 ชั้น สี (200,20,30)) alpha ค่อยๆ ลดลง
4. ตัวเลขหัวใจเป็นสีแดงจัด `#FF3C3C` ประมาณ 6 เฟรม แล้วกลับสีเดิม
5. ข้อความ `-1` (Jersey 10 ขนาด 34 สีแดง มีเงา) ลอยลงจากใต้ไอคอนหัวใจ 26 px ใน 15 เฟรม แล้วจางในครึ่งหลัง
