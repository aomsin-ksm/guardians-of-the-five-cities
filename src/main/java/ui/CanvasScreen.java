package ui;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.AnimationTimer;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;

/**
 * หน้าจอที่วาดเองทั้งหน้าบน Canvas 1024 x 814
 * มีปุ่ม {@link Btn}, เมาส์ และ game loop (AnimationTimer) ให้ลูกใช้
 */
public abstract class CanvasScreen implements Screen {

    /** ความกว้างของหน้าจอ (พิกเซล) */
    public static final int W = ScreenManager.WIDTH;
    /** ความสูงของหน้าจอ (พิกเซล) */
    public static final int H = ScreenManager.HEIGHT;

    /** ผืนผ้าใบที่วาดทั้งหน้าจอ */
    protected final Canvas canvas = new Canvas(W, H);
    /** พื้นที่วาดของผืนผ้าใบ */
    protected final GraphicsContext g = canvas.getGraphicsContext2D();
    /** ปุ่มทั้งหมดของหน้านี้ */
    protected final List<Btn> buttons = new ArrayList<>();
    /** ตำแหน่ง x ของเมาส์ล่าสุด (-1 ถ้ายังไม่มี) */
    protected double mouseX = -1;
    /** ตำแหน่ง y ของเมาส์ล่าสุด (-1 ถ้ายังไม่มี) */
    protected double mouseY = -1;
    /** เวลานับจากเปิดหน้านี้ (วินาที) ไม่หยุดตอนพักเกม */
    protected double time;                 // วินาทีนับจากเปิดหน้านี้ (ไม่หยุดตอน pause)
    private Btn pressed;
    private final StackPane root = new StackPane(canvas);
    private final AnimationTimer timer = new AnimationTimer() {
        private long last;

        @Override public void handle(long now) {
            double dt = last == 0 ? 0 : Math.min(0.05, (now - last) / 1e9);
            last = now;
            time += dt;
            frame(dt);
        }
    };

    /** สร้างหน้าจอ ตั้งตัวจับเมาส์และวงจรวาดทุกเฟรม */
    protected CanvasScreen() {
        root.setStyle("-fx-background-color: black;");
        canvas.setOnMouseMoved(e -> { mouseX = e.getX(); mouseY = e.getY(); updateCursor(); onMouseMoved(); });
        canvas.setOnMouseDragged(e -> { mouseX = e.getX(); mouseY = e.getY(); });
        canvas.setOnMouseExited(e -> { mouseX = -1; mouseY = -1; });
        canvas.setOnMousePressed(e -> {
            mouseX = e.getX();
            mouseY = e.getY();
            if (e.getButton() != MouseButton.PRIMARY) return;
            pressed = buttonAt(mouseX, mouseY);
        });
        canvas.setOnMouseReleased(e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            Btn b = buttonAt(e.getX(), e.getY());
            Btn p = pressed;
            pressed = null;
            if (b != null && b == p && b.enabled) {
                SoundManager.get().play("ui_click", 60, 0.5);
                b.action.run();
            } else if (b == null) {
                onClick(e.getX(), e.getY());
            }
        });
    }

    private void updateCursor() {
        Btn b = buttonAt(mouseX, mouseY);
        canvas.setCursor(b != null && b.enabled ? Cursor.HAND : Cursor.DEFAULT);
    }

    /**
     * ปุ่มที่อยู่ใต้ตำแหน่งที่ระบุ
     *
     * @param x ตำแหน่ง x
     * @param y ตำแหน่ง y
     * @return ปุ่มนั้น หรือ {@code null} ถ้าไม่มี
     */
    protected Btn buttonAt(double x, double y) {
        for (int i = buttons.size() - 1; i >= 0; i--) {
            if (buttons.get(i).contains(x, y)) return buttons.get(i);
        }
        return null;
    }

    /** วาดปุ่มทั้งหมดของหน้านี้ */
    protected void drawButtons() {
        Btn hover = buttonAt(mouseX, mouseY);
        for (Btn b : buttons) b.draw(g, b == hover, b == pressed && b == hover);
    }

    /**
     * ปุ่มเปิด/ปิดเสียงมุมขวาบน (ทุกหน้า)
     *
     * @param x ตำแหน่ง x (พิกเซล)
     * @param y ตำแหน่ง y (พิกเซล)
     * @param w ความกว้าง
     * @param h ความสูง
     * @return ปุ่มเปิด/ปิดเสียง
     */
    protected Btn soundButton(double x, double y, double w, double h) {
        Btn b = new Btn(x, y, w, h, "", "plum", () -> SoundManager.get().toggleMute());
        buttons.add(b);
        return b;
    }

    /**
     * อัปเดตไอคอนของปุ่มเสียงให้ตรงกับสถานะเปิดหรือปิดเสียง
     *
     * @param b ปุ่มเสียง
     */
    protected void refreshSoundIcon(Btn b) {
        b.icon = Theme.icon32(SoundManager.get().isMuted() ? "sound_off" : "sound_on");
    }

    /**
     * เรียกทุกเฟรมจากตัวจับเวลา
     *
     * @param dt เวลาที่ผ่านไปจากเฟรมก่อน (วินาที)
     */
    protected abstract void frame(double dt);

    /**
     * คลิกที่ว่าง (ไม่โดนปุ่ม)
     *
     * @param x ตำแหน่ง x ที่คลิก
     * @param y ตำแหน่ง y ที่คลิก
     */
    protected void onClick(double x, double y) {}

    /** เรียกเมื่อเมาส์ขยับ (ค่าเริ่มต้น: ไม่ทำอะไร) */
    protected void onMouseMoved() {}

    @Override public Parent getRoot() { return root; }

    @Override public void onShow() { timer.start(); }

    @Override public void onHide() { timer.stop(); }
}
