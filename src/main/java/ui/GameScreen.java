package ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import td.core.GameEvent;
import td.effect.PoisonEffect;
import td.enemy.Enemy;
import td.enemy.Orc;
import td.enemy.ShieldBearer;
import td.game.GameSession;
import td.core.TileRange;
import td.map.StageMap;
import td.map.StageMaps;
import td.tower.Tower;
import td.tower.TowerCatalog;
import td.tower.TowerStats;
import td.tower.TowerType;
import ui.art.Art;
import ui.art.EnemyArt;
import ui.art.MapArt;
import ui.art.Sheet;
import ui.art.TowerArt;
import wave.Stage;
import wave.WaveManager;
import wave.WaveTemplate;

/**
 * หน้าเล่นเกม (1024 x 814): แถบบน 44 + แมพ 640 + ร้านค้า 130
 * ชั้น logic (GameSession) เดินเกม ส่วนนี้อ่านสถานะและ "เหตุการณ์" ไปวาดภาพ เล่นเสียง และรับเมาส์เท่านั้น
 */
public class GameScreen extends CanvasScreen {

    private static final int MAP_Y = 44;
    private static final int SHOP_Y = MAP_Y + 640;
    private static final int TILE = 64;
    private static final TowerType[] SHOP_ORDER = TowerType.values();

    /** เอฟเฟกต์ชั่วคราว: คืน false เมื่อจบแล้ว (พิกัดเป็นพิกัดแมพ) */
    private interface Fx { boolean draw(GraphicsContext g, double now); }

    private static final class EnemyView {
        final double born;
        double shieldHitAt = -99;
        boolean enraged;
        EnemyView(double born) { this.born = born; }
    }

    private static final class TowerView {
        double builtAt = -99;
        double attackAt = -99;
    }

    private final ScreenManager sm;
    private final Stage stage;
    private final GameSession session;
    private final StageMap map;
    private final MapArt mapArt;

    private final Map<Enemy, EnemyView> enemyViews = new IdentityHashMap<>();
    private final Map<Tower, TowerView> towerViews = new IdentityHashMap<>();
    private final List<Fx> underFx = new ArrayList<>();
    private final List<Fx> midFx = new ArrayList<>();
    private final List<Fx> overFx = new ArrayList<>();
    private final List<Fx> hudFx = new ArrayList<>();

    private double anim;                    // เวลาในเกม (เดินตามความเร็วเกม หยุดตอน pause)
    private static final int MAX_SPEED = 2;   // เร็วสุด x2 (ตัด x3 ออก)
    private int speed = 1;
    private TowerType shopSelection;
    private Tower selectedTower;
    private int lastWave;
    private double bannerStart = -99;
    private boolean bossBanner;
    private double baseHitAt = -99;
    private int lastHitCost = 1;
    private boolean ended;
    private double endTime;
    private boolean newlyUnlocked;
    private int earnedStars;                    // ดาวของรอบนี้ (คิดจากหัวใจที่เหลือตอนชนะ)
    private boolean laughPlayed;
    private double shake;

    private final Btn pauseBtn, startBtn, speedBtn, soundBtn, sellBtn;
    private final Btn contBtn, restartBtn, menuBtn;
    private final Btn nextBtn, againBtn, winMenuBtn;
    private final Btn retryBtn, loseMenuBtn;

    /**
     * สร้างหน้าเล่นเกมของด่านหนึ่ง
     *
     * @param sm ตัวจัดการหน้าจอ (ใช้สลับหน้า)
     * @param stage ด่านที่จะเล่น
     */
    public GameScreen(ScreenManager sm, Stage stage) {
        this.sm = sm;
        this.stage = stage;
        this.session = new GameSession(stage, new java.util.Random());
        this.map = StageMaps.of(stage);
        this.mapArt = new MapArt(Theme.mapFolder(stage));

        pauseBtn = new Btn(6, 5, 46, 34, "", "plum", this::togglePause).icon(Theme.icon32("pause"));
        startBtn = new Btn(738, 5, 128, 34, "Start", "teal", this::startWave).icon(Theme.icon32("start_wave")).font(24);
        speedBtn = new Btn(872, 5, 76, 34, "x1", "plum", this::cycleSpeed).icon(Theme.icon32("speed_x1")).font(24);
        soundBtn = new Btn(954, 5, 64, 34, "", "plum", () -> SoundManager.get().toggleMute());
        sellBtn = new Btn(0, 0, 100, 38, "+0", "crimson", this::sellSelected).icon(Theme.icon32("coin")).font(24);
        sellBtn.visible = false;
        buttons.add(pauseBtn);
        buttons.add(startBtn);
        buttons.add(speedBtn);
        buttons.add(soundBtn);
        buttons.add(sellBtn);

        contBtn = overlayButton(372, 394, "Continue", "teal", "play", this::togglePause);
        restartBtn = overlayButton(372, 454, "Restart", "plum", "restart", () -> sm.startGame(stage));
        menuBtn = overlayButton(372, 514, "Map", "plum", "home", sm::showLevelSelect);
        nextBtn = overlayButton(372, 472, "Next Stage", "teal", "arrow_right",
                () -> sm.startGame(Stage.values()[Math.min(Stage.values().length - 1, stage.ordinal() + 1)]));
        againBtn = overlayButton(372, 532, "Play Again", "plum", "restart", () -> sm.startGame(stage));
        winMenuBtn = overlayButton(372, 592, "Map", "plum", "home", sm::showLevelSelect);
        retryBtn = overlayButton(372, 440, "Try Again", "teal", "restart", () -> sm.startGame(stage));
        loseMenuBtn = overlayButton(372, 500, "Map", "plum", "home", sm::showLevelSelect);
        preloadArt();
    }

    /**
     * โหลดภาพทุกอย่างที่ด่านนี้จะใช้ไว้ล่วงหน้า ก่อนเริ่มเล่น
     * (เดิมโหลดตอนใช้ครั้งแรก เช่น ตอนมอนตัวใหม่ออกหรือซื้อป้อมแบบใหม่ ทำให้เกมสะดุดและเอฟเฟกต์ดีเลย์)
     */
    private void preloadArt() {
        for (TowerType t : TowerType.values()) TowerArt.of(t);
        TowerArt.burn(); TowerArt.chill(); TowerArt.curse(); TowerArt.poisonAura(); TowerArt.poisonBadge(); TowerArt.curseGold();
        for (wave.EnemyType et : wave.EnemyType.values()) EnemyArt.of(stage.assetOf(et));
        EnemyArt.fx("ifrit_revive");
        for (String n : new String[] {"/ui/anim/coin_spin_32.png", "/ui/anim/heart_beat_32.png", "/ui/fx/base_hit_burst.png",
                "/ui/fx/heart_break_32.png", "/ui/bars/boss_bar_fill.png", "/ui/bars/boss_bar_frame.png", "/ui/bars/hp_frame.png"}) {
            Art.img(n);
        }
        for (String c : new String[] {"green", "yellow", "red", "shield"}) Art.img("/ui/bars/hp_fill_" + c + ".png");
        for (String m : new String[] {"banners/pennant_boss.png", "banners/scroll_crimson.png", "banners/scroll_gold.png",
                "banners/scroll_parchment.png", "crests/crest_defeat.png", "crests/crest_victory.png", "crests/wave_emblem.png",
                "crests/wave_emblem_boss.png", "dialog/dialog_frame.png", "hud/hud_bar.png", "hud/plaque.png",
                "shop/shop_bar.png", "shop/tooltip.png", "buttons/btn_disabled.png"}) {
            Theme.med(m);
        }
        for (String c : new String[] {"teal", "plum", "crimson"}) {
            for (String st : new String[] {"normal", "hover", "pressed"}) Theme.med("buttons/btn_" + c + "_" + st + ".png");
        }
        for (String st : new String[] {"normal", "locked", "selected", "cant_afford"}) Theme.med("shop/shop_slot_" + st + ".png");
        for (TowerType t : TowerType.values()) {
            if (!TowerArt.of(t).build.isUsable()) {
                System.err.println("WARNING: เอฟเฟกต์สร้างป้อมหาย/โหลดไม่ได้: /towers/fx/build/" + t.key() + "_build.png");
            }
        }
        Art.warmUp(g);
    }

    private Btn overlayButton(double x, double y, String label, String style, String icon, Runnable r) {
        Btn b = new Btn(x, y, 280, 48, label, style, r).icon(Theme.icon32(icon)).font(28);
        b.visible = false;
        buttons.add(b);
        return b;
    }

    @Override
    public void onShow() {
        super.onShow();
        SoundManager.get().playMusic(Theme.musicOf(stage));
    }

    // ================================================================ คำสั่ง

    private boolean paused() { return session.getState() == GameSession.State.PAUSED; }

    private void togglePause() {
        if (ended) return;
        if (paused()) session.resume(); else session.pause();
    }

    private void startWave() { session.skipWait(); }

    private void cycleSpeed() {
        speed = speed % MAX_SPEED + 1;
        speedBtn.label = "x" + speed;
        speedBtn.icon = Theme.icon32("speed_x" + speed);
    }

    private void sellSelected() {
        if (selectedTower != null) session.sell(selectedTower);
        selectedTower = null;
    }

    private boolean overlayUp() { return paused() || ended; }

    // ================================================================ game loop

    @Override
    protected void frame(double dt) {
        double sdt = session.getState() == GameSession.State.RUNNING ? dt * speed : 0;
        if (sdt > 0) {
            session.update(sdt);
            for (Object[] d : dying) ((Enemy) d[0]).coastAfterDeath(sdt);   // ศพที่รอกระสุนยังเดินต่อ ไม่หยุดค้าง
            anim += sdt;
        } else if (!overlayUp()) {
            anim += 0;
        }
        handleEvents();
        watchWaveChange();
        watchEnd();
        updateButtons();

        g.setFill(Color.BLACK);
        g.fillRect(0, 0, W, H);
        g.save();
        if (shake > 0) {
            g.translate((Math.random() * 2 - 1) * shake, (Math.random() * 2 - 1) * shake);
        }
        drawMap();
        drawHud();
        drawShop();
        drawTooltip();
        drawBanner();
        g.restore();
        if (shake > 0) shake = Math.max(0, shake - dt * 14);

        drawOverlays();
        drawButtons();
    }

    private void updateButtons() {
        refreshSoundIcon(soundBtn);
        WaveManager w = session.getWaves();
        boolean canStart = w.getState() == WaveManager.State.WAITING && !overlayUp();
        startBtn.enabled = canStart;
        startBtn.label = canStart ? (w.getWave() == 0 ? "Start" : "Next") : "Running";
        startBtn.style = "teal";
        startBtn.icon = canStart ? Theme.icon32("start_wave") : null;
        pauseBtn.enabled = !ended;
        pauseBtn.icon = Theme.icon32("pause");
        boolean gameBtns = !overlayUp();
        speedBtn.enabled = gameBtns;
        sellBtn.visible = selectedTower != null && gameBtns && session.getWorld().getTowers().contains(selectedTower);
        if (sellBtn.visible) {
            double tx = selectedTower.getX(), ty = MAP_Y + selectedTower.getY();
            sellBtn.x = Math.min(tx + 36, W - sellBtn.w - 6);
            sellBtn.y = Math.max(MAP_Y + 4, ty - 18);
            sellBtn.label = "+" + selectedTower.getSellValue();   // เงินที่ได้คืน 60% ของราคาซื้อ
        } else if (selectedTower != null && !session.getWorld().getTowers().contains(selectedTower)) {
            selectedTower = null;
        }
        boolean paused = paused() && !ended;
        contBtn.visible = restartBtn.visible = menuBtn.visible = paused;
        boolean won = ended && session.getState() == GameSession.State.WON;
        boolean lost = ended && session.getState() == GameSession.State.LOST;
        nextBtn.visible = won && stage.ordinal() < Stage.values().length - 1;
        againBtn.visible = winMenuBtn.visible = won;
        retryBtn.visible = loseMenuBtn.visible = lost;
        if (won && !nextBtn.visible) {
            againBtn.y = 506;       // ด่านสุดท้ายมีปุ่มเดียวสองปุ่ม: จัดให้อยู่กลางช่องว่างใต้ข้อความ
            winMenuBtn.y = 566;
        }
        pauseBtn.visible = soundBtn.visible = speedBtn.visible = startBtn.visible = true;
    }

    private void watchWaveChange() {
        int w = session.getWaves().getWave();
        if (w != lastWave) {
            lastWave = w;
            bannerStart = time;
            bossBanner = session.getWaves().isBossWave();
            SoundManager sound = SoundManager.get();
            if (bossBanner) {
                sound.play("boss_alert");
            } else {
                sound.play("new_wave");
            }
        }
    }

    private void watchEnd() {
        if (ended) return;
        GameSession.State st = session.getState();
        if (st != GameSession.State.WON && st != GameSession.State.LOST) return;
        ended = true;
        endTime = time;
        SoundManager sound = SoundManager.get();
        sound.stopMusic();
        if (st == GameSession.State.WON) {
            newlyUnlocked = stage.ordinal() >= ProgressStore.clearedCount();
            ProgressStore.markCleared(stage);
            earnedStars = td.game.StarRating.starsFor(session.getPlayer().getLives());
            ProgressStore.recordStars(stage, earnedStars);
            sound.play("victory");
        } else {
            sound.play("defeat");
        }
    }

    // ================================================================ เหตุการณ์จาก logic

    private void handleEvents() {
        SoundManager sound = SoundManager.get();
        List<Enemy> died = new ArrayList<>();
        for (GameEvent ev : session.getWorld().drainEvents()) {
            try {
            switch (ev.kind()) {
                case TOWER_PLACED -> {
                    Tower placed = (Tower) ev.source();
                    TowerView v = towerViews.computeIfAbsent(placed, t -> new TowerView());
                    v.builtAt = anim;
                    purchaseFx(placed);
                    buildFx(placed);
                    sound.play("towers/tower_build");
                }
                case TOWER_SOLD -> {
                    Tower t = (Tower) ev.source();
                    towerViews.remove(t);
                    Sheet sell = TowerArt.of(t.getType()).sell;
                    double x = col(t) * TILE - 16, y = row(t) * TILE - 80, start = anim;
                    midFx.add((gg, now) -> {
                        if (sell.isFinished(now - start)) return false;
                        sell.draw(gg, now - start, x, y, false);
                        return true;
                    });
                    sound.play("towers/tower_sell");
                }
                case TOWER_SHOT -> onTowerShot((Tower) ev.source(), (Enemy) ev.target());
                case ENEMY_SPAWNED -> {
                    Enemy e = (Enemy) ev.source();
                    enemyViews.put(e, new EnemyView(anim - Math.random()));
                    if (e.isBoss()) sound.play("boss/" + Theme.bossSound(stage) + "_appear");
                }
                case ENEMY_DIED -> died.add((Enemy) ev.source());
                case BASE_HIT -> onBaseHit((Enemy) ev.source());
                case IFRIT_REVIVE -> followFx((Enemy) ev.source(), "ifrit_revive", false, 0);
                case ARMOR_BREAK -> followFx((Enemy) ev.source(), "golem_armor_break", false, 0);
                case ARMOR_REGROW -> followFx((Enemy) ev.source(), "golem_armor_regrow", false, 0);
                case ORC_ENRAGE -> {
                    Enemy e = (Enemy) ev.source();
                    followFx(e, "orc_enrage", false, 0);
                    EnemyView v = enemyViews.get(e);
                    if (v != null) v.enraged = true;
                }
                case MONK_PULSE -> {
                    double x = ev.x(), y = ev.y(), start = anim;
                    Sheet pulse = EnemyArt.fx("monk_pulse");
                    underFx.add((gg, now) -> {
                        if (pulse.isFinished(now - start)) return false;
                        pulse.draw(gg, now - start, x, y, false);
                        return true;
                    });
                }
                case HEAL -> followFx((Enemy) ev.source(), "heal_sparkle", true, 0.25);
                case SHIELD_HIT -> {
                    EnemyView v = enemyViews.get((Enemy) ev.source());
                    if (v != null) v.shieldHitAt = anim;
                }
                case SHIELD_BREAK -> {
                    Enemy e = (Enemy) ev.source();
                    Sheet drop = EnemyArt.of(e.getAssetId()).shieldDrop;
                    boolean flip = e.isFacingLeft();
                    double x = e.getX(), y = e.getY(), start = anim;
                    if (drop != null) {
                        midFx.add((gg, now) -> {
                            if (drop.isFinished(now - start)) return false;
                            drop.draw(gg, now - start, x, y, flip);
                            return true;
                        });
                    }
                }
                default -> { }
            }
            } catch (RuntimeException ex) {
                ex.printStackTrace();      // เหตุการณ์หนึ่งพัง (เช่น เสียงเล่นไม่ได้) ต้องไม่ทำให้เหตุการณ์ที่เหลือหาย
            }
        }
        for (Enemy e : died) {
            try { onLogicDeath(e); } catch (RuntimeException ex) { ex.printStackTrace(); }
        }
        trackHp();
    }

    /** เวลาสร้างป้อม: ตามแอนิเมชัน ถ้าไฟล์ภาพเอฟเฟกต์หายใช้ 0.4 วิ (ยังมีประกายทอง) แทนที่จะซ่อนป้อมไว้นาน */
    private static double buildDuration(TowerArt art) {
        return art.build.isUsable() ? art.build.getDuration() : 0.4;
    }

    /**
     * เอฟเฟกต์สร้างป้อม (วงเวทย์ → ป้อมโผล่ขึ้นจากพื้น → แฟลช → อนุภาค) วาดชั้นบนสุดของแมพ
     * เพื่อไม่ให้ถูกป้ายข้อมูล มอน หรือป้อมตัวอื่นบัง พร้อมประกายทองกระจายรอบฐาน
     */
    private void buildFx(Tower t) {
        TowerArt art = TowerArt.of(t.getType());
        double x = col(t) * TILE - 16, y = row(t) * TILE - 80;
        double cx = col(t) * TILE + TILE / 2.0, cy = row(t) * TILE + TILE / 2.0 + 10, start = anim;
        overFx.add((gg, now) -> {
            double el = now - start;
            if (el > Math.max(0.9, buildDuration(art))) return false;
            if (art.build.isUsable() && !art.build.isFinished(el)) art.build.draw(gg, el, x, y, false);
            if (el < 0.8) {
                gg.setFill(Theme.GOLD);
                for (int i = 0; i < 10; i++) {
                    double ang = i * Math.PI / 5 + 0.3, r = 10 + 46 * el / 0.8;
                    double px = cx + Math.cos(ang) * r, py = cy + Math.sin(ang) * r * 0.55 - 30 * el;
                    gg.setGlobalAlpha(1 - el / 0.8);
                    gg.fillRect(Math.round(px), Math.round(py), 5, 5);
                }
                gg.setGlobalAlpha(1);
            }
            return true;
        });
    }

    /** เอฟเฟกต์ตอนซื้อ: วงแหวนทองขยายออก + ราคาที่จ่ายลอยขึ้น (วาดทับทุกอย่างในแมพ) */
    private void purchaseFx(Tower t) {
        double cx = col(t) * TILE + TILE / 2.0, cy = row(t) * TILE + TILE / 2.0, start = anim;
        int price = t.getPrice();
        overFx.add((gg, now) -> {
            double k = (now - start) / 0.6;
            if (k > 1.0) return false;
            gg.setGlobalAlpha(1 - k);
            gg.setStroke(Theme.GOLD);
            gg.setLineWidth(4 - 2 * k);
            double r = 16 + 40 * k;
            gg.strokeOval(cx - r, cy - r * 0.6, r * 2, r * 1.2);
            Theme.text(gg, "-" + price, cx, cy - 40 - 30 * k, Theme.pixelify(18), Theme.GOLD, TextAlignment.CENTER);
            gg.setGlobalAlpha(1);
            return true;
        });
    }

    /** เล่นเอฟเฟกต์ของศัตรูที่ตามตัวมันไป (delay วินาทีก่อนเริ่ม) */
    private void followFx(Enemy e, String name, boolean over, double delay) {
        Sheet s = EnemyArt.fx(name);
        if (s == null) return;
        double start = anim + delay;
        Fx fx = (gg, now) -> {
            double t = now - start;
            if (t < 0) return true;
            if (s.isFinished(t)) return false;
            s.draw(gg, t, e.getX(), e.getY(), false);
            return true;
        };
        (over ? overFx : midFx).add(fx);
    }

    private static int col(Tower t) { return (int) (t.getX() / TILE); }
    private static int row(Tower t) { return (int) (t.getY() / TILE); }

    // ---- หลอดเลือดให้ตรงกับจังหวะที่กระสุนถึงตัว ----
    // logic หักเลือดทันทีที่ป้อมยิง แต่ภาพกระสุนยังบินอยู่ จึงให้หลอดเลือดลดตอนกระสุนถึงเป้าแทน
    private final Map<Enemy, Double> lastHp = new IdentityHashMap<>();
    private final Map<Enemy, Double> shotLag = new IdentityHashMap<>();
    private final Map<Enemy, List<double[]>> pendingHp = new IdentityHashMap<>();
    /** มอนที่ logic ตายไปแล้ว แต่กระสุนยังบินไม่ถึง: คงภาพไว้จนกระสุนถึง แล้วค่อยเล่นท่าตาย {มอน, เวลาที่กระสุนถึง} */
    private final List<Object[]> dying = new ArrayList<>();

    /** มอนที่ต้องวาดบนจอ = ที่ยังอยู่ในเกม + ที่รอกระสุนถึงก่อนตาย */
    private List<Enemy> visibleEnemies() {
        List<Enemy> all = new ArrayList<>(session.getWorld().getEnemies());
        for (Object[] d : dying) all.add((Enemy) d[0]);
        return all;
    }

    /** เหรียญที่แสดง = เหรียญจริง หักเหรียญของมอนที่รอกระสุนถึงก่อนตาย (เลขจะเพิ่มตอนมอนตายบนจอ พร้อม "+N") */
    private int shownCoins() {
        int coins = session.getPlayer().getCoins();
        for (Object[] d : dying) coins -= ((Enemy) d[0]).getReward();
        return Math.max(0, coins);
    }

    private void onLogicDeath(Enemy e) {
        Double lag = shotLag.get(e);
        if (lag == null || lag < 0.03) {
            onEnemyDied(e);
            return;
        }
        double remain = Math.max(0, lastHp.getOrDefault(e, 0.0));
        pendingHp.computeIfAbsent(e, k -> new ArrayList<>()).add(new double[] {anim + lag, remain});
        dying.add(new Object[] {e, anim + lag});
    }

    /** เรียกทุกเฟรมหลังประมวลผลเหตุการณ์: เลือดที่เพิ่งลดจากการยิง จะถูกถือไว้บนหลอดจนกว่ากระสุนจะถึง */
    private void trackHp() {
        for (var it = dying.iterator(); it.hasNext(); ) {
            Object[] d = it.next();
            if ((double) d[1] <= anim) {
                it.remove();
                Enemy e = (Enemy) d[0];
                pendingHp.remove(e);
                try { onEnemyDied(e); } catch (RuntimeException ex) { ex.printStackTrace(); }
            }
        }
        for (Enemy e : session.getWorld().getEnemies()) {
            double cur = e.getHp(), prev = lastHp.getOrDefault(e, cur);
            if (cur < prev) {
                Double lag = shotLag.get(e);
                if (lag != null) pendingHp.computeIfAbsent(e, k -> new ArrayList<>()).add(new double[] {anim + lag, prev - cur});
            }
            lastHp.put(e, cur);
            List<double[]> p = pendingHp.get(e);
            if (p != null) p.removeIf(h -> h[0] <= anim);
        }
        shotLag.clear();
        lastHp.keySet().removeIf(e -> e.isDead() && dying.stream().noneMatch(d -> d[0] == e));
        pendingHp.keySet().removeIf(e -> e.isDead() && dying.stream().noneMatch(d -> d[0] == e));
    }

    /** เลือดที่แสดงบนหลอด = เลือดจริง + เลือดที่กระสุนบนอากาศยังไม่ทันถึงตัว */
    private double shownHp(Enemy e) {
        double hp = Math.max(0, e.getHp());
        List<double[]> p = pendingHp.get(e);
        if (p != null) for (double[] h : p) if (h[0] > anim) hp += h[1];
        return Math.min(e.getMaxHp(), hp);
    }

    private void onTowerShot(Tower t, Enemy target) {
        TowerArt art = TowerArt.of(t.getType());
        TowerView v = towerViews.computeIfAbsent(t, k -> new TowerView());
        v.attackAt = anim;
        double delay = art.fireOnFrame * 0.08;
        double sx = col(t) * TILE + art.muzzleX, sy = row(t) * TILE - 40 + art.muzzleY;
        boolean wind = t.getType() == TowerType.WIND;
        double tx0 = target.getX(), ty0 = target.getY() - 18;
        if (t.getType() == TowerType.CANNON) {
            // กระสุนโค้งไม่ติดตามเป้า: เล็งไปจุดที่มอนจะเดินไปถึงตอนลูกตก (บินนาน delay + 0.55 วิ)
            double[] lead = target.predictPosition(delay + 0.55);
            tx0 = lead[0];
            ty0 = lead[1] - 18;
        }
        double dx = tx0 - sx, dy = ty0 - sy, len = Math.max(1, Math.hypot(dx, dy));
        double reach = wind ? t.getRangePixels() : len;
        double ex = wind ? sx + dx / len * reach : tx0, ey = wind ? sy + dy / len * reach : ty0;
        double speedPx = switch (t.getType()) {
            case CANNON, POISON -> reach / 0.55;
            case WIND -> 420;
            case ARCHER -> 760;
            default -> 560;
        };
        double dur = Math.max(0.1, reach / speedPx);
        double start = anim + delay;
        shotLag.merge(target, delay + dur, Math::max);
        if (t.getType() == TowerType.CANNON) {       // ตัวที่โดนลูกหลงก็ลดเลือดตอนลูกระเบิดตกเช่นกัน
            for (Enemy o : session.getWorld().getEnemies()) {
                if (Math.abs(o.getX() - target.getX()) <= td.tower.CannonTower.BLAST_HALF_SIZE
                        && Math.abs(o.getY() - target.getY()) <= td.tower.CannonTower.BLAST_HALF_SIZE) {
                    shotLag.merge(o, delay + dur, Math::max);
                }
            }
        }
        boolean tracking = !wind && t.getType() != TowerType.CANNON;
        String sfx = t.getType().key();
        boolean[] shotSound = {false};
        overFx.add((gg, now) -> {
            double age = now - start;
            if (age < 0) return true;
            if (!shotSound[0]) {
                shotSound[0] = true;
                SoundManager.get().play("towers/shoot/" + sfx, 110, 0.5);
            }
            double u = Math.min(1, age / dur);
            double fx = tracking ? target.getX() : ex, fy = tracking ? target.getY() - 18 : ey;
            double px = sx + (fx - sx) * u, py = sy + (fy - sy) * u;
            if (art.projectileArc) py -= Math.sin(Math.PI * u) * Math.min(90, reach * 0.35);
            if (u >= 1) {
                spawnHit(art, t.getType(), fx, fy);
                return false;
            }
            gg.save();
            gg.translate(px, py);
            if (art.projectileRotates) gg.rotate(Math.toDegrees(Math.atan2(fy - sy, fx - sx)));
            art.projectile.draw(gg, age, 0, 0, false);
            gg.restore();
            return true;
        });
    }

    private void spawnHit(TowerArt art, TowerType type, double x, double y) {
        double start = anim;
        overFx.add((gg, now) -> {
            if (art.hit.isFinished(now - start)) return false;
            art.hit.draw(gg, now - start, x, y, false);
            return true;
        });
        switch (type) {
            case CANNON -> SoundManager.get().play("towers/hit/cannon_explosion", 120, 0.6);
            case ARCHER, WIND -> { }                 // ไม่เล่นเสียงตอนโดน
            default -> SoundManager.get().play("towers/hit/" + type.key(), 120, 0.35);
        }
    }

    private void onEnemyDied(Enemy e) {
        SoundManager sound = SoundManager.get();
        EnemyArt art = EnemyArt.of(e.getAssetId());
        boolean flip = e.isFacingLeft();
        double x = e.getX(), y = e.getY(), start = anim;
        midFx.add((gg, now) -> {
            if (art.death.isFinished(now - start)) return false;
            art.death.draw(gg, now - start, x, y, flip);
            return true;
        });
        enemyViews.remove(e);
        sound.play("coin", 100, 0.3);
        coinPopup(x, y, e.getReward());
        if (e.hasEffect("curse")) {
            Sheet cg = TowerArt.curseGold();
            overFx.add((gg, now) -> {
                if (cg.isFinished(now - start)) return false;
                cg.draw(gg, now - start, x, y, false);
                return true;
            });
            sound.play("towers/curse_gold", 150, 0.5);
        }
        if (e.isBoss()) {
            sound.play("boss_die");
            sound.play("boss/" + Theme.bossSound(stage) + "_die");
        }
    }

    /** เหรียญที่ได้ ("+N" พร้อมไอคอนเหรียญ) ลอยขึ้นตรงที่มอนตาย แล้วจางหาย */
    private void coinPopup(double x, double y, int amount) {
        if (amount <= 0) return;
        double start = anim;
        String txt = "+" + amount;
        javafx.scene.image.Image coin = Theme.icon32("coin");
        overFx.add((gg, now) -> {
            double t = (now - start) / 1.0;
            if (t >= 1.0) return false;
            double a = t < 0.6 ? 1 : 1 - (t - 0.6) / 0.4;
            double rise = 34 * (1 - Math.pow(1 - Math.min(1, t * 1.6), 2));     // ลอยขึ้นเร็วแล้วช้าลง
            double w = Theme.width(Theme.jersey(26), txt);
            double left = x - (w + 22) / 2;
            double py = y - 46 - rise;
            gg.setGlobalAlpha(Math.max(0, a));
            gg.drawImage(coin, left, py - 11, 22, 22);
            Theme.text(gg, txt, left + 24, py, Theme.jersey(26), Theme.GOLD, TextAlignment.LEFT);
            gg.setGlobalAlpha(1);
            return true;
        });
    }

    private void onBaseHit(Enemy e) {
        SoundManager.get().play("base_hit", 80, 0.8);
        baseHitAt = time;
        lastHitCost = e.getLivesCost();
        double[] base = map.getBase();
        double bx = base[0], by = base[1] + 30, start = anim;
        Sheet burst = new Sheet(Art.img("/ui/fx/base_hit_burst.png"), 12, 112, 96, 56, 72, 12.5, false);
        overFx.add((gg, now) -> {
            if (burst.isFinished(now - start)) return false;
            burst.draw(gg, now - start, bx, by, false);
            return true;
        });
        double t0 = time;
        hudFx.add((gg, now) -> {
            double t = time - t0;
            if (t > 0.8) return false;
            Sheet hb = new Sheet(Art.img("/ui/fx/heart_break_32.png"), 10, 32, 32, 0, 0, 12.5, false);
            hb.draw(gg, t, 190, 6, false);
            if (t < 1.2) {
                double a = t < 0.6 ? 1 : 1 - (t - 0.6) / 0.6;
                double dy = Math.min(26, t / 1.2 * 26 * 1.6);
                gg.setGlobalAlpha(Math.max(0, a));
                Theme.text(gg, "-" + lastHitCost, 208, 50 + dy, Theme.jersey(34), Theme.RED, TextAlignment.CENTER);
                gg.setGlobalAlpha(1);
            }
            return true;
        });
    }

    // ================================================================ วาดแมพ

    private List<Tower> sortedTowers() {
        List<Tower> l = new ArrayList<>(session.getWorld().getTowers());
        l.sort(Comparator.comparingDouble(Tower::getY));
        return l;
    }

    private void drawMap() {
        g.save();
        g.beginPath();
        g.rect(0, MAP_Y, W, 640);
        g.clip();
        g.translate(0, MAP_Y);
        mapArt.drawBack(g, anim, 0, 0);

        drawSelectionAndHover();
        for (Tower t : sortedTowers()) drawTower(t);
        run(underFx);

        List<Enemy> enemies = visibleEnemies();
        enemies.sort(Comparator.comparingDouble(Enemy::getY));
        for (Enemy e : enemies) if (mapArt.isBehindFront(e.getX()) || !isAfterFront(e)) drawEnemy(e);
        run(midFx);
        mapArt.drawFront(g, anim, 0, 0);
        for (Enemy e : enemies) if (isAfterFront(e) && !mapArt.isBehindFront(e.getX())) drawEnemy(e);
        for (Enemy e : enemies) drawEnemyOverlay(e);
        run(overFx);
        g.restore();
        drawBossBar();
    }

    /** วาดศัตรูทับเลเยอร์หน้า (ปราสาท) เสมอ ยกเว้นแมพลมที่ศัตรูใน "ประตูพีระมิด" (x น้อย) ถูกวาดก่อน */
    private boolean isAfterFront(Enemy e) { return true; }

    private void run(List<Fx> list) {
        for (Fx fx : new ArrayList<>(list)) {          // เอฟเฟกต์อาจเพิ่มเอฟเฟกต์ใหม่ระหว่างวาด จึงวนบนสำเนา
            if (!fx.draw(g, anim)) list.remove(fx);
        }
    }

    private void drawSelectionAndHover() {
        Tower hoverTower = towerUnderMouse();
        if (selectedTower != null) range(selectedTower.getX(), selectedTower.getY(), selectedTower.getRangePixels());
        else if (hoverTower != null) range(hoverTower.getX(), hoverTower.getY(), hoverTower.getRangePixels());
        int spot = spotUnderMouse();
        if (shopSelection != null && spot >= 0 && session.towerAtSpot(spot) == null && !overlayUp()) {
            int[] s = map.getSpot(spot);
            double cx = s[0] * TILE + 32, cy = s[1] * TILE + 32;
            range(cx, cy, TowerCatalog.of(shopSelection).range() * TILE);
            TowerArt art = TowerArt.of(shopSelection);
            g.setGlobalAlpha(0.65);
            art.idle.drawFrame(g, (int) (anim / 0.08) % 8, s[0] * TILE, s[1] * TILE - 40, false, 0);
            g.setGlobalAlpha(1);
        }
    }

    /**
     * แสดงระยะยิงเป็นช่องสี่เหลี่ยม: ไฮไลต์ช่องที่ "กลางช่อง" อยู่ในรัศมีจริงของป้อม (วัดจากกลางป้อม เหมือนที่เกมวัดระยะ)
     * ช่องที่อยู่ขอบวงพอดีหรือแค่เฉี่ยวขอบไม่ไฮไลต์ กรอบจึงไม่ใหญ่เกินระยะยิงจริง
     * ช่องที่ป้อมตั้งอยู่ไม่ไฮไลต์
     */
    private void range(double cx, double cy, double r) {
        int own = (int) (cx / TILE), ownRow = (int) (cy / TILE);
        for (int c = 0; c < StageMap.COLS; c++) {
            for (int rw = 0; rw < StageMap.ROWS; rw++) {
                if (c == own && rw == ownRow) continue;
                if (!TileRange.containsTile(cx, cy, r, c, rw)) continue;
                g.setFill(Color.rgb(255, 255, 255, 0.18));
                g.fillRect(c * TILE, rw * TILE, TILE, TILE);
                g.setStroke(Color.rgb(255, 255, 255, 0.5));
                g.setLineWidth(2);
                g.strokeRect(c * TILE + 1, rw * TILE + 1, TILE - 2, TILE - 2);
            }
        }
    }

    private void drawTower(Tower t) {
        TowerArt art = TowerArt.of(t.getType());
        TowerView v = towerViews.computeIfAbsent(t, k -> new TowerView());
        double x = col(t) * TILE, y = row(t) * TILE - 40;
        double sinceBuild = anim - v.builtAt;
        if (sinceBuild < buildDuration(art)) return;     // ระหว่างสร้าง เอฟเฟกต์สร้างป้อมวาดอยู่ชั้นบนสุด (buildFx)
        double sinceAtk = anim - v.attackAt;
        if (sinceAtk < art.attack.getDuration()) art.attack.draw(g, sinceAtk, x, y, false);
        else art.idle.draw(g, anim, x, y, false);
    }

    private void drawEnemy(Enemy e) {
        EnemyArt art = EnemyArt.of(e.getAssetId());
        EnemyView v = enemyViews.computeIfAbsent(e, k -> new EnemyView(anim));
        double t = anim - v.born;
        boolean flip = e.isFacingLeft();
        double x = e.getX(), y = e.getY();
        if (v.enraged) {
            Sheet aura = EnemyArt.fx("orc_rage_aura");
            aura.draw(g, anim, x, y, false);
        }
        art.walk.draw(g, t, x, y, flip);
        if (e instanceof ShieldBearer sb && sb.hasShield() && art.shield != null) {
            art.shield.draw(g, t, x, y, flip);
            if (anim - v.shieldHitAt < 0.4 && art.shieldHit != null) art.shieldHit.draw(g, anim - v.shieldHitAt, x, y, flip);
        }
    }

    /** สถานะบนตัวศัตรู และหลอดเลือด (วาดทับเลเยอร์หน้า) */
    private void drawEnemyOverlay(Enemy e) {
        EnemyArt art = EnemyArt.of(e.getAssetId());
        double x = e.getX(), y = e.getY();
        if (e.hasEffect("burn")) TowerArt.burn().draw(g, anim, x, y - 24, false);
        if (e.hasEffect("slow")) TowerArt.chill().draw(g, anim, x, y - 20, false);
        if (e.hasEffect("curse")) TowerArt.curse().draw(g, anim, x + 14, y - 38, false);
        int stacks = 0;
        if (e.getEffect("poison") instanceof PoisonEffect pe) {
            stacks = pe.getStacks();
            TowerArt.poisonAura().drawFrame(g, (int) (anim / 0.08) % 6, x, y - 22, false, stacks - 1);
        }
        double top = y - art.walk.getPivotY() - 4;
        if (e.isBoss()) {                            // บอสใช้หลอดใหญ่ด้านบน แต่ยังโชว์ระดับพิษเหนือหัว
            if (stacks > 0) TowerArt.poisonBadge().drawFrameScaled(g, stacks - 1, x, top - 6, 1.7);
            return;
        }
        double pct = Math.max(0, Math.min(1, shownHp(e) / e.getMaxHp()));
        String fill = e instanceof ShieldBearer sb && sb.hasShield() ? "shield"
                : pct > 0.6 ? "green" : pct > 0.3 ? "yellow" : "red";
        double bx = Math.round(x - 24), by = Math.round(top - 10);
        g.drawImage(Art.img("/ui/bars/hp_frame.png"), bx, by);
        int w = Math.max(1, (int) Math.round(44 * pct));
        Image f = Art.img("/ui/bars/hp_fill_" + fill + ".png");
        g.drawImage(f, 0, 0, w, 6, bx + 2, by + 2, w, 6);
        if (stacks > 0) TowerArt.poisonBadge().drawFrameScaled(g, stacks - 1, x, by - 12, 1.7);   // ระดับพิษ 1-5 ใหญ่พออ่านง่าย
    }

    private void drawBossBar() {
        for (Enemy e : visibleEnemies()) {
            if (!e.isBoss()) continue;
            double pct = Math.max(0, Math.min(1, shownHp(e) / e.getMaxHp()));
            double bx = (W - 256) / 2.0, by = MAP_Y + 6;
            int w = Math.max(1, (int) Math.round(232 * pct));
            g.drawImage(Art.img("/ui/bars/boss_bar_frame.png"), bx, by);          // กรอบทึบ ต้องวาดก่อน
            g.drawImage(Art.img("/ui/bars/boss_bar_fill.png"), 0, 0, w, 8, bx + 24, by + 8, w, 8);   // แล้วค่อยวางแถบทับ
            Theme.text(g, e.getName(), W / 2.0, by + 36, Theme.pixelify(15), Theme.GOLD, TextAlignment.CENTER);
            return;
        }
    }

    // ================================================================ HUD

    private void plaque(double x, double w) {
        Theme.nine(g, Theme.med("hud/plaque.png"), x, 6, w, 32, 10);
    }

    private void drawHud() {
        Theme.nine(g, Theme.med("hud/hud_bar.png"), 0, 0, W, 44, 12);
        plaque(60, 106);
        Sheet coin = new Sheet(Art.img("/ui/anim/coin_spin_32.png"), 6, 32, 32, 0, 0, 8, true);
        coin.drawFrame(g, coin.frameAt(time), 64, 6, false, 0);
        Theme.text(g, String.valueOf(shownCoins()), 100, 23, Theme.jersey(28), Theme.CREAM, TextAlignment.LEFT);

        plaque(176, 102);
        boolean hit = time - baseHitAt < 0.1 * 6;
        Sheet heart = new Sheet(Art.img("/ui/anim/heart_beat_32.png"), 2, 32, 32, 0, 0, 3, true);
        heart.drawFrame(g, heart.frameAt(time), 180, 6, false, 0);
        Theme.text(g, session.getPlayer().getLives() + "/" + session.getPlayer().getMaxLives(), 214, 23,
                Theme.jersey(28), hit ? Theme.RED : Theme.CREAM, TextAlignment.LEFT);

        plaque(288, 122);
        g.drawImage(Theme.icon32("wave"), 292, 6);
        int shown = Math.max(1, session.getWaves().getWave());
        Theme.text(g, shown + "/" + WaveTemplate.WAVE_COUNT, 328, 23, Theme.jersey(28), Theme.CREAM, TextAlignment.LEFT);

        Theme.text(g, Theme.stageTitle(stage) + " · " + Theme.stageShortName(stage), 574, 23,
                Theme.jersey(30), Theme.CREAM, TextAlignment.CENTER);
        for (Fx fx : new ArrayList<>(hudFx)) if (!fx.draw(g, anim)) hudFx.remove(fx);
        // ขอบแดงตอนฐานถูกตี (10 เฟรม)
        double since = time - baseHitAt;
        if (since < 0.8) Theme.redEdge(g, 0, 0, W, H, 1 - since / 0.8);
    }

    // ================================================================ ร้านค้า

    private double slotX(int i) { return 96 + i * 92; }

    private static final int SLOT_Y = SHOP_Y + 14;

    private int slotUnderMouse() {
        for (int i = 0; i < SHOP_ORDER.length; i++) {
            if (mouseX >= slotX(i) && mouseX < slotX(i) + 80 && mouseY >= SLOT_Y && mouseY < SLOT_Y + 80) return i;
        }
        return -1;
    }

    private void drawShop() {
        Theme.nine(g, Theme.med("shop/shop_bar.png"), 0, SHOP_Y, W, 130, 12);
        g.drawImage(Theme.icon64("shop"), 14, SHOP_Y + 26, 48, 48);
        Theme.text(g, "SHOP", 38, SHOP_Y + 88, Theme.silk(13), Theme.GOLD, TextAlignment.CENTER);
        g.setStroke(Theme.DIVIDER);
        g.setLineWidth(2);
        g.strokeLine(78, SHOP_Y + 14, 78, SHOP_Y + 112);

        int coins = shownCoins();
        for (int i = 0; i < SHOP_ORDER.length; i++) {
            TowerType type = SHOP_ORDER[i];
            TowerStats st = TowerCatalog.of(type);
            boolean unlocked = ProgressStore.isTowerAvailable(type, stage);
            String state = !unlocked ? "locked" : type == shopSelection ? "selected"
                    : coins < st.price() ? "cant_afford" : "normal";
            double x = slotX(i);
            g.drawImage(Theme.med("shop/shop_slot_" + state + ".png"), x, SLOT_Y);
            Image icon = TowerArt.of(type).icon;
            if (!unlocked) g.setGlobalAlpha(0.35);
            g.drawImage(icon, x + 8, SLOT_Y + 8, 64, 64);
            g.setGlobalAlpha(1);
            if (!unlocked) g.drawImage(Theme.icon32("lock"), x + 24, SLOT_Y + 24);
            g.drawImage(Theme.icon32("coin"), x + 14, SLOT_Y + 84, 20, 20);
            Theme.text(g, String.valueOf(st.price()), x + 38, SLOT_Y + 94, Theme.jersey(24),
                    unlocked && coins < st.price() ? Theme.RED : Theme.GOLD, TextAlignment.LEFT);
        }

        WaveManager w = session.getWaves();
        String l1, l2 = "";
        switch (w.getState()) {
            case WAITING -> {
                int next = w.getWave() + 1;
                l1 = "Next: Wave " + next + "/" + WaveTemplate.WAVE_COUNT;
                if (w.getWave() > 0) l2 = "in " + (int) Math.ceil(w.getSecondsUntilNextWave()) + " s";
                else l2 = "Press Start";
            }
            case FINISHED -> l1 = "All waves done";
            default -> {
                l1 = "Wave " + w.getWave() + "/" + WaveTemplate.WAVE_COUNT;
                l2 = "Enemies: " + session.getWorld().aliveEnemyCount();
            }
        }
        Theme.text(g, l1, 900, SHOP_Y + 52, Theme.jersey(28), Theme.CREAM, TextAlignment.CENTER);
        Theme.text(g, l2, 900, SHOP_Y + 82, Theme.pixelify(17), Theme.GOLD, TextAlignment.CENTER);
    }

    // ================================================================ tooltip

    private static String fmt(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    private void drawTooltip() {
        if (overlayUp()) return;
        int slot = slotUnderMouse();
        TowerType type = null;
        double ax = 0, ay = SHOP_Y - 8;
        Tower hovered = null;
        if (slot >= 0) {
            type = SHOP_ORDER[slot];
            ax = Math.max(8, Math.min(W - 308, slotX(slot) - 8));
        } else {
            Tower t = towerUnderMouse();
            TowerView tv = t == null ? null : towerViews.get(t);
            boolean building = t != null && tv != null && anim - tv.builtAt < buildDuration(TowerArt.of(t.getType()));
            if (t != null && !building) {          // ไม่โชว์ป้ายขณะกำลังสร้าง ไม่งั้นบังเอฟเฟกต์สร้างป้อม
                type = t.getType();
                hovered = t;
                ax = Math.max(8, Math.min(W - 308, t.getX() - 150));
            }
        }
        if (type == null) return;
        TowerStats st = TowerCatalog.of(type);
        boolean locked = slot >= 0 && !ProgressStore.isTowerAvailable(type, stage);
        double w = 300, h = locked ? 196 : 172, y = ay - h;
        if (hovered != null) {
            // ป้ายอยู่เหนือป้อม ถ้าเหนือไม่พอให้ไปอยู่ใต้ป้อม (ต้องไม่ทับตัวป้อมที่ชี้อยู่)
            double cy = MAP_Y + hovered.getY();
            y = cy - 90 - h;
            if (y < MAP_Y + 4) y = cy + 36;
            y = Math.min(y, SHOP_Y - 4 - h);
        }
        Theme.nine(g, Theme.med("shop/tooltip.png"), ax, y, w, h, 12);
        Theme.text(g, st.name(), ax + 16, y + 28, Theme.jersey(32), Theme.CREAM, TextAlignment.LEFT);
        String[][] rows = {{"stat_damage", "Damage", fmt(st.damage())},
                {"stat_time", "Attack every", fmt(st.cooldown()) + " s"},
                {"stat_range", "Range", fmt(st.range()) + " cells"}};
        for (int i = 0; i < rows.length; i++) {
            double ry = y + 62 + i * 30;
            g.drawImage(Theme.icon32(rows[i][0]), ax + 14, ry - 16, 28, 28);
            Theme.text(g, rows[i][1], ax + 50, ry, Theme.pixelify(17), Theme.CREAM, TextAlignment.LEFT);
            Theme.text(g, rows[i][2], ax + w - 16, ry, Theme.jersey(26), Theme.CREAM, TextAlignment.RIGHT);
        }
        Theme.text(g, st.description(), ax + 16, y + 158, Theme.pixelify(13), Theme.GOLD, TextAlignment.LEFT);
        if (locked) {
            Stage owner = Stage.valueOf(type.name());
            Theme.text(g, "Clear " + Theme.stageTitle(owner) + " to unlock", ax + 16, y + 182,
                    Theme.pixelify(14), Theme.RED, TextAlignment.LEFT);
        }
    }

    // ================================================================ ป้ายประกาศ

    private void drawBanner() {
        double t = time - bannerStart;
        if (t < 0 || ended || lastWave == 0) return;
        if (!bossBanner) {
            if (t > 2.1) return;
            double alpha = t < 0.5 ? t / 0.5 : (t < 1.6 ? 1 : Math.max(0, 1 - (t - 1.6) / 0.5));
            double dy = t < 0.5 ? -30 * (1 - t / 0.5) : 0;
            g.setGlobalAlpha(alpha);
            Theme.nine(g, Theme.med("banners/scroll_parchment.png"), 282, 110 + dy, 460, 120, 72);
            g.drawImage(Theme.med("crests/wave_emblem.png"), 206, 134 + dy);
            g.drawImage(Theme.med("crests/wave_emblem.png"), 746, 134 + dy);
            Theme.textPlain(g, "Wave " + lastWave, W / 2.0, 170 + dy, Theme.jersey(58), Theme.BROWN, TextAlignment.CENTER);
            g.setGlobalAlpha(1);
            return;
        }
        // ธงบอส: คลี่ 0.64 s, กระแทก 0.48 s, ค้าง 1.44 s, ม้วนกลับ 0.56 s
        double total = 3.12;
        if (t > total) return;
        double unfurl = 0.64, hit = 0.48, hold = 1.44;
        double p = t < unfurl ? t / unfurl : (t > unfurl + hit + hold ? 1 - (t - unfurl - hit - hold) / 0.56 : 1);
        p = Math.max(0, Math.min(1, p));
        Image pennant = Theme.med("banners/pennant_boss.png");
        double h = Math.max(14, pennant.getHeight() * (1 - (1 - p) * (1 - p)));
        double px = (W - pennant.getWidth()) / 2, py = MAP_Y + 30;
        g.drawImage(pennant, 0, 0, pennant.getWidth(), h, px, py, pennant.getWidth(), h);
        double fade = t < unfurl ? 0 : (t < unfurl + 0.16 ? (t - unfurl) / 0.16
                : (t > unfurl + hit + hold ? Math.max(0, 1 - (t - unfurl - hit - hold) / 0.3) : 1));
        double glow = 0.8 + 0.2 * Math.sin(t * 8);
        if (p > 0.5) {
            g.setGlobalAlpha(Math.min(1, (p - 0.5) * 2) * glow);
            g.drawImage(Theme.med("crests/wave_emblem_boss.png"), W / 2.0 - 36, py + 34);
            g.setGlobalAlpha(1);
        }
        if (fade > 0) {
            g.setGlobalAlpha(fade);
            Theme.text(g, "BOSS WAVE", W / 2.0, py + 140, Theme.jersey(46), Theme.CREAM, TextAlignment.CENTER);
            Theme.nine(g, Theme.med("hud/plaque.png"), W / 2.0 - 190, py + pennant.getHeight() + 12, 380, 34, 10);
            Theme.textPlain(g, "The " + stage.bossName() + " approaches!", W / 2.0, py + pennant.getHeight() + 29, Theme.pixelify(16),
                    Theme.CREAM, TextAlignment.CENTER);
            g.setGlobalAlpha(1);
        }
        if (t >= unfurl && t < unfurl + hit) {
            double k = 1 - (t - unfurl) / hit;
            shake = Math.max(shake, 5 * k);
            Theme.redEdge(g, 0, MAP_Y, W, 640, k);
        } else if (t >= unfurl + hit && t < unfurl + hit + hold) {
            Theme.redEdge(g, 0, MAP_Y, W, 640, 0.25 + 0.15 * Math.sin(t * 6));
        }
    }

    // ================================================================ กล่อง Pause / Victory / Defeat

    private void dim() {
        g.setFill(Color.rgb(0, 0, 0, 0.55));
        g.fillRect(0, MAP_Y, W, 640);
        g.setFill(Color.rgb(0, 0, 0, 0.35));
        g.fillRect(0, 0, W, MAP_Y);
    }

    private void drawOverlays() {
        if (ended) {
            dim();
            if (session.getState() == GameSession.State.WON) drawWin(); else drawLose();
        } else if (paused()) {
            dim();
            Theme.nine(g, Theme.med("dialog/dialog_frame.png"), 297, 290, 430, 330, 28);
            Theme.nine(g, Theme.med("banners/scroll_parchment.png"), 312, 245, 400, 120, 72);
            Theme.textPlain(g, "Paused", W / 2.0, 306, Theme.jersey(52), Theme.BROWN, TextAlignment.CENTER);
        }
    }

    private void drawWin() {
        boolean last = stage.ordinal() == Stage.values().length - 1;
        Theme.nine(g, Theme.med("dialog/dialog_frame.png"), 297, 295, 430, 375, 28);
        g.drawImage(Theme.med("crests/crest_victory.png"), W / 2.0 - 72, 125);
        Theme.nine(g, Theme.med("banners/scroll_gold.png"), 312, 235, 400, 120, 72);
        Theme.textPlain(g, "Victory!", W / 2.0, 296, Theme.jersey(56), Theme.BROWN, TextAlignment.CENTER);
        drawStars(earnedStars, W / 2.0, 360, 44);
        TowerType tw = ProgressStore.towerOf(stage);
        if (newlyUnlocked) {
            g.drawImage(TowerArt.of(tw).icon, W / 2.0 - 120, 400, 34, 34);
            Theme.text(g, tw.getDisplayName() + " unlocked", W / 2.0 - 76, 418, Theme.pixelify(18), Theme.CREAM, TextAlignment.LEFT);
        } else {
            Theme.text(g, "Castle defended!", W / 2.0, 418, Theme.pixelify(18), Theme.CREAM, TextAlignment.CENTER);
        }
        Theme.text(g, last ? "All five cities are safe!" : Theme.stageTitle(Stage.values()[stage.ordinal() + 1]) + " is now open",
                W / 2.0, 448, Theme.pixelify(18), Theme.CREAM, TextAlignment.CENTER);
    }

    /** แถวดาว 3 ดวง (ดวงที่ได้เป็นสีทอง ที่เหลือเป็นดาวว่าง) ปรากฏทีละดวงในกล่องชนะ */
    private void drawStars(int got, double cx, double y, double size) {
        double gap = size + 10;
        double reveal = (time - endTime) / 0.35;              // ดาวแต่ละดวงเด้งขึ้นห่างกัน 0.35 วิ
        for (int i = 0; i < td.game.StarRating.MAX_STARS; i++) {
            double x = cx + (i - 1) * gap - size / 2;
            boolean lit = i < got && reveal >= i;
            double k = Math.min(1, Math.max(0, reveal - i));
            double pop = lit ? 1 + 0.35 * Math.sin(Math.PI * Math.min(1, k * 2)) : 1;
            double s = size * pop;
            g.drawImage(Theme.icon32(lit ? "star" : "star_empty"), x - (s - size) / 2, y - (s - size) / 2, s, s);
        }
    }

    private void drawLose() {
        Theme.nine(g, Theme.med("dialog/dialog_frame.png"), 297, 300, 430, 280, 28);
        g.drawImage(Theme.med("crests/crest_defeat.png"), W / 2.0 - 72, 130);
        Theme.nine(g, Theme.med("banners/scroll_crimson.png"), 312, 245, 400, 120, 72);
        Theme.textPlain(g, "Defeat", W / 2.0, 306, Theme.jersey(56), Theme.CREAM, TextAlignment.CENTER);
        Theme.text(g, "The castle has fallen...", W / 2.0, 400, Theme.pixelify(18), Theme.CREAM, TextAlignment.CENTER);
        if (!laughPlayed && time - endTime > 0.3) {
            laughPlayed = true;
            SoundManager.get().play("boss/" + Theme.bossSound(stage) + "_laugh", 0, 0.8);
        }
    }

    // ================================================================ เมาส์

    private int spotUnderMouse() {
        if (mouseY < MAP_Y || mouseY >= SHOP_Y) return -1;
        return map.spotIndexAt((int) (mouseX / TILE), (int) ((mouseY - MAP_Y) / TILE));
    }

    private Tower towerUnderMouse() {
        int spot = spotUnderMouse();
        return spot < 0 ? null : session.towerAtSpot(spot);
    }

    @Override
    protected void onClick(double x, double y) {
        if (overlayUp()) return;
        SoundManager sound = SoundManager.get();
        int slot = slotUnderMouse();
        if (slot >= 0) {
            TowerType type = SHOP_ORDER[slot];
            selectedTower = null;
            if (!ProgressStore.isTowerAvailable(type, stage)) {
                sound.play("towers/ui_invalid", 100, 0.6);
            } else {
                shopSelection = type == shopSelection ? null : type;
                sound.play("towers/ui_select", 60, 0.6);
            }
            return;
        }
        if (y >= MAP_Y && y < SHOP_Y) {
            int spot = spotUnderMouse();
            if (spot >= 0) {
                Tower existing = session.towerAtSpot(spot);
                if (existing != null) {
                    selectedTower = existing;
                    shopSelection = null;
                    sound.play("towers/ui_select", 60, 0.6);
                } else if (shopSelection != null) {
                    if (session.placeAt(spot, shopSelection)) {
                        // เสียงสร้างเล่นตอนได้รับเหตุการณ์ TOWER_PLACED
                    } else {
                        sound.play("towers/ui_invalid", 100, 0.6);
                        floatText("Not enough coins", x, y - 10);
                    }
                }
                return;
            }
        }
        selectedTower = null;
        shopSelection = null;
    }

    private void floatText(String s, double sx, double sy) {
        double t0 = time;
        hudFx.add((gg, now) -> {
            double t = time - t0;
            if (t > 1.0) return false;
            gg.setGlobalAlpha(1 - t);
            Theme.text(gg, s, sx, sy - t * 24, Theme.pixelify(16), Theme.RED, TextAlignment.CENTER);
            gg.setGlobalAlpha(1);
            return true;
        });
    }
}
