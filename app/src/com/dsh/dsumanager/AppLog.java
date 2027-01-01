package com.dsh.dsumanager;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** 应用状态日志：仅保存在当前进程内存中，不写入磁盘；应用退出后自动消失。 */
public final class AppLog {

    private static final String STATE_PREFS = "dsu_log_state";
    private static final String FILE_NAME = "app_state.log";
    private static final Object LOCK = new Object();
    private static final int MAX_CHARS = 48 * 1024;
    private static final int MAX_LINES = 600;
    private static final ArrayList<String> LINES = new ArrayList<>();
    private static final Map<String, String> LAST_STATE = new HashMap<>();
    private static int totalChars = 0;

    /** 某个状态项和上次记录不同时，写一条新日志。 */
    public static void recordState(Context c, String key, String state) {
        if (c == null || key == null) return;
        if (state == null) state = "";
        Context app = c.getApplicationContext();
        key = I18n.t(app, key);
        state = I18n.t(app, state);
        synchronized (LOCK) {
            String old = LAST_STATE.get(key);
            if (state.equals(old)) return;
            LAST_STATE.put(key, state);
            append(key + "：" + state);
        }
    }

    /** 记录一次性事件（例如安装、重启、备份结果）。 */
    public static void event(Context c, String text) {
        if (c == null || text == null || text.isEmpty()) return;
        text = I18n.t(c, text);
        synchronized (LOCK) {
            append(text);
        }
    }

    public static String read(Context c) {
        if (c == null) return "";
        synchronized (LOCK) {
            if (LINES.isEmpty()) return I18n.t(c, "无") + " · " + I18n.t(c, "日志");
            StringBuilder sb = new StringBuilder();
            for (String line : LINES) sb.append(line).append('\n');
            return sb.toString();
        }
    }

    private static void append(String text) {
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        String line = ts + "  " + text;
        LINES.add(line);
        totalChars += line.length() + 1;
        while (!LINES.isEmpty() && (LINES.size() > MAX_LINES || totalChars > MAX_CHARS)) {
            String old = LINES.remove(0);
            totalChars -= old.length() + 1;
        }
    }

    /** 清理旧版本留下的自动日志文件与状态记录，避免继续落盘。 */
    public static void cleanupLegacy(Context c) {
        if (c == null) return;
        try {
            File f = new File(c.getApplicationContext().getFilesDir(), FILE_NAME);
            if (f.exists()) f.delete();
            SharedPreferences sp = c.getApplicationContext()
                    .getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE);
            sp.edit().clear().apply();
        } catch (Throwable ignored) {
        }
    }

    private AppLog() {}
}
