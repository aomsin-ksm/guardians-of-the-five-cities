package ui;

import javafx.application.Platform;
import javafx.scene.text.TextAlignment;
import wave.Stage;

/** หน้าเมนูหลัก: Play (ด่านล่าสุดที่ปลดล็อก) / Map (เลือกด่าน) / Exit และปุ่มเสียงมุมขวาบน */
public class MainMenuScreen extends CanvasScreen {

    private final Btn sound;

    /**
     * สร้างหน้าเมนูหลัก
     *
     * @param sm ตัวจัดการหน้าจอ (ใช้สลับหน้า)
     */
    public MainMenuScreen(ScreenManager sm) {
        buttons.add(new Btn(372, 372, 280, 68, "Play", "teal",
                () -> sm.startGame(Stage.values()[ProgressStore.unlockedCount() - 1])).icon(Theme.icon32("play")));
        buttons.add(new Btn(372, 464, 280, 68, "Map", "plum", sm::showLevelSelect));
        buttons.add(new Btn(372, 556, 280, 68, "Exit", "plum", Platform::exit));
        sound = soundButton(934, 12, 78, 40);
    }

    @Override
    protected void frame(double dt) {
        g.drawImage(Theme.med("backgrounds/main_menu_bg.png"), 0, 0, W, H);   // ฉากกลางคืน + เมือง 5 แห่ง (ไม่มีตัวหนังสือ)
        drawTitle();
        refreshSoundIcon(sound);
        drawButtons();
    }

    /** ตราโล่ + ป้ายม้วนกระดาษ + ชื่อเกม + คำบรรยาย + เส้นคั่น (แบบเดิมของเมนู) */
    private void drawTitle() {
        g.drawImage(Theme.med("crests/crest_victory.png"), W / 2.0 - 60, 34, 120, 120);
        Theme.nine(g, Theme.med("banners/scroll_parchment.png"), 272, 150, 480, 120, 72);
        Theme.textPlain(g, Theme.GAME_TITLE, W / 2.0, 212, Theme.jersey(38), Theme.BROWN, TextAlignment.CENTER);
        Theme.text(g, "Defend your castle through 10 waves in 5 stages", W / 2.0, 312, Theme.pixelify(18),
                Theme.CREAM, TextAlignment.CENTER);
        g.setStroke(Theme.DIVIDER);
        g.setLineWidth(2);
        g.strokeLine(W / 2.0 - 150, 342, W / 2.0 - 12, 342);
        g.strokeLine(W / 2.0 + 12, 342, W / 2.0 + 150, 342);
        g.setFill(Theme.GOLD);
        g.fillPolygon(new double[] {W / 2.0 - 7, W / 2.0, W / 2.0 + 7, W / 2.0}, new double[] {342, 335, 342, 349}, 4);
    }

    @Override
    public void onShow() {
        super.onShow();
        SoundManager.get().playMusic("menu");
    }
}
