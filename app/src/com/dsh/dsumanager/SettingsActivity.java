package com.dsh.dsumanager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONObject;

/** DSU Manager 2.0 应用设置 */
public class SettingsActivity extends Activity {

    private ThemeUtil.Palette P;
    private boolean dark;
    private LinearLayout content, slotBox;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler ui = new Handler(Looper.getMainLooper());

    private DsuManager.State state = new DsuManager.State();
    private boolean rootMode = false;
    private boolean shizukuMode = false;
    private boolean inDsu = false;
    private String activeSlot = "";
    private final ArrayList<String> slotOrder = new ArrayList<>();
    private boolean monetSnapshot;
    private int seedSnapshot;
    private boolean darkSnapshot;
    private String langSnapshot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        monetSnapshot = AppPrefs.monet(this);
        seedSnapshot = AppPrefs.seedColor(this);
        darkSnapshot = ThemeUtil.isDark(this);
        langSnapshot = I18n.languageCode(this);
        P = ThemeUtil.palette(this);
        dark = ThemeUtil.isDark(this);
        buildUi();
        loadSlotOrder();
        // 用缓存立即渲染槽位，避免进入设置后等待
        DsuManager.State cached = DsuManager.getCached();
        if (cached != null) {
            state = cached;
            activeSlot = cached.activeSlot;
            rootMode = cached.loadOk;
            renderSlots();
        }
        detectEnv();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!I18n.languageCode(this).equals(langSnapshot)) { recreate(); return; }
        if (AppPrefs.monet(this) != monetSnapshot || AppPrefs.seedColor(this) != seedSnapshot) {
            recreate();
            return;
        }
        // 系统深色 / 浅色切换后立即重建界面，不重新检测 DSU 槽
        if (ThemeUtil.isDark(this) != darkSnapshot) {
            applyThemeNow();
            return;
        }
        detectEnv();
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (ThemeUtil.isDark(this) != darkSnapshot) applyThemeNow();
    }

    /** 深色 / 浅色切换：只用当前缓存的槽状态重建界面，不重新检测 DSU 槽。 */
    private void applyThemeNow() {
        darkSnapshot = ThemeUtil.isDark(this);
        langSnapshot = I18n.languageCode(this);
        P = ThemeUtil.palette(this);
        dark = darkSnapshot;
        buildUi();
        renderSlots();
    }

    // ---------------- UI 基础 ----------------

    private int dp(float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private GradientDrawable rounded(int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(radiusDp));
        d.setColor(color);
        return d;
    }

    private GradientDrawable roundedStroke(int color, float radiusDp, int stroke, int strokeDp) {
        GradientDrawable d = rounded(color, radiusDp);
        d.setStroke(dp(strokeDp), stroke);
        return d;
    }

    private RippleDrawable rippleBg(int color, float radiusDp) {
        return new RippleDrawable(ColorStateList.valueOf(withAlpha(P.onSurface, 40)), rounded(color, radiusDp), null);
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private TextView text(String s, float size, int color, boolean medium) {
        TextView t = new TextView(this);
        t.setText(I18n.t(this, s));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        t.setTextColor(color);
        t.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        return t;
    }

    private TextView button(String s, int fg, int bg, View.OnClickListener l) {
        TextView t = text(s, 13f, fg, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(rippleBg(bg, 100));
        t.setPadding(dp(12), dp(8), dp(12), dp(8));
        t.setClickable(true);
        t.setOnClickListener(l);
        return t;
    }

    private LinearLayout card(int bg) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(rounded(bg, 24));
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        return c;
    }

    private LinearLayout.LayoutParams cardParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        return lp;
    }

    private View gap(int d) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(d), dp(1)));
        return v;
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(P.surface);
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setClipToPadding(false);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(20), dp(20), dp(40));
        sv.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(sv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = text("‹", 30f, P.onSurface, true);
        back.setGravity(Gravity.CENTER);
        back.setClickable(true);
        back.setOnClickListener(v -> finish());
        head.addView(back, new LinearLayout.LayoutParams(dp(44), dp(44)));
        head.addView(text("应用设置", 24f, P.onSurface, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        content.addView(head);

        slotBox = new LinearLayout(this);
        slotBox.setOrientation(LinearLayout.VERTICAL);
        content.addView(slotBox);

        content.addView(appearanceCard(), cardParams());
        content.addView(installCard(), cardParams());
        content.addView(backupCard(), cardParams());
        content.addView(aboutCard(), cardParams());

        Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        if (!dark) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        w.getDecorView().setSystemUiVisibility(flags);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = insets.getInsets(WindowInsets.Type.statusBars()).top;
            content.setPadding(dp(20), top + dp(14), dp(20), dp(40));
            return insets;
        });
        setContentView(root);
    }

    // ---------------- 槽位管理 ----------------

    private void detectEnv() {
        io.execute(() -> {
            boolean su = RootShell.findSu() != null;
            boolean rootOk = false;
            if (su && !"native".equals(AppPrefs.installDomain(this))) {
                RootShell.Result id = RootShell.runRoot("id", 20);
                rootOk = id.ok() && id.out.contains("uid=0");
            }
            boolean shizuku = false, shizukuPerm = false;
            if (!rootOk) {
                shizuku = ShizukuHelper.ping();
                shizukuPerm = shizuku && ShizukuHelper.hasPermission();
                if (shizuku && !shizukuPerm) ShizukuHelper.requestPermission(81);
            }
            final boolean fRoot = rootOk;
            final boolean fShizuku = shizukuPerm;
            final boolean fInDsu = EnvDetector.isDsu();
            DsuManager.State st;
            if (fRoot) st = DsuManager.load();
            else if (fShizuku) st = DsuManager.loadViaShizuku();
            else st = new DsuManager.State();
            final DsuManager.State fs = st;
            ui.post(() -> {
                rootMode = fRoot;
                shizukuMode = !fRoot && fShizuku;
                inDsu = fInDsu;
                state = fs;
                activeSlot = state.activeSlot;
                renderSlots();
            });
        });
    }

    private void loadSlotOrder() {
        slotOrder.clear();
        for (String n : AppPrefs.slotOrder(this).split(",")) {
            n = n.trim();
            if (!n.isEmpty()) slotOrder.add(n);
        }
    }

    private void saveSlotOrder() {
        StringBuilder sb = new StringBuilder();
        for (String n : slotOrder) {
            if (sb.length() > 0) sb.append(',');
            sb.append(n);
        }
        AppPrefs.setSlotOrder(this, sb.toString());
    }

    private ArrayList<DsuManager.Slot> orderedSlots() {
        ArrayList<DsuManager.Slot> list = new ArrayList<>(state.slots);
        final ArrayList<DsuManager.Slot> orig = new ArrayList<>(state.slots);
        Collections.sort(list, (a, b) -> {
            int ia = slotOrder.indexOf(a.name), ib = slotOrder.indexOf(b.name);
            if (ia < 0 && ib < 0) return orig.indexOf(a) - orig.indexOf(b);
            if (ia < 0) return 1;
            if (ib < 0) return -1;
            return ia - ib;
        });
        return list;
    }

    private void renderSlots() {
        slotBox.removeAllViews();
        LinearLayout c = card(P.surfaceContainer);
        c.addView(text("槽位管理", 16f, P.onSurface, true));
        TextView tip = text(rootMode
                ? "上移 / 下移调整卡片顺序（会保存）；重命名、调整 userdata 大小也在这里。"
                : (shizukuMode ? "Shizuku 只读模式：可查看槽位，管理操作需要 Root。"
                : "当前无 Root 权限，槽位管理不可用。"), 12f, P.onSurfaceVariant, false);
        tip.setPadding(0, dp(6), 0, dp(8));
        c.addView(tip);
        if ((rootMode || shizukuMode) && !state.slots.isEmpty()) {
            for (DsuManager.Slot s : orderedSlots()) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(0, dp(10), 0, dp(10));
                LinearLayout title = new LinearLayout(this);
                title.setGravity(Gravity.CENTER_VERTICAL);
                title.addView(text(s.name, 16f, P.onSurface, true),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                if (s.name.equals(activeSlot) && inDsu) {
                    TextView chip = text("运行中", 11f, Color.WHITE, true);
                    chip.setBackground(rounded(P.success, 100));
                    chip.setPadding(dp(9), dp(3), dp(9), dp(3));
                    title.addView(chip);
                }
                row.addView(title);
                TextView meta = text("占用 " + DsuManager.fmtBytes(s.totalKB * 1024), 11f, P.onSurfaceVariant, false);
                meta.setPadding(0, dp(4), 0, dp(6));
                row.addView(meta);
                LinearLayout act = new LinearLayout(this);
                if (rootMode) {
                    act.addView(button("上移", P.primary, withAlpha(P.primary, 26), v -> moveSlot(s, -1)));
                    act.addView(gap(8));
                    act.addView(button("下移", P.primary, withAlpha(P.primary, 26), v -> moveSlot(s, 1)));
                    act.addView(gap(8));
                    act.addView(button("重命名", P.onSurface, withAlpha(P.onSurface, 22), v -> rename(s)));
                    act.addView(gap(8));
                    act.addView(button("调大小", P.onSecondaryContainer, P.secondaryContainer, v -> resize(s)));
                } else {
                    act.addView(text("只读", 11f, P.onSurfaceVariant, false));
                }
                row.addView(act);
                c.addView(row);
            }
        } else if (rootMode || shizukuMode) {
            c.addView(text("还没有 DSU 槽", 12f, P.onSurfaceVariant, false));
        }
        slotBox.addView(c, cardParams());
    }

    private void moveSlot(DsuManager.Slot s, int dir) {
        ArrayList<DsuManager.Slot> ordered = orderedSlots();
        int idx = -1;
        for (int i = 0; i < ordered.size(); i++) if (ordered.get(i).name.equals(s.name)) { idx = i; break; }
        if (idx < 0) return;
        int to = idx + dir;
        if (to < 0 || to >= ordered.size()) { toast(dir < 0 ? "已经在最前面" : "已经在最后面"); return; }
        slotOrder.clear();
        for (DsuManager.Slot x : ordered) slotOrder.add(x.name);
        Collections.swap(slotOrder, idx, to);
        saveSlotOrder();
        renderSlots();
    }

    private void rename(DsuManager.Slot s) {
        if (inDsu && s.name.equals(activeSlot)) { toast("不能重命名正在运行的系统"); return; }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24), dp(24), dp(24), dp(8));
        box.addView(text("重命名槽 " + s.name, 24f, P.onSurface, true));
        EditText in = new EditText(this);
        in.setText(s.name);
        in.setSingleLine(true);
        in.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        in.setTextColor(P.onSurface);
        in.setBackground(roundedStroke(P.surfaceVariant, 12, P.outline, 1));
        in.setPadding(dp(12), dp(8), dp(12), dp(8));
        box.addView(in);
        AlertDialog dlg = new M3Dialog.Builder(this)
                .setView(box)
                .setNegativeButton("取消", null)
                .setPositiveButton("重命名", null)
                .create();
        dlg.setOnShowListener(d -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String n = in.getText().toString().trim();
            if (n.equals(s.name)) { dlg.dismiss(); return; }
            if (!n.matches("[A-Za-z0-9_]+")) { toast("槽名只能用字母/数字/下划线"); return; }
            dlg.dismiss();
            runOp("正在重命名", "移动镜像与元数据…", () -> {
                RootShell.Result r = DsuManager.renameSlot(s.name, n);
                if (!(r.ok() && r.out.contains("RENAMED_OK"))) throw new RuntimeException("重命名失败");
                int i = slotOrder.indexOf(s.name);
                if (i >= 0) { slotOrder.set(i, n); saveSlotOrder(); }
            });
        }));
        dlg.show();
    }

    private void resize(DsuManager.Slot s) {
        if (inDsu && s.name.equals(activeSlot)) { toast("不能调整正在运行的系统"); return; }
        io.execute(() -> {
            long[] u = DsuManager.slotUsage(s.name);
            ui.post(() -> {
                double gb = u[1] / 1024.0 / 1024.0 / 1024.0;
                int def = (int) Math.max(1, Math.min(256, Math.round(gb)));
                LinearLayout box = new LinearLayout(this);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setPadding(dp(24), dp(24), dp(24), dp(8));
                box.addView(text("调整数据大小", 24f, P.onSurface, true));
                TextView info = text("槽：" + s.name
                        + "\n当前 userdata：" + (gb < 0.1 ? "未知" : String.format(Locale.US, "%.1f GB", gb))
                        + "\n系统镜像：" + DsuManager.fmtBytes(u[0] + u[2])
                        + "\n\n会重建 userdata，清空该 DSU 里的数据；系统镜像保留。", 12f, P.onSurfaceVariant, false);
                info.setPadding(0, dp(8), 0, dp(12));
                box.addView(info);
                box.addView(text("新的 userdata 大小（GB）", 12f, P.onSurfaceVariant, false));
                EditText gbIn = new EditText(this);
                gbIn.setText(String.valueOf(def));
                gbIn.setInputType(InputType.TYPE_CLASS_NUMBER);
                gbIn.setSingleLine(true);
                gbIn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                gbIn.setTextColor(P.onSurface);
                gbIn.setBackground(roundedStroke(P.surfaceVariant, 12, P.outline, 1));
                gbIn.setPadding(dp(12), dp(8), dp(12), dp(8));
                box.addView(gbIn);
                AlertDialog dlg = new M3Dialog.Builder(this)
                        .setView(box)
                        .setNegativeButton("取消", null)
                        .setPositiveButton("重建", (d, w) -> {
                            int n;
                            try { n = Integer.parseInt(gbIn.getText().toString().trim()); }
                            catch (Exception e) { n = def; }
                            if (n < 1) n = 1;
                            if (n > 256) n = 256;
                            final int fn = n;
                            runOp("正在重建 userdata", "复制 system 镜像并重建 userdata…", () -> {
                                RootShell.Result r = DsuManager.resizeUserdata(s.name,
                                        (long) fn * 1024L * 1024L * 1024L);
                                if (!(r.out.contains("RESIZE_OK") || r.ok()))
                                    throw new RuntimeException("调整失败");
                            });
                        })
                        .create();
                dlg.show();
            });
        });
    }

    private void runOp(String title, String working, Runnable task) {
        ProgressBar pb = new ProgressBar(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24), dp(24), dp(24), dp(20));
        box.addView(text(title, 24f, P.onSurface, true));
        TextView wt = text(working, 13f, P.onSurfaceVariant, false);
        wt.setPadding(0, dp(6), 0, dp(14));
        box.addView(wt);
        box.addView(pb);
        AlertDialog dlg = new M3Dialog.Builder(this).setView(box).setCancelable(false).create();
        dlg.show();
        io.execute(() -> {
            String err = null;
            try { task.run(); } catch (Throwable t) { err = String.valueOf(t.getMessage()); }
            final String fe = err;
            ui.post(() -> {
                try { dlg.dismiss(); } catch (Exception ignored) { }
                if (fe != null) toast("失败："+ fe);
                detectEnv();
            });
        });
    }

    // ---------------- 设置卡片 ----------------

    private static final String[] COLOR_NAMES = {
            "跟随系统（莫奈取色）", "默认紫色", "蓝色", "绿色", "青色",
            "橙色", "红色", "粉色"
    };
    private static final int[] COLOR_VALUES = {
            0, 0, 0xFF1565C0, 0xFF2E7D32, 0xFF00838F,
            0xFFEF6C00, 0xFFC62828, 0xFFAD1457
    };

    private String themeSummary() {
        if (AppPrefs.seedColor(this) == 0) {
            return AppPrefs.monet(this) && ThemeUtil.isDynamicSupported(this)
                    ? "跟随系统（莫奈）" : "默认紫色";
        }
        int seed = AppPrefs.seedColor(this);
        for (int i = 2; i < COLOR_VALUES.length; i++) {
            if (COLOR_VALUES[i] == seed) return COLOR_NAMES[i];
        }
        return String.format(Locale.US, "自定义颜色 #%06X", seed & 0xFFFFFF);
    }

    private LinearLayout appearanceCard() {
        LinearLayout c = card(P.surfaceContainer);
        c.addView(text("外观", 16f, P.onSurface, true));
        c.addView(settingRow("主题色", themeSummary(), v -> showThemeDialog()));
        c.addView(settingRow("语言", I18n.languageSummary(this), v -> showLanguageDialog()));
        return c;
    }

    private LinearLayout installCard() {
        LinearLayout c = card(P.surfaceContainer);
        c.addView(text("安装", 16f, P.onSurface, true));
        c.addView(switchRow("显示安装细节", "安装时实时显示详细日志",
                AppPrefs.showInstallDetails(this), v -> AppPrefs.setShowInstallDetails(this, v)));
        c.addView(settingRow("安装域",
                "native".equals(AppPrefs.installDomain(this)) ? "原生安装（免 Root）" : "软件安装（需 Root）",
                v -> showDomainDialog()));
        c.addView(settingRow("文件选择方式", pickerSourceSummary(), v -> showPickerSourceDialog()));
        TextView hint = text(EnvDetector.hasShizuku(this)
                ? "已集成 Shizuku SDK：安装域选择「原生安装」即使用无 Root 模式，通过 Shizuku 授权只读查看槽位并免 Root 安装单个 system.img；启停/删除仍需 Root。"
                : "安装 Shizuku 并授权后，安装域选择「原生安装」即使用无 Root 模式，可只读查看槽位并免 Root 安装单个 system.img；启停/删除仍需 Root。",
                11f, P.onSurfaceVariant, false);
        hint.setPadding(dp(4), dp(6), dp(4), 0);
        c.addView(hint);
        return c;
    }

    private LinearLayout backupCard() {
        LinearLayout c = card(P.surfaceContainer);
        c.addView(text("DSU 备份", 16f, P.onSurface, true));
        TextView t = text("备份包含系统镜像与 userdata，保存到 Download/DSUManager/backups",
                11f, P.onSurfaceVariant, false);
        t.setPadding(0, dp(6), 0, 0);
        c.addView(t);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0, dp(10), 0, 0);
        actions.addView(actionButton("备份槽位", P.onPrimary, P.primary, v -> showBackupSlotPicker()));
        actions.addView(gap(dp(8)));
        actions.addView(actionButton("恢复备份", P.onPrimaryContainer, P.primaryContainer,
                v -> showRestorePicker()));
        c.addView(actions);
        return c;
    }

    private TextView actionButton(String s, int fg, int bg, View.OnClickListener l) {
        TextView t = text(s, 13f, fg, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(rippleBg(bg, 100));
        t.setPadding(dp(14), dp(9), dp(14), dp(9));
        t.setClickable(true);
        t.setOnClickListener(l);
        return t;
    }

    private void showBackupSlotPicker() {
        io.execute(() -> {
            if (!rootNow()) { ui.post(() -> toast("需要 Root 权限")); return; }
            if (EnvDetector.isDsu()) { ui.post(() -> toast("请在主系统中备份")); return; }
            final DsuManager.State st = DsuManager.load();
            if (st.slots.isEmpty()) { ui.post(() -> toast("没有可备份的槽位")); return; }
            ui.post(() -> {
                String[] items = new String[st.slots.size()];
                for (int i = 0; i < st.slots.size(); i++) {
                    DsuManager.Slot s = st.slots.get(i);
                    items[i] = s.name
                            + (s.name.equals(st.activeSlot) ? "（活动中）" : "")
                            + "　·　" + DsuManager.fmtBytes(s.totalKB * 1024);
                }
                ThemeUtil.applyDialogTheme(this);
                new M3Dialog.Builder(this)
                        .setTitle("选择要备份的槽位")
                        .setItems(items, (d, which) -> confirmBackup(st.slots.get(which).name))
                        .setNegativeButton("取消", null)
                        .show();
            });
        });
    }

    /** 点击时实时判断 root，避免界面初始化早于授权导致按钮失效。 */
    private boolean rootNow() {
        RootShell.Result r = RootShell.runRoot("id", 20);
        return r != null && r.ok() && r.out.contains("uid=0");
    }

    private void confirmBackup(String slot) {
        long kb = 0;
        for (DsuManager.Slot s : state.slots) if (s.name.equals(slot)) kb = s.totalKB;
        String size = kb > 0 ? DsuManager.fmtBytes(kb * 1024) : "未知";
        ThemeUtil.applyDialogTheme(this);
        new M3Dialog.Builder(this)
                .setTitle("备份「" + slot + "」？")
                .setMessage("包含系统镜像与 userdata，占用约 " + size + "。\n"
                        + "保存到 Download/DSUManager/backups/，备份期间请勿断电。")
                .setNegativeButton("取消", null)
                .setPositiveButton("开始备份", (d, w) -> runBackup(slot))
                .show();
    }

    private void runBackup(String slot) {
        final ProgressUi pui = new ProgressUi("正在备份 " + slot, "准备中…", () -> DsuBackup.cancel());
        io.execute(() -> {
            RootShell.Result r = DsuBackup.backup(slot, pui);
            pui.dismiss();
            final String out = r == null ? "" : r.out;
            ui.post(() -> {
                if (out.contains("BACKUP_OK")) {
                    String dir = "";
                    for (String line : out.split("\n")) {
                        if (line.trim().startsWith("BACKUP_OK ")) {
                            dir = line.trim().substring("BACKUP_OK ".length()).trim();
                        }
                    }
                    ThemeUtil.applyDialogTheme(this);
                    new M3Dialog.Builder(this)
                            .setTitle("备份完成")
                            .setMessage(dir.replace("/data/media/0/", "/sdcard/"))
                            .setPositiveButton("知道了", null)
                            .show();
                } else if (out.contains("CANCELLED")) {
                    toast("已取消备份");
                } else {
                    showOpFail(out);
                }
            });
        });
    }

    private void showRestorePicker() {
        io.execute(() -> {
            if (!rootNow()) { ui.post(() -> toast("需要 Root 权限")); return; }
            if (EnvDetector.isDsu()) { ui.post(() -> toast("请在主系统中恢复")); return; }
            final ArrayList<DsuBackup.Backup> list = DsuBackup.list();
            ui.post(() -> {
                if (list.isEmpty()) { toast("还没有备份"); return; }
                String[] items = new String[list.size()];
                for (int i = 0; i < list.size(); i++) items[i] = list.get(i).display();
                ThemeUtil.applyDialogTheme(this);
                new M3Dialog.Builder(this)
                        .setTitle("选择要恢复的备份")
                        .setItems(items, (d, which) -> confirmRestore(list.get(which)))
                        .setNegativeButton("取消", null)
                        .show();
            });
        });
    }

    private void confirmRestore(DsuBackup.Backup b) {
        final String slot = b.slot.isEmpty() ? b.name : b.slot;
        ThemeUtil.applyDialogTheme(this);
        new M3Dialog.Builder(this)
                .setTitle("恢复到「" + slot + "」？")
                .setMessage("会覆盖该槽现有的系统镜像与 userdata，不可撤销。\n"
                        + "备份大小：" + DsuManager.fmtBytes(b.kb * 1024))
                .setNegativeButton("取消", null)
                .setPositiveButton("覆盖恢复", (d, w) -> runRestore(b, slot))
                .show();
    }

    private void runRestore(DsuBackup.Backup b, String slot) {
        final ProgressUi pui = new ProgressUi("正在恢复到 " + slot, "准备中…", () -> DsuBackup.cancel());
        io.execute(() -> {
            RootShell.Result r = DsuBackup.restore(b.dir, slot, pui);
            pui.dismiss();
            final String out = r == null ? "" : r.out;
            ui.post(() -> {
                if (out.contains("RESTORE_OK")) {
                    detectEnv();
                    ThemeUtil.applyDialogTheme(this);
                    new M3Dialog.Builder(this)
                            .setTitle("恢复完成")
                            .setMessage("是否现在启用「" + slot + "」并重启？")
                            .setNegativeButton("稍后", null)
                            .setPositiveButton("启用并重启", (d, w) -> bootAfterRestore(slot))
                            .show();
                } else if (out.contains("CANCELLED")) {
                    toast("已取消恢复");
                } else {
                    showOpFail(out);
                }
            });
        });
    }

    private void bootAfterRestore(String slot) {
        io.execute(() -> {
            RootShell.Result r = DsuManager.enableOnce(slot);
            if (r == null || !r.ok()) {
                ui.post(() -> toast("启用失败：" + (r == null ? "无返回" : r.out.trim())));
                return;
            }
            DsuManager.bootMainSystem(inDsu);
        });
    }

    private void showOpFail(String out) {
        String reason = "未知错误";
        if (out.contains("ERR_NO_DATA")) reason = "找不到该槽的镜像目录";
        else if (out.contains("ERR_NO_SPACE")) reason = "存储空间不足";
        else if (out.contains("ERR_NO_BACKUP")) reason = "备份目录不存在";
        else if (out.contains("ERR_INCOMPLETE")) reason = "该备份不完整，无法使用";
        else if (out.contains("ERR_MKDIR") || out.contains("ERR_TMP")) reason = "无法创建备份目录";
        else if (out.contains("ERR_CP_DATA")) reason = "复制镜像失败";
        else if (out.contains("ERR_RENAME")) reason = "重命名备份目录失败";
        String tail = out == null ? "" : out.trim();
        if (tail.length() > 800) tail = tail.substring(tail.length() - 800);
        ThemeUtil.applyDialogTheme(this);
        new M3Dialog.Builder(this)
                .setTitle("操作失败")
                .setMessage(reason + "\n\n" + tail)
                .setPositiveButton("关闭", null)
                .show();
    }

    /** 备份 / 恢复进度弹窗。 */
    private final class ProgressUi implements DsuBackup.Progress {
        private final AlertDialog dlg;
        private final TextView status;
        private final TextView logView;
        private final StringBuilder logBuf = new StringBuilder();

        ProgressUi(String title, String initStatus, Runnable cancelAction) {
            LinearLayout box = new LinearLayout(SettingsActivity.this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(24), dp(24), dp(24), dp(16));
            box.addView(text(title, 24f, P.onSurface, true));
            status = text(initStatus, 13f, P.onSurfaceVariant, false);
            status.setPadding(0, dp(8), 0, dp(8));
            box.addView(status);
            logView = text("", 10f, P.onSurfaceVariant, false);
            logView.setTypeface(Typeface.MONOSPACE);
            ScrollView sv = new ScrollView(SettingsActivity.this);
            sv.addView(logView);
            box.addView(sv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(120)));
            dlg = new M3Dialog.Builder(SettingsActivity.this)
                    .setView(box)
                    .setNegativeButton("取消", (d, w) -> cancelAction.run())
                    .create();
            dlg.setCancelable(false);
            dlg.show();
        }

        @Override
        public void onLine(String line) {
            if (line == null || line.isEmpty()) return;
            final String l = line;
            ui.post(() -> {
                logBuf.append(l).append('\n');
                if (logBuf.length() > 8000) logBuf.delete(0, logBuf.length() - 8000);
                logView.setText(logBuf.toString());
            });
        }

        @Override
        public void onProgress(long doneKB, long totalKB) {
            final String s = totalKB > 0
                    ? "已复制 " + DsuManager.fmtBytes(doneKB * 1024)
                        + " / " + DsuManager.fmtBytes(totalKB * 1024)
                    : "已复制 " + DsuManager.fmtBytes(doneKB * 1024);
            ui.post(() -> status.setText(I18n.t(SettingsActivity.this, s)));
        }

        void dismiss() {
            ui.post(() -> {
                try {
                    if (dlg.isShowing()) dlg.dismiss();
                } catch (Throwable ignored) { }
            });
        }
    }

    private LinearLayout aboutCard() {
        LinearLayout c = card(P.surfaceContainer);
        c.addView(text("关于", 16f, P.onSurface, true));
        c.addView(text("DSU Manager v3.0", 12f, P.onSurfaceVariant, false));
        c.addView(settingRow("更新日志", "1.0 → 3.0", v -> showChangelog()));
        c.addView(settingRow("检查更新", "当前 v" + currentVersionName(), v -> checkUpdate()));
        c.addView(settingRow("GitHub 仓库", "github.com/XZY-01/DSUManager",
                v -> openUrl("https://github.com/XZY-01/DSUManager")));
        c.addView(devRow("XZY", "酷安主页", "https://www.coolapk.com/u/28096321", R.drawable.dev_xzy));
        c.addView(devRow("大肥鱼", "DeepSeek 官网", "https://www.deepseek.com/", R.drawable.dev_dfy));
        return c;
    }

    private View settingRow(String title, String value, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(12), dp(4), dp(12));
        row.setClickable(true);
        row.setBackground(rippleBg(Color.TRANSPARENT, 18));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(text(title, 14f, P.onSurface, true));
        col.addView(text(value, 11f, P.primary, false));
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text("›", 18f, P.onSurfaceVariant, false));
        row.setOnClickListener(click);
        return row;
    }

    private View devRow(String name, String desc, String url, int avatarRes) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(10), dp(4), dp(10));
        row.setClickable(true);
        row.setBackground(rippleBg(Color.TRANSPARENT, 18));

        ImageView iv = new ImageView(this);
        iv.setImageBitmap(circleCrop(avatarRes));
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.OVAL);
        ring.setStroke(dp(2), P.primary);
        ring.setColor(Color.TRANSPARENT);
        iv.setBackground(ring);
        iv.setPadding(dp(3), dp(3), dp(3), dp(3));
        row.addView(iv, new LinearLayout.LayoutParams(dp(52), dp(52)));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(14), 0, 0, 0);
        col.addView(text(name, 14f, P.onSurface, true));
        col.addView(text(desc, 11f, P.onSurfaceVariant, false));
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text("›", 18f, P.onSurfaceVariant, false));
        row.setOnClickListener(v -> openUrl(url));
        return row;
    }

    private Bitmap circleCrop(int resId) {
        Bitmap src = BitmapFactory.decodeResource(getResources(), resId);
        if (src == null) return null;
        int size = Math.min(src.getWidth(), src.getHeight());
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        BitmapShader shader = new BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        Matrix m = new Matrix();
        float scale = (float) size / Math.min(src.getWidth(), src.getHeight());
        m.setScale(scale, scale);
        m.postTranslate((size - src.getWidth() * scale) / 2f, (size - src.getHeight() * scale) / 2f);
        shader.setLocalMatrix(m);
        paint.setShader(shader);
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint);
        return out;
    }

    private View switchRow(String title, String desc, boolean checked, SwitchCallback cb) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(10), dp(4), dp(10));
        row.setBackground(rippleBg(Color.TRANSPARENT, 18));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(text(title, 14f, P.onSurface, true));
        col.addView(text(desc, 11f, P.onSurfaceVariant, false));
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Toggle toggle = new Toggle(P);
        toggle.setChecked(checked);
        toggle.setClickable(false);
        toggle.setFocusable(false);
        row.addView(toggle, new LinearLayout.LayoutParams(dp(52), dp(32)));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> {
            boolean now = !toggle.checked;
            toggle.setChecked(now);
            cb.onChanged(now);
        });
        return row;
    }

    private interface SwitchCallback {
        void onChanged(boolean checked);
    }

    private class Toggle extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean checked;
        private final int on, off, thumbOn, thumbOff;

        Toggle(ThemeUtil.Palette p) {
            super(SettingsActivity.this);
            on = p.primary;
            off = p.surfaceVariant;
            thumbOn = p.onPrimary;
            thumbOff = p.onSurfaceVariant;
        }

        void setChecked(boolean v) {
            checked = v;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), r = h / 2f;
            Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);
            t.setColor(checked ? on : off);
            canvas.drawRoundRect(0, 0, w, h, r, r, t);
            Paint th = new Paint(Paint.ANTI_ALIAS_FLAG);
            th.setColor(checked ? thumbOn : thumbOff);
            canvas.drawCircle(checked ? w - r : r, h / 2f, r - dp(3), th);
        }
    }

    private void showLanguageDialog() {
        final String[] codes = I18n.languageCodes();
        String[] items = new String[codes.length];
        int cur = 0;
        String mode = I18n.mode(this);
        for (int i = 0; i < codes.length; i++) {
            items[i] = I18n.languageName(codes[i]);
            if (codes[i].equals(mode)) cur = i;
        }
        new M3Dialog.Builder(this)
                .setTitle("语言")
                .setSingleChoiceItems(items, cur, (d, which) -> {
                    AppPrefs.setLanguage(this, codes[which]);
                    AppLog.event(this, "语言：" + items[which]);
                    d.dismiss();
                    recreate();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showChangelog() {
        if (!I18n.isZh(this)) {
            String en = "DSU Manager changelog\n\n"
                    + "3.0 (2027-01)\n"
                    + "· Added language settings: Follow system + Simplified Chinese, Traditional Chinese, English, Japanese, Korean, Spanish, French, German, Portuguese, Russian, Italian, Arabic, Hindi, Thai, Vietnamese, Indonesian, Turkish, Dutch, Polish, Ukrainian\n"
                    + "· Logs: document icon left of Settings; kept in memory only and never saved to disk\n"
                    + "· Main and settings pages, dialogs, buttons and prompts follow the selected language\n"
                    + "\n2.9.2 (2027-01)\n"
                    + "· Added app state logs beside Settings\n"
                    + "\n2.9.1 (2026-12)\n"
                    + "· Material 3 dialog style; centered dialogs and visible custom color entry\n"
                    + "\n2.9 (2026-12)\n"
                    + "· File picker setting (SAF / MT Manager); install cache cleanup\n";
            new M3Dialog.Builder(this).setTitle("Changelog").setMessage(en)
                    .setPositiveButton("知道了", null).show();
            return;
        }
        showChangelogZh();
    }

    private void showThemeDialog() {
        int current;
        if (AppPrefs.seedColor(this) != 0) current = 2;
        else current = (AppPrefs.monet(this) && ThemeUtil.isDynamicSupported(this)) ? 0 : 1;
        final String[] names = new String[COLOR_NAMES.length + 1];
        names[0] = "自定义颜色…";
        System.arraycopy(COLOR_NAMES, 0, names, 1, COLOR_NAMES.length);
        ThemeUtil.applyDialogTheme(this);
        new M3Dialog.Builder(this)
                .setTitle("更改主题色")
                .setSingleChoiceItems(names, -1, (d, which) -> {
                    if (which == 0) {
                        d.dismiss();
                        showCustomColorDialog();
                        return;
                    } else if (which == 1) {
                        AppPrefs.setMonet(this, true);
                        AppPrefs.setSeedColor(this, 0);
                    } else if (which == 2) {
                        AppPrefs.setMonet(this, false);
                        AppPrefs.setSeedColor(this, 0);
                    } else {
                        AppPrefs.setMonet(this, false);
                        AppPrefs.setSeedColor(this, COLOR_VALUES[which - 1]);
                    }
                    d.dismiss();
                    recreate();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /** 解析 #RGB / #RRGGBB 颜色；无效返回 0。 */
    private static int parseHexColor(String s) {
        if (s == null) return 0;
        s = s.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (s.length() == 3) {
            s = "" + s.charAt(0) + s.charAt(0) + s.charAt(1) + s.charAt(1) + s.charAt(2) + s.charAt(2);
        }
        if (s.length() != 6) return 0;
        try {
            return 0xFF000000 | Integer.parseInt(s, 16);
        } catch (Exception e) {
            return 0;
        }
    }

    private void showCustomColorDialog() {
        int seed = AppPrefs.seedColor(this);
        String init = seed == 0 ? "#3F51B5" : String.format(Locale.US, "#%06X", seed & 0xFFFFFF);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24), dp(24), dp(24), dp(8));
        box.addView(text("自定义主题色", 24f, P.onSurface, true));
        TextView tip = text("输入十六进制颜色，例如 #4CAF50 或 #ABC", 12f, P.onSurfaceVariant, false);
        tip.setPadding(0, dp(6), 0, dp(10));
        box.addView(tip);
        final EditText in = new EditText(this);
        in.setText(init);
        in.setSingleLine(true);
        in.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        in.setTextColor(P.onSurface);
        in.setBackground(roundedStroke(P.surfaceVariant, 12, P.outline, 1));
        in.setPadding(dp(12), dp(8), dp(12), dp(8));
        box.addView(in);
        final View swatch = new View(this);
        swatch.setBackground(rounded(parseHexColor(init) != 0 ? parseHexColor(init) : 0xFF3F51B5, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        lp.topMargin = dp(10);
        box.addView(swatch, lp);
        in.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                int c = parseHexColor(s.toString());
                if (c != 0) swatch.setBackground(rounded(c, 12));
            }
        });
        ThemeUtil.applyDialogTheme(this);
        AlertDialog dlg = new M3Dialog.Builder(this)
                .setView(box)
                .setNegativeButton("取消", null)
                .setPositiveButton("应用", null)
                .create();
        dlg.setOnShowListener(d -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int c = parseHexColor(in.getText().toString());
            if (c == 0) { toast("颜色格式无效，请输入 #RRGGBB"); return; }
            AppPrefs.setMonet(this, false);
            AppPrefs.setSeedColor(this, c);
            dlg.dismiss();
            recreate();
        }));
        dlg.show();
    }

    private String currentVersionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Throwable t) {
            return "";
        }
    }

    private static int[] parseVer(String v) {
        if (v == null) v = "";
        v = v.trim();
        if (v.startsWith("v") || v.startsWith("V")) v = v.substring(1);
        String[] p = v.split("[^0-9]+");
        int[] r = new int[3];
        for (int i = 0; i < r.length && i < p.length; i++) {
            try {
                r[i] = Integer.parseInt(p[i]);
            } catch (Exception ignored) { }
        }
        return r;
    }

    private static int compareVer(String a, String b) {
        int[] x = parseVer(a), y = parseVer(b);
        for (int i = 0; i < 3; i++) {
            if (x[i] != y[i]) return x[i] - y[i];
        }
        return 0;
    }

    /** 从 GitHub Releases 检测最新版本。 */
    private void checkUpdate() {
        toast("正在检查更新…");
        io.execute(() -> {
            String tag = "", body = "", url = "";
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(
                        "https://api.github.com/repos/XZY-01/DSUManager/releases/latest").openConnection();
                c.setConnectTimeout(15000);
                c.setReadTimeout(15000);
                c.setRequestProperty("User-Agent", "DSUManager");
                c.setRequestProperty("Accept", "application/vnd.github+json");
                int code = c.getResponseCode();
                if (code != 200) throw new RuntimeException("HTTP " + code);
                StringBuilder sb = new StringBuilder();
                try (BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"))) {
                    String line;
                    while ((line = r.readLine()) != null) sb.append(line);
                }
                c.disconnect();
                JSONObject j = new JSONObject(sb.toString());
                tag = j.optString("tag_name", "");
                body = j.optString("body", "");
                url = j.optString("html_url", "");
            } catch (Throwable t) {
                final String err = String.valueOf(t.getMessage());
                ui.post(() -> toast("检查更新失败：" + err));
                return;
            }
            final String fTag = tag, fBody = body, fUrl = url;
            ui.post(() -> showUpdateResult(fTag, fBody, fUrl));
        });
    }

    private void showUpdateResult(String tag, String body, String url) {
        String cur = currentVersionName();
        if (tag == null || tag.isEmpty()) { toast("检查更新失败：无版本信息"); return; }
        ThemeUtil.applyDialogTheme(this);
        if (compareVer(tag, cur) <= 0) {
            new M3Dialog.Builder(this)
                    .setTitle("检查更新")
                    .setMessage("当前已是最新版本：" + cur + "\n（GitHub 最新：" + tag + "）")
                    .setPositiveButton("知道了", null)
                    .show();
            return;
        }
        String shown = body == null ? "" : body.trim();
        if (shown.isEmpty()) shown = "发现新版本 " + tag;
        final String link = (url == null || url.isEmpty())
                ? "https://github.com/XZY-01/DSUManager/releases/latest" : url;
        new M3Dialog.Builder(this)
                .setTitle("发现新版本 " + tag)
                .setMessage(shown)
                .setNegativeButton("关闭", null)
                .setPositiveButton("前往下载", (d, w) -> openUrl(link))
                .show();
    }

    private String pickerSourceSummary() {
        if (!"mt".equals(AppPrefs.pickerSource(this))) return "系统文件选择器（SAF）";
        return mtInstalled() ? "MT 管理器" : "MT 管理器（未安装）";
    }

    private boolean mtInstalled() {
        android.content.pm.PackageManager pm = getPackageManager();
        for (String pkg : new String[]{"bin.mt.plus", "bin.mt.plus.canary"}) {
            try {
                pm.getPackageInfo(pkg, 0);
                return true;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private void showPickerSourceDialog() {
        String[] items = {
                "系统文件选择器（SAF，安卓自带）",
                "MT 管理器" + (mtInstalled() ? "" : "（未安装，将回退到系统文件选择器）")
        };
        int cur = "mt".equals(AppPrefs.pickerSource(this)) ? 1 : 0;
        ThemeUtil.applyDialogTheme(this);
        new M3Dialog.Builder(this)
                .setTitle("文件选择方式")
                .setSingleChoiceItems(items, cur, (d, which) -> {
                    AppPrefs.setPickerSource(this, which == 1 ? "mt" : "saf");
                    d.dismiss();
                    recreate();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showDomainDialog() {
        String[] items = {
                "软件安装（super / 整包多分区，需要 Root）",
                "原生安装（无 Root 模式，Shizuku 免 Root，仅单 system.img）"
        };
        int cur = "native".equals(AppPrefs.installDomain(this)) ? 1 : 0;
        ThemeUtil.applyDialogTheme(this);
        new M3Dialog.Builder(this)
                .setTitle("安装")
                .setSingleChoiceItems(items, cur, (d, which) -> {
                    AppPrefs.setInstallDomain(this, which == 1 ? "native" : "software");
                    d.dismiss();
                    recreate();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showChangelogZh() {
        String text = "DSU Manager 更新日志\n\n"
                + "3.0（2027-01）\n"
                + "· 新增多语言：跟随系统 + 简体中文、繁體中文、English、日本語、한국어、Español、Français、Deutsch、Português、Русский、Italiano、العربية、हिन्दी、ไทย、Tiếng Việt、Bahasa Indonesia、Türkçe、Nederlands、Polski、Українська\n"
                + "· 日志入口改为设置左侧的文档图标；日志仅保留在当前运行内存，不自动保存，退出后清除\n"
                + "· 中英文界面覆盖主页、设置页、弹窗和提示，系统语言变化自动适配\n"
                + "\n"
                + "2.9.2（2027-01）\n"
                + "· 新增应用状态日志：首页设置按钮旁「日志」可查看；环境、DSU 槽位、主题、设置变化自动记录\n"
                + "\n"
                + "2.9.1（2026-12）\n"
                + "· 设置页全部弹窗统一为 Material 3 风格\n"
                + "\n"
                + "2.9（2026-12）\n"
                + "· 设置新增「文件选择方式」：系统文件选择器（SAF）或 MT 管理器（选 ROM 文件夹内任一 .img 即为整包 ROM）\n"
                + "· 安装产生的缓存（复制 / 解压 / 转换的临时镜像）在安装结束后自动清理，无论成功或失败\n"
                + "· 取消安装、放弃重试时同样清理\n"
                + "\n"
                + "2.8（2026-12）\n"
                + "· 选择镜像 / 文件夹时优先使用安卓自带文件选择器（DocumentsUI）\n"
                + "· 新增「MT 管理器」来源：可进入 MT 管理器选择镜像，或选 ROM 文件夹内任一 .img 作为整包 ROM\n"
                + "· 记住上次选择的文件 / 目录并申请持久化读取权限\n"
                + "\n"
                + "2.7（2026-12）\n"
                + "· 新增软件更新：从 GitHub Releases 检测最新版本\n"
                + "· 新增主题色自定义取色：主题色里选「自定义颜色」输入十六进制颜色\n"
                + "\n"
                + "2.6（2026-12）\n"
                + "· 移除「无 Root 模式」开关：安装域选「原生安装」即使用无 Root 模式（Shizuku）\n"
                + "\n"
                + "2.5.2（2026-12）\n"
                + "· 移除「实验性功能」卡片，「无 Root 模式」合并到安装设置\n"
                + "\n"
                + "2.5.1（2026-12）\n"
                + "· 主系统卡片移除「重启手机」按钮\n"
                + "\n"
                + "2.5（2026-12）\n"
                + "· 新增深色 / 浅色即时切换：系统切换后界面立即刷新，不重启应用、不重新检测 DSU 槽\n"
                + "· 修复浅色模式下弹窗背景与文字颜色异常\n"
                + "· 按启动槽显示当前运行的系统，DSU 中不再把主系统显示为运行中\n"
                + "\n"
                + "2.4（2026-11）\n"
                + "· 设置页新增 DSU 备份：可选择槽位备份（含 userdata）到 Download/DSUManager/backups\n"
                + "· 新增备份恢复：可覆盖恢复到同名槽并直接启用重启\n"
                + "· 备份支持进度显示与取消，稀疏镜像按稀疏复制\n"
                + "· DSU 状态卡的重启按钮在 DSU 中同样可选择目标槽位\n"
                + "\n"
                + "2.3.1（2026-11）\n"
                + "· DSU 状态卡在 DSU 中恢复「重启到主系统」按钮\n"
                + "· DSU 中槽占用空间不再误显示 0B，改为提示主系统数据不可读\n"
                + "\n"
                + "2.3（2026-11）\n"
                + "· 修复 DSU 环境中主系统被误显示为「运行中」（兼容 true 布尔属性）\n"
                + "· 设置页新增 GitHub 仓库地址跳转\n"
                + "\n"
                + "2.2（2026-11）\n"
                + "· 2.1.12 合并为 2.2 正式版\n"
                + "· 主系统卡片新增重启按钮：主系统中正常重启，DSU 中重启到主系统\n"
                + "\n"
                + "2.1.11（2026-11）\n"
                + "· 移除应用内置的指纹/面容备份（改为独立的 KernelSU 模块 dsu_bio_guard）\n"
                + "\n"
                + "2.1.10（2026-11）\n"
                + "· DSU 状态卡恢复「重启到 DSU」按钮：可直接选槽、启用并重启\n\n"
                + "2.1.9（2026-11）\n"
                + "· 新增「生物识别保护」：重启 DSU 前自动备份主系统指纹/面容模板与 persist 校准\n"
                + "· 回到主系统后若检测到指纹/面容数据缺失，可用备份恢复并重启\n"
                + "· 修复从澎湃 DSU 返回主系统后指纹/面容丢失的问题\n\n"
                + "2.1.8（2026-11）\n"
                + "· 修复 zip/tar 只能识别 system 分区：现在支持多分区镜像（system/vendor/product…）\n"
                + "· 压缩包内含 super.img 时自动按 super 安装；含多个分区镜像时逐分区安装\n\n"
                + "2.1.7（2026-11）\n"
                + "· 修复「无论选哪种安装方式都走原生安装」：软件安装与原生安装恢复各自动作\n"
                + "· 软件安装失败时提供「改用原生安装」重试按钮（单个 system.img）\n\n"
                + "2.1.6（2026-11）\n"
                + "· 修复单个 system.img 软件安装失败：自动改用系统 DSU 安装器\n"
                + "· 软件安装仅用于 super.img / 整包多分区；无 Root 也可安装单个 system.img\n\n"
                + "2.1.5（2026-11）\n"
                + "· 安装成功后自动清理安装缓存（原生安装与软件安装均适用）\n\n"
                + "2.1.4（2026-11）\n"
                + "· 修复更改主题色后自动安装测试镜像的问题（移除隐藏测试入口）\n\n"
                + "2.1.3（2026-11）\n"
                + "· 原生安装弹窗移除“无需 Root / Shizuku 授权”说明文字\n\n"
                + "2.1.2（2026-11）\n"
                + "· 原生安装成功弹窗不再显示压缩包保存路径\n\n"
                + "2.1.1（2026-11）\n"
                + "· 原生安装完成后自动删除 Download/DSUManager 下的临时 .img.gz 压缩包\n\n"
                + "2.1.0（2026-11）\n"
                + "· 原生安装改为 DSU Sideloader 方式：压缩为 gz 后调起系统 DSU 安装器\n"
                + "· 原生安装无需 Root：Shizuku 授权即可安装单个 system.img\n"
                + "· 软件安装继续使用 gsi_tool（需 Root）\n\n"
                + "2.0.4（2026-11）\n"
                + "· 修复设置页开关点击不灵敏（整行单击即可切换）\n"
                + "· 收紧主页 DSU 槽四个按钮的间距\n\n"
                + "2.0.3（2026-11）\n"
                + "· 精简安装成功弹窗提示文字\n\n"
                + "2.0.2（2026-11）\n"
                + "· 安装日志不再自动写入应用目录，改为安装完成后手动通过 SAF 保存\n"
                + "· 更新日志入口移入「关于」选项卡\n\n"
                + "2.0.1（2026-11）\n"
                + "· 引入 Shizuku SDK：无 Root 时可通过 Shizuku 只读查看槽位\n"
                + "· 开发者头像恢复显示\n"
                + "· 安装完成后可通过 SAF 保存安装日志\n"
                + "· 当前系统显示系统名（HyperOS / ColorOS / Android）\n"
                + "· 修复设置页槽位管理延迟显示\n\n"
                + "2.0（2026-11）\n"
                + "· 更名 DSU Manager\n"
                + "· MD3 风格，支持动态取色与自定义主题色\n"
                + "· 安装格式识别：system.img / super.img / zip / tar / gzip / sparse（zst/xz 需系统命令）\n"
                + "· super 与 system 安装入口合并，保留整包文件夹安装\n"
                + "· 完整安装日志 + 成功/失败弹窗 + 失败原因 + 日志保存\n"
                + "· 安装细节开关、安装域（软件/原生）\n"
                + "· 无 Root 只读模式（实验）\n"
                + "· 修复环境识别与主系统状态误判\n"
                + "· 兼容 Android 11-17\n\n"
                + "1.9.2（2026-11）\n· 设置页与主界面缓存秒开，排序立即生效\n\n"
                + "1.9（2026-11）\n· 右上角三点菜单；开发者头像\n\n"
                + "1.8（2026-11）\n· 应用设置页；开发者署名；动态取色\n\n"
                + "1.7（2026-11）\n· 独立设置页；修复重命名交互\n\n"
                + "1.6（2026-11）\n· 槽位排序\n\n"
                + "1.5（2026-11）\n· 调整 userdata 大小\n\n"
                + "1.4（2026-11）\n· super.img 自动拆分\n\n"
                + "1.3（2026-11）\n· 整包 ROM 多分区安装\n\n"
                + "1.2（2026-11）\n· 安装稳定性修复、图标\n\n"
                + "1.0（2026-11）\n· 初版多 DSU 槽管理";;
        ThemeUtil.applyDialogTheme(this);
        new M3Dialog.Builder(this)
                .setTitle("更新日志")
                .setMessage(text)
                .setPositiveButton("知道了", null)
                .show();
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable t) {
            toast("没有可打开链接的应用");
        }
    }

    private void toast(String s) {
        ui.post(() -> Toast.makeText(this, I18n.t(this, s), Toast.LENGTH_LONG).show());
    }
}
