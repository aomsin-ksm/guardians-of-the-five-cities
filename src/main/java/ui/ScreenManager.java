package ui;

import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * สลับหน้าจอใน Scene เดียวกัน ออกแบบไว้ที่ 1024 x 814 แต่ย่อ/ขยายอัตโนมัติให้พอดีหน้าต่าง
 * (จอโน้ตบุ๊กที่เตี้ยกว่า 814 px จะไม่ตัดแถบร้านค้าด้านล่างอีก)
 */
public class ScreenManager {

    /** ความกว้างของหน้าต่างเกม (พิกเซล) */
    public static final int WIDTH = 1024;
    /** ความสูงของหน้าต่างเกม (พิกเซล) = แถบบน 44 + แผนที่ 640 + ร้านค้า 130 */
    public static final int HEIGHT = 814;   // แถบบน 44 + แมพ 640 + ร้านค้า 130

    private final Scene scene;
    private final StackPane host = new StackPane();
    private final Group holder = new Group();
    private Screen current;

    /**
     * สร้างตัวจัดการหน้าจอ
     *
     * @param window หน้าต่างหลักของโปรแกรม
     */
    public ScreenManager(Stage window) {
        host.setStyle("-fx-background-color: black;");
        host.getChildren().add(holder);
        // ขนาดเริ่มต้น: ไม่เกินพื้นที่ใช้งานได้ของจอ (หักแถบชื่อหน้าต่างและ Dock/แถบเมนู)
        Rectangle2D area = javafx.stage.Screen.getPrimary().getVisualBounds();
        double fit = Math.min(1.0, Math.min((area.getWidth() - 20) / WIDTH, (area.getHeight() - 70) / HEIGHT));
        fit = Math.max(fit, 0.5);
        scene = new Scene(host, Math.round(WIDTH * fit), Math.round(HEIGHT * fit));
        scene.widthProperty().addListener((o, a, b) -> rescale());
        scene.heightProperty().addListener((o, a, b) -> rescale());
        window.setScene(scene);
        window.setResizable(true);
        window.setMinWidth(WIDTH * 0.4);
        window.setMinHeight(HEIGHT * 0.4);
        window.setTitle(Theme.GAME_TITLE);
        rescale();
    }

    /** ย่อ/ขยายเนื้อหาให้พอดีหน้าต่าง รักษาสัดส่วนเดิม (ขยายตามหน้าต่างได้)  */
    private void rescale() {
        double k = Math.min(scene.getWidth() / WIDTH, scene.getHeight() / HEIGHT);
        if (k <= 0) return;
        holder.setScaleX(k);
        holder.setScaleY(k);
    }

    /**
     * แสดงหน้าจอใหม่แทนหน้าปัจจุบัน
     *
     * @param next หน้าที่จะแสดง
     */
    public void show(Screen next) {
        if (current != null) current.onHide();
        current = next;
        Node root = next.getRoot();
        holder.getChildren().setAll(root);
        next.onShow();
    }

    /** ไปหน้าเมนูหลัก */
    public void showMainMenu() { show(new MainMenuScreen(this)); }

    /** ไปหน้าเลือกด่าน */
    public void showLevelSelect() { show(new LevelSelectScreen(this)); }

    /**
     * เริ่มเล่นด่านที่เลือก
     *
     * @param stage ด่านที่จะเล่น
     */
    public void startGame(wave.Stage stage) { show(new GameScreen(this, stage)); }
}
