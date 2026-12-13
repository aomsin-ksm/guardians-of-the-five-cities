package ui;

import javafx.application.Application;
import javafx.stage.Stage;

/** ไฟล์หลักของเกม (รันด้วย mvn javafx:run หรือรัน jar ผ่าน {@link Launcher}) */
public class Main extends Application {

    /** สร้างแอปพลิเคชัน (JavaFX เป็นผู้เรียกใช้) */
    public Main() { }


    @Override
    public void start(Stage primaryStage) {
        SoundManager.get().preloadAll();
        ScreenManager screens = new ScreenManager(primaryStage);
        screens.showMainMenu();
        primaryStage.show();
    }

    @Override
    public void stop() {
        SoundManager.get().stopMusic();
    }

    /**
     * จุดเริ่มโปรแกรมเมื่อรันจาก IDE
     *
     * @param args อาร์กิวเมนต์จากบรรทัดคำสั่ง
     */
    public static void main(String[] args) {
        launch(args);
    }
}
