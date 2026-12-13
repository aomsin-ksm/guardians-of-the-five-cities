package ui;

import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import td.map.StageMaps;
import td.tower.TowerType;
import ui.art.Art;
import ui.art.TowerArt;
import wave.Stage;

/** หน้าเลือกด่าน: การ์ด 5 ใบ ใบละหนึ่งด่าน (เลขด่าน ชื่อ ภาพแมพ บอส จำนวนจุดวางป้อม ป้อมที่ปลดล็อก ปุ่ม Play) */
public class LevelSelectScreen extends CanvasScreen {

    private static final double CARD_X = 22, CARD_Y = 150, CARD_W = 190, CARD_H = 540, CARD_GAP = 8;
    private static final Color[] STAGE_COLORS = {
            Color.web("#FF8A30"), Color.web("#9AD8F0"), Color.web("#B8E4FF"), Color.web("#7BE06A"), Color.web("#C08CFF")};

    private final Btn sound;

    /**
     * สร้างหน้าเลือกด่าน
     *
     * @param sm ตัวจัดการหน้าจอ (ใช้สลับหน้า)
     */
    public LevelSelectScreen(ScreenManager sm) {
        for (Stage s : Stage.values()) {
            double x = cardX(s);
            Btn b = new Btn(x + 16, CARD_Y + CARD_H - 62, CARD_W - 32, 48, "Play", "teal", () -> sm.startGame(s))
                    .icon(Theme.icon32("play")).font(26);
            if (!ProgressStore.isUnlocked(s)) {
                b.label = "Locked";
                b.enabled = false;
                b.icon = Theme.icon32("lock");
            }
            buttons.add(b);
        }
        buttons.add(new Btn(432, 744, 160, 52, "Back", "plum", sm::showMainMenu).icon(Theme.icon32("arrow_left")));
        sound = soundButton(934, 12, 78, 40);
    }

    private static double cardX(Stage s) { return CARD_X + s.ordinal() * (CARD_W + CARD_GAP); }

    @Override
    protected void frame(double dt) {
        // พื้นผนังอิฐเดียวกับหน้าเมนู (คบไฟถูกการ์ดบังไว้)
        g.drawImage(Theme.med("backgrounds/menu_castle_hall.png"), 0, 0, W, H);

        Theme.nine(g, Theme.med("banners/scroll_parchment.png"), 272, 24, 480, 120, 72);
        Theme.textPlain(g, "Select Stage", W / 2.0, 84, Theme.jersey(58), Theme.BROWN, TextAlignment.CENTER);

        for (Stage s : Stage.values()) drawCard(s);
        refreshSoundIcon(sound);
        drawButtons();
    }

    private void drawCard(Stage s) {
        boolean open = ProgressStore.isUnlocked(s);
        double x = cardX(s);
        String key = s.folder;
        Theme.nine(g, Theme.med("cards/stage_card_" + key + (open ? "" : "_locked") + ".png"), x, CARD_Y, CARD_W, CARD_H, 20);
        double cx = x + CARD_W / 2;

        g.drawImage(Theme.icon32("element_" + key), cx - 16, CARD_Y + 22);
        Theme.text(g, Theme.stageTitle(s), cx, CARD_Y + 76, Theme.jersey(42),
                open ? STAGE_COLORS[s.ordinal()] : Color.web("#8A8A98"), TextAlignment.CENTER);
        Theme.text(g, Theme.stageSubtitle(s), cx, CARD_Y + 106, Theme.pixelify(17),
                open ? Theme.CREAM : Color.web("#8A8A98"), TextAlignment.CENTER);

        // ภาพแมพในกรอบทอง
        double tx = x + 14, ty = CARD_Y + 126, tw = CARD_W - 28, th = 100;
        Image bg = Art.img(Theme.mapFolder(s) + "/background.png");
        Theme.nine(g, Theme.med("hud/plaque.png"), tx, ty, tw, th, 10);      // กรอบทองก่อน แล้ววางภาพแมพซ้อนข้างใน
        if (!open) g.setEffect(new ColorAdjust(0, -1, -0.55, 0));
        g.drawImage(bg, 0, 64, 1024, 576, tx + 5, ty + 5, tw - 10, th - 10);
        g.setEffect(null);
        g.setStroke(Color.web("#C89A3C"));
        g.setLineWidth(2);
        g.strokeRect(tx + 4, ty + 4, tw - 8, th - 8);
        if (!open) g.drawImage(Theme.icon64("lock"), cx - 32, ty + th / 2 - 32);

        // ดาวที่ดีที่สุดของด่านนี้
        int stars = ProgressStore.bestStars(s);
        for (int i = 0; i < 3; i++) {
            g.drawImage(Theme.icon32(i < stars ? "star" : "star_empty"), cx + (i - 1) * 26 - 11, CARD_Y + 240, 22, 22);
        }

        g.setStroke(Theme.DIVIDER);
        g.setLineWidth(1);
        g.strokeLine(x + 24, CARD_Y + 276, x + CARD_W - 24, CARD_Y + 276);

        Color info = open ? Theme.GOLD : Color.web("#9A9AA8");
        g.drawImage(Theme.icon32("boss"), x + 14, CARD_Y + 290);
        Theme.text(g, s.bossName(), x + 54, CARD_Y + 306, Theme.pixelify(13), info, TextAlignment.LEFT);
        g.drawImage(Theme.icon32("stat_range"), x + 14, CARD_Y + 332);
        Theme.text(g, StageMaps.of(s).getSpotCount() + " tower spots", x + 54, CARD_Y + 348,
                Theme.pixelify(15), open ? Theme.CREAM : Color.web("#9A9AA8"), TextAlignment.LEFT);

        g.strokeLine(x + 24, CARD_Y + 380, x + CARD_W - 24, CARD_Y + 380);
        boolean earned = s.ordinal() < ProgressStore.clearedCount();
        Theme.text(g, earned ? "UNLOCKED" : "CLEAR TO UNLOCK", cx, CARD_Y + 398, Theme.silk(12),
                Color.web("#A8A8B8"), TextAlignment.CENTER);
        TowerType tower = ProgressStore.towerOf(s);
        Image icon = TowerArt.of(tower).icon;
        if (!earned) g.setEffect(new ColorAdjust(0, -0.7, -0.45, 0));
        g.drawImage(icon, x + 14, CARD_Y + 410, 56, 56);
        g.setEffect(null);
        Theme.text(g, tower.getDisplayName(),
                x + 76, CARD_Y + 442, Theme.pixelify(15), earned ? Theme.GOLD : Color.web("#9AB8E0"), TextAlignment.LEFT);
    }
}
