package com.dsh.dsumanager;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** 应用状态日志：状态发生变化时追加记录，保存在应用私有目录。 */
public final class AppLog {

    private static final String STATE_PREFS = "dsu_log_state";
    private static final String FILE_NAME = "app_state.log";
    private static final int MAX_BYTES = 256 * 1024;
    private static final Object LOCK = new Object();

    /** 某个状态项和上次记录不同时，写一条新日志。 */
    public static void recordState(Context c, String key, String state) {
        if (c == null || key == null) return;
        if (state == null) state = "";
        Context app = c.getApplicationContext();
        synchronized (LOCK) {
            SharedPreferences sp = app.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE);
            String old = sp.getString(key, null);
            if (state.equals(old)) return;
            sp.edit().putString(key, state).apply();
            append(app, key + "：" + state);
        }
    }

    /** 记录一次性事件（例如安装、重启、备份结果）。 */
    public static void event(Context c, String text) {
        if (c == null || text == null || text.isEmpty()) return;
        synchronized (LOCK) {
            append(c.getApplicationContext(), text);
        }
    }

    public static String read(Context c) {
        if (c == null) return "";
        synchronized (LOCK) {
            File f = new File(c.getApplicationContext().getFilesDir(), FILE_NAME);
            if (!f.exists() || f.length() == 0) return "暂无状态日志";
            try {
                return new String(readBytes(f), StandardCharsets.UTF_8);
            } catch (Throwable ignored) {
                return "日志读取失败";
            }
        }
    }

    private static void append(Context app, String line) {
        File f = new File(app.getFilesDir(), FILE_NAME);
        try {
            if (f.length() > MAX_BYTES) {
                byte[] all = readBytes(f);
                int keep = all.length - MAX_BYTES / 2;
                while (keep < all.length && all[keep] != '\n') keep++;
                if (keep < all.length) keep++;
                try (FileOutputStream out = new FileOutputStream(f, false)) {
                    out.write(all, keep, all.length - keep);
                }
            }
            String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
            byte[] bytes = (ts + "  " + line + "\n").getBytes(StandardCharsets.UTF_8);
            try (FileOutputStream out = new FileOutputStream(f, true)) {
                out.write(bytes);
            }
        } catch (Throwable ignored) {
        }
    }

    private static byte[] readBytes(File f) throws Exception {
        try (FileInputStream in = new FileInputStream(f);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }

    private AppLog() {}
}
