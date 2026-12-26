package com.zalith.launcher;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ImportManager {
    public static final String ROOT = "ZalithLauncher";
    public static final String MODS = "mods";
    public static final String SHADERS = "shaderpacks";
    public static final String RESOURCEPACKS = "resourcepacks";
    public static final String DATAPACKS = "datapacks";
    public static final String WORLDS = "saves";
    public static final String CONFIGS = "config";
    public static final String OTHER = "imports";

    public static final String[] CATEGORIES = {MODS, SHADERS, RESOURCEPACKS, DATAPACKS, WORLDS, CONFIGS, OTHER};
    public static final String[] CATEGORY_NAMES = {"Моды", "Шейдеры", "Ресурс-паки", "Дата-паки", "Миры", "Конфиги", "Другое"};

    public static File dir(Context c, String category) {
        File root = c.getExternalFilesDir(null);
        if (root == null) root = c.getFilesDir();
        File d = new File(root, ROOT + "/" + category);
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static String guessCategory(String fileName) {
        String n = fileName.toLowerCase(Locale.ROOT);
        if (n.endsWith(".jar") || n.endsWith(".mrpack")) return MODS;
        if (n.endsWith(".zip")) {
            if (n.contains("shader")) return SHADERS;
            if (n.contains("resource") || n.contains("pack")) return RESOURCEPACKS;
            if (n.contains("world") || n.contains("save")) return WORLDS;
            return RESOURCEPACKS;
        }
        if (n.endsWith(".json") || n.endsWith(".toml") || n.endsWith(".cfg") || n.endsWith(".conf") || n.endsWith(".txt") || n.endsWith(".properties")) return CONFIGS;
        return OTHER;
    }

    public static String displayName(Context c, Uri uri) {
        String result = uri.getLastPathSegment();
        try (Cursor cur = c.getContentResolver().query(uri, null, null, null, null)) {
            if (cur != null && cur.moveToFirst()) {
                int idx = cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) result = cur.getString(idx);
            }
        } catch (Exception ignored) {}
        if (result == null) result = "import_" + System.currentTimeMillis();
        int slash = result.lastIndexOf('/');
        if (slash >= 0) result = result.substring(slash + 1);
        return result;
    }

    public static File importFile(Context c, Uri uri, String category) {
        String name = displayName(c, uri);
        File outDir = dir(c, category);
        File out = new File(outDir, uniqueName(outDir, name));
        try (InputStream in = c.getContentResolver().openInputStream(uri);
             FileOutputStream fos = new FileOutputStream(out)) {
            if (in == null) return null;
            byte[] buf = new byte[65536];
            int r;
            while ((r = in.read(buf)) > 0) fos.write(buf, 0, r);
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private static String uniqueName(File dir, String name) {
        File f = new File(dir, name);
        if (!f.exists()) return name;
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        String ext = dot > 0 ? name.substring(dot) : "";
        for (int i = 1; i < 1000; i++) {
            f = new File(dir, base + " (" + i + ")" + ext);
            if (!f.exists()) return f.getName();
        }
        return System.currentTimeMillis() + ext;
    }

    public static List<String> list(Context c, String category) {
        List<String> out = new ArrayList<>();
        File[] files = dir(c, category).listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isFile()) out.add(f.getName() + "  ·  " + humanSize(f.length()));
            }
        }
        out.sort(String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    public static String humanSize(long b) {
        if (b < 1024) return b + " B";
        if (b < 1024 * 1024) return String.format(Locale.ROOT, "%.1f KB", b / 1024.0);
        return String.format(Locale.ROOT, "%.1f MB", b / (1024.0 * 1024.0));
    }

    private ImportManager() {}
}
