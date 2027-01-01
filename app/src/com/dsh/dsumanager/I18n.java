package com.dsh.dsumanager;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 界面语言：跟随系统 / 简体中文 / English。 */
public final class I18n {

    private static final Map<String, String> EN = new LinkedHashMap<>();
    private static final List<Map.Entry<String, String>> ORDERED = new ArrayList<>();
    private static final Map<String, Integer> KEY_INDEX = new HashMap<>();
    private static final String[] LANGUAGE_CODES = {
            "auto", "zh", "zh-TW", "en", "ja", "ko", "es", "fr", "de", "pt",
            "ru", "it", "ar", "hi", "th", "vi", "id", "tr", "nl", "pl", "uk"
    };
    private static final String[] LANGUAGE_NAMES = {
            "跟随系统", "简体中文", "繁體中文", "English", "日本語", "한국어",
            "Español", "Français", "Deutsch", "Português", "Русский", "Italiano",
            "العربية", "हिन्दी", "ไทย", "Tiếng Việt", "Bahasa Indonesia",
            "Türkçe", "Nederlands", "Polski", "Українська"
    };

    static {
        add("正在检测环境…", "Detecting environment…");
        add("当前系统：", "Current system: ");
        add("DSU 状态", "DSU status");
        add("主系统运行中", "Main system running");
        add("DSU 运行中", "DSU running");
        add("Shizuku 免 Root", "Shizuku (no root)");
        add("Shizuku 只读", "Shizuku (read-only)");
        add("Shizuku 只读模式", "Shizuku read-only mode");
        add("Shizuku 免 Root 模式", "Shizuku no-root mode");
        add("未授权", "Not authorized");
        add("槽数量：", "Slots: ");
        add("活动槽：", "Active slot: ");
        add("可用空间：", "Available space: ");
        add("当前系统", "Current system");
        add("未运行（当前在 DSU 中）", "Not running (currently in DSU)");
        add("未运行", "Not running");
        add("运行中", "Running");
        add("刷新", "Refresh");
        add("重启", "Reboot");
        add("日志", "Logs");
        add("应用日志", "App logs");
        add("应用设置", "App settings");
        add("外观", "Appearance");
        add("安装", "Install");
        add("关于", "About");
        add("主题色", "Theme color");
        add("语言", "Language");
        add("跟随系统（莫奈取色）", "Follow system (Monet)");
        add("跟随系统（莫奈）", "Follow system (Monet)");
        add("跟随系统（简体中文）", "Follow system (Simplified Chinese)");
        add("跟随系统（English）", "Follow system (English)");
        add("跟随系统", "Follow system");
        add("默认紫色", "Default purple");
        add("自定义颜色…", "Custom color…");
        add("自定义颜色 #%06X", "Custom color #%06X");
        add("自定义颜色", "Custom color");
        add("更改主题色", "Change theme color");
        add("自定义主题色", "Custom theme color");
        add("输入十六进制颜色，例如 #4CAF50 或 #ABC", "Enter a hex color, e.g. #4CAF50 or #ABC");
        add("颜色格式无效，请输入 #RRGGBB", "Invalid color. Enter #RRGGBB.");
        add("应用", "Apply");
        add("取消", "Cancel");
        add("关闭", "Close");
        add("知道了", "Got it");
        add("确定", "OK");
        add("稍后", "Later");
        add("保存日志", "Save log");
        add("保存到 Download/DSUManager/backups/，备份期间请勿断电。", "Saved to Download/DSUManager/backups/. Do not power off during backup.");
        add("备份包含系统镜像与 userdata，保存到 Download/DSUManager/backups", "Backs up system images and userdata to Download/DSUManager/backups");
        add("安装", "Install");
        add("显示安装细节", "Show install details");
        add("安装时实时显示详细日志", "Show detailed logs while installing");
        add("安装域", "Install mode");
        add("软件安装（需 Root）", "Software install (root required)");
        add("原生安装（免 Root）", "Native install (no root)");
        add("软件安装（super / 整包多分区，需要 Root）", "Software install (super / full multi-partition ROM, root required)");
        add("原生安装（无 Root 模式，Shizuku 免 Root，仅单 system.img）", "Native install (no-root mode via Shizuku, single system.img only)");
        add("原生安装（DSU Sideloader 方式，Shizuku 免 Root，仅单 system.img）", "Native install (DSU Sideloader, no root with Shizuku, single system.img only)");
        add("原生安装（DSU Sideloader 方式，Shizuku 免 Root 可用）", "Native install (DSU Sideloader, no root with Shizuku)");
        add("原生安装（DSU Sideloader 方式）只支持单个 system.img；", "Native install (DSU Sideloader) supports a single system.img only;");
        add("原生安装（DSU Sideloader 方式）", "Native install (DSU Sideloader)");
        add("原生安装", "Native install");
        add("软件安装", "Software install");
        add("文件选择方式", "File picker");
        add("系统文件选择器（SAF）", "System file picker (SAF)");
        add("系统文件选择器（SAF，安卓自带）", "System file picker (SAF)");
        add("MT 管理器", "MT Manager");
        add("MT 管理器（未安装）", "MT Manager (not installed)");
        add("（未安装，将回退到系统文件选择器）", " (not installed; will use system picker)");
        add("DSU 备份", "DSU backup");
        add("备份槽位", "Back up slot");
        add("恢复备份", "Restore backup");
        add("选择要备份的槽位", "Choose a slot to back up");
        add("选择要恢复的备份", "Choose a backup to restore");
        add("备份「", "Back up \"");
        add("恢复到「", "Restore to \"");
        add("是否现在启用「", "Enable \"");
        add("」并重启？", "\" and reboot now?");
        add("开始备份", "Start backup");
        add("备份完成", "Backup complete");
        add("恢复完成", "Restore complete");
        add("正在备份 ", "Backing up ");
        add("正在恢复到 ", "Restoring to ");
        add("准备中…", "Preparing…");
        add("已复制 ", "Copied ");
        add("正在检查更新…", "Checking for updates…");
        add("检查更新", "Check for updates");
        add("检查更新失败：", "Update check failed: ");
        add("发现新版本 ", "New version available: ");
        add("当前已是最新版本：", "You are on the latest version: ");
        add("（GitHub 最新：", " (GitHub latest: ");
        add("前往下载", "Download");
        add("更新日志", "Changelog");
        add("GitHub 仓库", "GitHub repository");
        add("酷安主页", "Coolapk profile");
        add("DeepSeek 官网", "DeepSeek website");
        add("AI 贡献者", "AI contributor");
        add("版本", "Version");
        add("当前 v", "Current v");
        add("大肥鱼", "DaFeiYu");
        add("槽位管理", "Slot management");
        add("上移", "Up");
        add("下移", "Down");
        add("重命名", "Rename");
        add("调大小", "Resize");
        add("删除", "Delete");
        add("启用", "Enable");
        add("禁用", "Disable");
        add("只读", "Read-only");
        add("当前无 Root 权限，槽位管理不可用。", "No root permission; slot management is unavailable.");
        add("还没有 DSU 槽", "No DSU slots yet");
        add("没有读到 DSU 槽", "No DSU slots detected");
        add("开始安装", "Start installation");
        add("选择槽位", "Choose slot");
        add("选择备份", "Choose backup");
        add("选择主题", "Choose theme");
        add("安装 DSU", "Install DSU");
        add("安装完成后可通过系统通知直接启动 DSU；回到本应用刷新即可看到新槽位。", "After installation, start DSU from the system notification; return to the app and refresh to see the new slot.");
        add("安装镜像 / 压缩包（img / super / zip / tar / gz）", "Install image / archive (img / super / zip / tar / gz)");
        add("安装整包 ROM（已拆分的分区文件夹）", "Install full ROM (split partition folder)");
        add("原生安装（DSU Sideloader 方式，Shizuku 免 Root，仅单 system.img）", "Native install (DSU Sideloader, Shizuku no root, single system.img only)");
        add("原生安装（无 Root 模式，Shizuku 免 Root，仅单 system.img）", "Native install (no-root mode via Shizuku, single system.img only)");
        add("请选择 system.img / super.img / 含分区镜像的 zip/tar", "Choose system.img / super.img / zip or tar containing partition images");
        add("解析安装包失败", "Failed to parse package");
        add("没有可安装的镜像", "No installable image found");
        add("读取文件夹失败", "Failed to read folder");
        add("读取失败：", "Read failed: ");
        add("无法读取文件", "Cannot read file");
        add("无法读取所选文件", "Cannot read selected file");
        add("无法读取 ", "Cannot read ");
        add("文件夹缺少 system.img", "Folder has no system.img");
        add("正在分析安装包", "Analyzing package");
        add("选择安装镜像", "Choose install image");
        add("选择整包 ROM 文件夹", "Choose full ROM folder");
        add("请选择 .img 文件", "Choose an .img file");
        add("镜像安装：", "Image install: ");
        add("整包 ROM（", "Full ROM (");
        add("个分区）", " partitions)");
        add("个分区。", " partitions.");
        add("合计：", "Total: ");
        add("槽名称", "Slot name");
        add("槽名只能字母/数字/下划线", "Slot name may contain only letters, digits, and underscores");
        add("槽名只能用字母/数字/下划线", "Slot name may contain only letters, digits, and underscores");
        add("userdata 大小（GB）", "Userdata size (GB)");
        add("安装后默认单次启动，下次开机回主系统。", "After installation, DSU boots once; the next boot returns to the main system.");
        add("安装域：", "Install mode: ");
        add("正在安装", "Installing");
        add("安装成功", "Installation successful");
        add("安装失败", "Installation failed");
        add("软件安装失败", "Software installation failed");
        add("改用原生安装", "Try native install");
        add("安装失败：", "Installation failed: ");
        add("安装分区 ", "Installing partition ");
        add("安装 ", "Installing ");
        add("操作成功（重启后生效）", "Success (takes effect after reboot)");
        add("操作失败", "Operation failed");
        add("正在重启…", "Rebooting…");
        add("重启手机？", "Reboot phone?");
        add("重启到主系统？", "Reboot to main system?");
        add("重启手机", "Reboot phone");
        add("重启到主系统", "Reboot to main system");
        add("重启到 DSU", "Reboot to DSU");
        add("重启到", "Reboot to");
        add("立即重启手机。", "Reboot the phone now.");
        add("将关闭 DSU 并重启，进入主系统。", "DSU will be disabled and the device will reboot into the main system.");
        add("重启到哪个 DSU 槽？", "Reboot to which DSU slot?");
        add("将切换到该 DSU 槽并立即重启。", "Switch to this DSU slot and reboot immediately.");
        add("将启用该槽并立即重启，仅本次启动；下次开机会回到主系统。", "Enable this slot and reboot once; the next boot returns to the main system.");
        add("启用并重启", "Enable and reboot");
        add("重启", "Reboot");
        add("确认", "Confirm");
        add("选择目标", "Choose target");
        add("主系统", "Main system");
        add("当前", "Current");
        add("槽：", "Slot: ");
        add("当前 userdata：", "Current userdata: ");
        add("系统镜像：", "System image: ");
        add("调整数据大小", "Resize userdata");
        add("新的 userdata 大小（GB）", "New userdata size (GB)");
        add("会重建 userdata，清空该 DSU 里的数据；系统镜像保留。", "This rebuilds userdata and clears data in this DSU; system images are kept.");
        add("重建", "Rebuild");
        add("正在重建 userdata", "Rebuilding userdata");
        add("复制 system 镜像并重建 userdata…", "Copying system image and rebuilding userdata…");
        add("不能重命名正在运行的系统", "Cannot rename the running system");
        add("不能调整正在运行的系统", "Cannot resize the running system");
        add("重命名槽 ", "Rename slot ");
        add("正在重命名", "Renaming");
        add("移动镜像与元数据…", "Moving images and metadata…");
        add("重命名失败：", "Rename failed: ");
        add("重命名失败", "Rename failed");
        add("删除槽 ", "Delete slot ");
        add("会永久删除该槽的系统镜像和 userdata，不可恢复。", "This permanently deletes the slot's system images and userdata and cannot be undone.");
        add("删除失败", "Delete failed");
        add("已删除 ", "Deleted ");
        add("正在删除…", "Deleting…");
        add("选择要删除的槽？", "Choose a slot to delete");
        add("启用并重启", "Enable and reboot");
        add("禁用", "Disable");
        add("启动一次", "Boot once");
        add("每次启动", "Every boot");
        add("禁用", "Disable");
        add("退出", "Exit");
        add("应用启动", "App started");
        add("主题", "Theme");
        add("深色", "Dark");
        add("浅色", "Light");
        add("跟随系统", "Follow system");
        add("默认紫色", "Default purple");
        add("运行环境", "Environment");
        add("已授权", "Authorized");
        add("待授权", "Authorization needed");
        add("未连接", "Not connected");
        add("不可用", "Unavailable");
        add("无返回", "No response");
        add("未知", "Unknown");
        add("否", "No");
        add("是", "Yes");
        add("无", "None");
        add("原因：", "Reason: ");
        add("占用 ", "Storage ");
        add("占用：DSU 中不可读（主系统数据未挂载）", "Storage: unreadable in DSU (main data not mounted)");
        add("未安装 MT 管理器，已使用系统文件选择器", "MT Manager is not installed; using system file picker");
        add("需要 Root 权限", "Root permission required");
        add("需要 Root；无 Root 请把安装域切到「原生安装」并授权 Shizuku", "Root required; without root, switch Install mode to Native and authorize Shizuku");
        add("当前正在运行 DSU，请回主系统后再安装", "DSU is running; return to the main system before installing");
        add("没有 root 权限，无法读取 ", "No root permission; cannot read ");
        add("没有拿到 Root 权限。", "Root permission was not granted.");
        add("没有可启动的 DSU 槽", "No bootable DSU slot");
        add("正在重新检测…", "Checking again…");
        add("槽位顺序", "Slot order");
        add("设置", "Settings");
        add("已启用", "Enabled");
        add("已安装", "Installed");
        add("状态", "Status");
        add("槽数", "Slots");
        add("活动槽", "Active slot");
        add("DSU", "DSU");
        add("未知错误", "Unknown error");
        add("未知错误，请查看日志。", "Unknown error. Check logs.");
        add(" 个", " items");
        add("分区 ", "partition ");
        add("（当前）", " (current)");
        add("包含系统镜像与 userdata，占用约 ", "Includes system images and userdata, about ");
        add("会覆盖该槽现有的系统镜像与 userdata，不可撤销。", "This overwrites the existing system images and userdata; it cannot be undone.");
        add("已集成 Shizuku SDK：安装域选择「原生安装」即使用无 Root 模式，通过 Shizuku 授权只读查看槽位并免 Root 安装单个 system.img；启停/删除仍需 Root。", "Shizuku SDK is integrated: choose Native install for no-root mode via Shizuku; you can read slots and install a single system.img without root. Enabling/disabling/deleting still requires root.");
        add("安装 Shizuku 并授权后，安装域选择「原生安装」即使用无 Root 模式，可只读查看槽位并免 Root 安装单个 system.img；启停/删除仍需 Root。", "After installing and authorizing Shizuku, choose Native install for no-root mode: read slots and install a single system.img without root. Enabling/disabling/deleting still requires root.");
        add("已通过 Shizuku 获取槽位状态；可使用「原生安装」（DSU Sideloader 方式）免 Root 安装单个 system.img，启停/删除仍需 Root。", "Slot status was read via Shizuku; use Native install (DSU Sideloader) to install a single system.img without root. Enabling/disabling/deleting still requires root.");
        add("已通过 Shizuku 获取槽位状态；安装与启停需要 Root。可在设置中把安装域切到「原生安装」以获得免 Root 安装。", "Slot status was read via Shizuku; installing and enabling require root. Switch Install mode to Native for no-root installation.");
        add("安装域为「原生安装」，使用无 Root 模式：需 Shizuku 授权。\n环境：", "Install mode is Native (no-root mode): Shizuku authorization is required.\nEnvironment: ");
        add("请先在 KernelSU / Magisk / Apatch 中允许本应用 root 请求。\n", "Allow this app's root request in KernelSU / Magisk / Apatch first.\n");
        add("检测到 Shizuku：可在设置中把安装域切到「原生安装」以获得免 Root 能力。", "Shizuku detected: switch Install mode to Native in Settings for no-root capability.");
        add("软件安装（super / 整包多分区，需 Root；单 system.img 建议用原生安装）", "Software install (super / full multi-partition ROM, root required; native install is recommended for a single system.img)");
        add("原生安装（DSU Sideloader 方式，Shizuku 免 Root，仅单 system.img）", "Native install (DSU Sideloader, Shizuku no root, single system.img only)");
        add("KernelSU 等 Root 方案下，gsi_tool 向 gsid 提交镜像数据可能被 SELinux 拒绝。\n", "Under Root solutions such as KernelSU, gsi_tool image submission to gsid may be rejected by SELinux.\n");
        add("可改用「原生安装」（系统 DSU 安装器）重试这个单 system.img。", "You can retry this single system.img with Native install (system DSU installer).");
        add("槽已存在，请换一个槽名或先删除旧槽。", "The slot already exists. Choose another slot name or delete the old slot first.");
        add("权限被 SELinux 拒绝（gsid 限制）。", "Permission denied by SELinux (gsid restriction).");
        add("gsid 上一次安装未结束，已尝试 cancel，请重试。", "The previous gsid installation is still running; cancel was attempted. Please retry.");
        add("存储空间不足。", "Not enough storage space.");
        add("执行超时（镜像较大或写入卡住）。", "Operation timed out (large image or stalled write).");
        add("系统缺少 gsi_tool。", "gsi_tool is missing from the system.");
        add("gsi_tool 返回失败（rc 见日志）。", "gsi_tool failed (see log for rc).");
        add("上移 / 下移调整卡片顺序（会保存）；重命名、调整 userdata 大小也在这里。", "Move slots with Up / Down (saved automatically); rename and resize userdata here too.");
        add("正在删除…", "Deleting…");
        add("安装后默认单次启动，下次开机回主系统。", "After installation, DSU boots once; the next boot returns to the main system.");
        add("（当前 userdata：", " (current userdata: ");
        add("）\n系统镜像：", ")\nSystem image: ");
        add("无法打开 MT 管理器：", "Cannot open MT Manager: ");
        add("请在主系统中备份", "Please back up in the main system");
        add("请在主系统中恢复", "Please restore in the main system");
        add("没有可备份的槽位", "No slot to back up");
        add("还没有备份", "No backups yet");
        add("已取消备份", "Backup canceled");
        add("已取消恢复", "Restore canceled");
        add("备份大小：", "Backup size: ");
        add("正在恢复", "Restoring");
        add("启用失败：", "Enable failed: ");
        add("失败：", "Failed: ");
        add("检查更新失败：无版本信息", "Update check failed: no version information");
        add("没有可打开链接的应用", "No app can open this link");
        add("保存日志失败：", "Failed to save log: ");
        add("没有可用的文件保存器", "No file saver available");
        add("尚不支持此操作", "This action is not supported yet");
        add("请选择文件来源", "Choose file source");
        add("系统文件选择器（安卓自带）", "System file picker (Android)");
        add("MT 管理器（进入 ROM 文件夹后点选任一 .img）", "MT Manager (pick any .img in the ROM folder)");
        add("将打开安卓系统文件选择器（打开文档）。", "The Android system file picker will open.");
        add("在左侧侧边栏可切换到 MT 管理器等应用提供的存储位置，选择后授权即可。", "Use the left sidebar to switch to storage locations provided by MT Manager and other apps.");
        add("选择整包 ROM 文件夹", "Choose full ROM folder");
        add("选择文件", "Choose file");
        add("打开", "Open");
        add("显示安装细节", "Show install details");
        add("检查更新", "Check for updates");
        add("文件选择方式", "File picker");
        add("（活动中）", " (active)");
        add("（不完整）", " (incomplete)");
        add("（未安装）", " (not installed)");
        add("（DSU）", " (DSU)");
        add("（GB）", " (GB)");
        add("GB", "GB");
        add("正在备份", "Backing up");
        add("正在恢复", "Restoring");
        add("备份中", "Backing up");
        add("恢复中", "Restoring");
        add("使用", "Use");
        add("默认", "Default");
        add("帮助", "Help");
        add("结束", "End");
        add(".", ".");
        add("，", ", ");
        add("。", ". ");
        add("、", ", ");
        add("：", ": ");
        add("（", " (");
        add("）", ")");
        add("「", "\"");
        add("」", "\"");
        add("…", "...");
        EN.put("语言", "Language");
        EN.put("简体中文", "Simplified Chinese");
        EN.put("English", "English");
    }

    private static void add(String zh, String en) {
        EN.put(zh, en);
    }

    static {
        int idx = 0;
        for (String key : EN.keySet()) KEY_INDEX.put(key, idx++);
        ORDERED.addAll(EN.entrySet());
        Collections.sort(ORDERED, new Comparator<Map.Entry<String, String>>() {
            @Override
            public int compare(Map.Entry<String, String> a, Map.Entry<String, String> b) {
                return Integer.compare(b.getKey().length(), a.getKey().length());
            }
        });
    }

    public static String mode(Context c) {
        String m = AppPrefs.language(c);
        if (m == null || m.isEmpty() || "auto".equals(m)) return "auto";
        for (String code : LANGUAGE_CODES) {
            if (!"auto".equals(code) && code.equals(m)) return code;
        }
        return "auto";
    }

    /** 当前实际使用的界面语言代码；auto 时根据系统 Locale 检测。 */
    public static String languageCode(Context c) {
        String m = mode(c);
        if (!"auto".equals(m)) return m;
        Locale locale = Locale.getDefault();
        String lang = locale.getLanguage() == null ? "" : locale.getLanguage().toLowerCase(Locale.ROOT);
        String country = locale.getCountry() == null ? "" : locale.getCountry().toUpperCase(Locale.ROOT);
        if ("zh".equals(lang)) {
            return ("TW".equals(country) || "HK".equals(country) || "MO".equals(country))
                    ? "zh-TW" : "zh";
        }
        if ("in".equals(lang)) lang = "id";
        for (String code : LANGUAGE_CODES) {
            if (!"auto".equals(code) && code.equals(lang)) return code;
        }
        return "en";
    }

    public static String[] languageCodes() {
        return LANGUAGE_CODES.clone();
    }

    public static String languageName(String code) {
        for (int i = 0; i < LANGUAGE_CODES.length; i++) {
            if (LANGUAGE_CODES[i].equals(code)) return LANGUAGE_NAMES[i];
        }
        return "English";
    }

    public static boolean isZh(Context c) {
        return "zh".equals(languageCode(c));
    }

    public static String languageSummary(Context c) {
        String m = mode(c);
        if (!"auto".equals(m)) return languageName(m);
        boolean zh = "zh".equals(languageCode(c));
        return t(c, "跟随系统") + (zh ? "（" : " (") + languageName(languageCode(c)) + (zh ? "）" : ")");
    }

    public static String t(Context c, String s) {
        if (s == null || s.isEmpty() || c == null) return s;
        String lang = languageCode(c);
        if ("zh".equals(lang)) return s;
        if (!"en".equals(lang)) {
            Integer idx = KEY_INDEX.get(s);
            if (idx != null) {
                String translated = I18nGenerated.get(lang, idx);
                if (translated != null) return translated;
            }
        }
        String exact = EN.get(s);
        if (exact != null && "en".equals(lang)) return exact;
        String out = s;
        for (Map.Entry<String, String> e : ORDERED) {
            if (e.getKey().length() <= 1 && (".".equals(e.getKey()) || "GB".equals(e.getKey()))) continue;
            if (out.contains(e.getKey())) {
                String value = e.getValue();
                if (!"en".equals(lang)) {
                    Integer idx = KEY_INDEX.get(e.getKey());
                    if (idx != null) {
                        String translated = I18nGenerated.get(lang, idx);
                        if (translated != null) value = translated;
                    }
                }
                out = out.replace(e.getKey(), value);
            }
        }
        return out;
    }

    private I18n() {}
}
