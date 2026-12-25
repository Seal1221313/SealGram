/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.guard;

import android.util.Log;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

public final class LottieGuard {
    private static final String TAG = "LottieGuard";
    private static final int MAX_BYTES = 8 * 1024 * 1024;
    private static final int MAX_DEPTH = 64;
    private static final int MAX_NUM_LEN = 40;
    private static final double MAX_NUM = 1e9;
    private static final double MAX_SIDE = 4096;
    private static final double MAX_FPS = 240;
    private static final double MAX_FRAMES = 100000;

    private static final Map<String, Boolean> cache = Collections.synchronizedMap(
            new LinkedHashMap<String, Boolean>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> e) {
                    return size() > 512;
                }
            });

    private LottieGuard() {
    }

    public static boolean ok(String path, String json) {
        try {
            if (!Shield.on(Shield.LOTTIE)) {
                return true;
            }
            if (json != null) {
                boolean okText = checkText(json);
                if (!okText) {
                    Shield.hit(Shield.LOTTIE);
                }
                return okText;
            }
            if (path == null) {
                return true;
            }
            File f = new File(path);
            if (!f.isFile()) {
                return true;
            }
            String key = path + "|" + f.length() + "|" + f.lastModified();
            Boolean c = cache.get(key);
            if (c != null) {
                return c;
            }
            boolean r = checkFile(f);
            cache.put(key, r);
            if (!r) {
                Log.w(TAG, "blocked malformed animation: " + path);
                Shield.hit(Shield.LOTTIE);
            }
            return r;
        } catch (IOException e) {
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean checkText(String json) throws IOException {
        if (json.length() > MAX_BYTES) {
            return false;
        }
        byte[] b = json.getBytes("UTF-8");
        return scan(b, b.length);
    }

    private static boolean checkFile(File f) throws IOException {
        InputStream in = new BufferedInputStream(new FileInputStream(f), 8192);
        try {
            in.mark(4);
            int b0 = in.read();
            int b1 = in.read();
            in.reset();
            if (b0 == 0x1f && b1 == 0x8b) {
                in = new GZIPInputStream(in, 8192);
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream(16384);
            byte[] buf = new byte[8192];
            int total = 0;
            int r;
            while ((r = in.read(buf)) > 0) {
                total += r;
                if (total > MAX_BYTES) {
                    return false;
                }
                out.write(buf, 0, r);
            }
            byte[] data = out.toByteArray();
            return scan(data, data.length);
        } finally {
            try {
                in.close();
            } catch (IOException ignored) {
            }
        }
    }

    private static boolean isNumChar(byte c) {
        return (c >= '0' && c <= '9') || c == '.' || c == '-' || c == '+' || c == 'e' || c == 'E';
    }

    private static boolean scan(byte[] b, int n) {
        int depth = 0;
        int i = 0;
        String lastStr = "";
        String curKey = null;
        double w = -1, h = -1, fr = -1, ip = 0, op = 0;
        boolean hasOp = false;
        while (i < n) {
            byte c = b[i];
            if (c == '"') {
                int s = ++i;
                while (i < n && b[i] != '"') {
                    if (b[i] == '\\') {
                        i++;
                    }
                    i++;
                }
                if (i >= n) {
                    return false;
                }
                int len = i - s;
                lastStr = len <= 4 ? new String(b, s, len) : "";
                i++;
                continue;
            }
            if (c == '{' || c == '[') {
                if (++depth > MAX_DEPTH) {
                    return false;
                }
            } else if (c == '}' || c == ']') {
                if (--depth < 0) {
                    return false;
                }
            } else if (c == ':') {
                if (depth == 1) {
                    curKey = lastStr;
                }
            } else if (c == ',') {
                if (depth == 1) {
                    curKey = null;
                }
            } else if (c == '-' || (c >= '0' && c <= '9')) {
                int j = i;
                while (j < n && isNumChar(b[j])) {
                    j++;
                }
                if (j - i > MAX_NUM_LEN) {
                    return false;
                }
                double v;
                try {
                    v = Double.parseDouble(new String(b, i, j - i));
                } catch (NumberFormatException e) {
                    return false;
                }
                if (Double.isNaN(v) || Double.isInfinite(v) || Math.abs(v) > MAX_NUM) {
                    return false;
                }
                if (depth == 1 && curKey != null) {
                    if (curKey.equals("w")) {
                        w = v;
                    } else if (curKey.equals("h")) {
                        h = v;
                    } else if (curKey.equals("fr")) {
                        fr = v;
                    } else if (curKey.equals("ip")) {
                        ip = v;
                    } else if (curKey.equals("op")) {
                        op = v;
                        hasOp = true;
                    }
                }
                i = j;
                continue;
            }
            i++;
        }
        if (w != -1 && (w < 1 || w > MAX_SIDE)) {
            return false;
        }
        if (h != -1 && (h < 1 || h > MAX_SIDE)) {
            return false;
        }
        if (fr != -1 && (fr <= 0 || fr > MAX_FPS)) {
            return false;
        }
        if (hasOp && (op - ip > MAX_FRAMES || op < ip)) {
            return false;
        }
        return true;
    }
}
