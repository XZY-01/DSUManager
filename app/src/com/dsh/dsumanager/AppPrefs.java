package com.dsh.dsumanager;

import android.content.Context;
import android.content.SharedPreferences;

/** 2.0 应用设置（SharedPreferences 统一入口）。 */
public final class AppPrefs {

    private static final String NAME = "dsu_prefs";

    public static SharedPreferences p(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    // 安装细节
    public static boolean showInstallDetails(Context c) {
        return p(c).getBoolean("install_details", true);
    }

    public static void setShowInstallDetails(Context c, boolean v) {
        p(c).edit().putBoolean("install_details", v).apply();
        logSettings(c);
    }

    // 安装域：software / native
    public static String installDomain(Context c) {
        return p(c).getString("install_domain", "software");
    }

    public static void setInstallDomain(Context c, String v) {
        p(c).edit().putString("install_domain", v).apply();
        logSettings(c);
    }

    // 文件选择方式：saf（系统文件选择器）/ mt（MT 管理器）
    public static String pickerSource(Context c) {
        return p(c).getString("picker_source", "saf");
    }

    public static void setPickerSource(Context c, String v) {
        p(c).edit().putString("picker_source", v).apply();
        logSettings(c);
    }

    // 界面语言：auto / zh / en
    public static String language(Context c) {
        return p(c).getString("language", "auto");
    }

    public static void setLanguage(Context c, String v) {
        p(c).edit().putString("language", v).apply();
    }

    // 主系统名称：disabled / device
    public static String mainNameMode(Context c) {
        return p(c).getString("main_name_mode", "disabled");
    }

    public static void setMainNameMode(Context c, String v) {
        p(c).edit().putString("main_name_mode", v).apply();
    }

    // 主题：monet 跟随系统；seed 自定义颜色（0=默认）
    public static boolean monet(Context c) {
        return p(c).getBoolean("monet", true);
    }

    public static void setMonet(Context c, boolean v) {
        p(c).edit().putBoolean("monet", v).apply();
        logSettings(c);
    }

    public static int seedColor(Context c) {
        return p(c).getInt("seed_color", 0);
    }

    public static void setSeedColor(Context c, int color) {
        p(c).edit().putInt("seed_color", color).apply();
        logSettings(c);
    }

    // 槽位排序
    public static String slotOrder(Context c) {
        return p(c).getString("slot_order", "");
    }

    public static void setSlotOrder(Context c, String order) {
        p(c).edit().putString("slot_order", order).apply();
        AppLog.recordState(c, "槽位顺序", order);
    }

    // 主系统名称缓存（在 DSU 中读不到主系统属性，用上次主系统记录的名称）
    public static String mainName(Context c) {
        return p(c).getString("main_name_cache", "");
    }

    public static void setMainName(Context c, String v) {
        if (v == null || v.isEmpty()) return;
        p(c).edit().putString("main_name_cache", v).apply();
    }

    private static void logSettings(Context c) {
        String theme;
        if (monet(c) && seedColor(c) == 0) theme = "跟随系统";
        else if (seedColor(c) == 0) theme = "默认紫色";
        else theme = "自定义";
        String state = "安装细节=" + (showInstallDetails(c) ? "开" : "关")
                + " · 安装域=" + ("native".equals(installDomain(c)) ? "原生安装" : "软件安装")
                + " · 文件选择=" + ("mt".equals(pickerSource(c)) ? "MT 管理器" : "系统文件选择器")
                + " · 主题=" + theme;
        AppLog.recordState(c, "设置", state);
    }

    private AppPrefs() {}
}
