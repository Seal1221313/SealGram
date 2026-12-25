/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.guard;

import android.content.Context;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MetaClean {
    private static final long MAX_IMAGE = 64L * 1024 * 1024;
    private static final long MAX_VIDEO = 150L * 1024 * 1024;
    private static final long MAX_AGE_MS = 24L * 3600 * 1000;
    private static final byte[] UUID_XMP = {(byte) 0xBE, 0x7A, (byte) 0xCF, (byte) 0xCB, (byte) 0x97, (byte) 0xA9, 0x42,
            (byte) 0xE8, (byte) 0x9C, 0x71, (byte) 0x99, (byte) 0x94, (byte) 0x91, (byte) 0xE3, (byte) 0xAF, (byte) 0xAC};

    private MetaClean() {
    }

    public static String clean(String path, String mime) {
        try {
            if (path == null || path.isEmpty() || !Shield.on(Shield.META)) {
                return path;
            }
            File f = new File(path);
            if (!f.isFile() || f.length() < 16) {
                return path;
            }
            byte[] head = new byte[12];
            int n;
            try (InputStream in = new FileInputStream(f)) {
                n = in.read(head);
            }
            if (n < 12) {
                return path;
            }
            String out = null;
            if ((head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && f.length() <= MAX_IMAGE) {
                out = cleanJpeg(f);
            } else if ((head[0] & 0xFF) == 0x89 && head[1] == 'P' && head[2] == 'N' && head[3] == 'G'
                    && f.length() <= MAX_IMAGE) {
                out = cleanPng(f);
            } else if (head[4] == 'f' && head[5] == 't' && head[6] == 'y' && head[7] == 'p'
                    && f.length() <= MAX_VIDEO) {
                out = cleanMp4(f);
            }
            if (out != null) {
                Shield.hit(Shield.META);
                return out;
            }
        } catch (Throwable ignored) {
        }
        return path;
    }

    private static File workDir() {
        Context c = Shield.ctx();
        if (c == null) {
            return null;
        }
        File d = new File(c.getCacheDir(), "sealclean");
        d.mkdirs();
        File[] old = d.listFiles();
        if (old != null) {
            long now = System.currentTimeMillis();
            for (File o : old) {
                if (now - o.lastModified() > MAX_AGE_MS) {
                    deleteTree(o);
                }
            }
        }
        return d;
    }

    private static void deleteTree(File f) {
        File[] k = f.listFiles();
        if (k != null) {
            for (File x : k) {
                deleteTree(x);
            }
        }
        f.delete();
    }

    private static File slot(File src) {
        File root = workDir();
        if (root == null) {
            return null;
        }
        File dir = new File(root, Long.toHexString(System.nanoTime()));
        if (!dir.mkdirs()) {
            return null;
        }
        return new File(dir, src.getName());
    }

    private static int u16(byte[] d, int i) {
        return ((d[i] & 0xFF) << 8) | (d[i + 1] & 0xFF);
    }

    private static boolean startsWith(byte[] d, int off, int end, String s) {
        if (off + s.length() > end) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (d[off + i] != (byte) s.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    static int orientation(byte[] d, int t, int end) {
        if (t + 8 > end) {
            return 0;
        }
        boolean le = d[t] == 'I' && d[t + 1] == 'I';
        boolean be = d[t] == 'M' && d[t + 1] == 'M';
        if (!le && !be) {
            return 0;
        }
        int ifd = (int) rd32(d, t + 4, le);
        int p = t + ifd;
        if (ifd < 8 || p + 2 > end) {
            return 0;
        }
        int cnt = rd16(d, p, le);
        p += 2;
        for (int i = 0; i < cnt && p + 12 <= end; i++, p += 12) {
            if (rd16(d, p, le) == 0x0112) {
                int v = rd16(d, p + 8, le);
                return v >= 1 && v <= 8 ? v : 0;
            }
        }
        return 0;
    }

    private static int rd16(byte[] d, int i, boolean le) {
        return le ? ((d[i] & 0xFF) | ((d[i + 1] & 0xFF) << 8)) : (((d[i] & 0xFF) << 8) | (d[i + 1] & 0xFF));
    }

    private static long rd32(byte[] d, int i, boolean le) {
        if (le) {
            return (d[i] & 0xFFL) | ((d[i + 1] & 0xFFL) << 8) | ((d[i + 2] & 0xFFL) << 16) | ((d[i + 3] & 0xFFL) << 24);
        }
        return ((d[i] & 0xFFL) << 24) | ((d[i + 1] & 0xFFL) << 16) | ((d[i + 2] & 0xFFL) << 8) | (d[i + 3] & 0xFFL);
    }

    static byte[] orientationSegment(int o) {
        return new byte[]{(byte) 0xFF, (byte) 0xE1, 0x00, 0x22, 'E', 'x', 'i', 'f', 0, 0, 'M', 'M', 0x00, 0x2A, 0, 0, 0,
                8, 0, 1, 0x01, 0x12, 0, 3, 0, 0, 0, 1, 0, (byte) o, 0, 0, 0, 0, 0, 0};
    }

    private static byte[] readN(InputStream in, int n) throws IOException {
        if (n < 0) {
            return null;
        }
        byte[] b = new byte[n];
        int off = 0;
        while (off < n) {
            int r = in.read(b, off, n - off);
            if (r < 0) {
                return null;
            }
            off += r;
        }
        return b;
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] b = new byte[16384];
        int r;
        while ((r = in.read(b)) > 0) {
            out.write(b, 0, r);
        }
    }

    private static void copyN(InputStream in, OutputStream out, long n) throws IOException {
        byte[] b = new byte[16384];
        while (n > 0) {
            int r = in.read(b, 0, (int) Math.min(b.length, n));
            if (r < 0) {
                throw new IOException("truncated");
            }
            out.write(b, 0, r);
            n -= r;
        }
    }

    private static void skipN(InputStream in, long n) throws IOException {
        byte[] b = new byte[16384];
        while (n > 0) {
            int r = in.read(b, 0, (int) Math.min(b.length, n));
            if (r < 0) {
                throw new IOException("truncated");
            }
            n -= r;
        }
    }

    private static String cleanJpeg(File f) throws IOException {
        File dst = slot(f);
        if (dst == null) {
            return null;
        }
        File body = new File(dst.getParentFile(), "body.tmp");
        boolean changed = false;
        int orient = 0;
        boolean ok = false;
        try {
            try (InputStream in = new BufferedInputStream(new FileInputStream(f));
                 OutputStream b = new BufferedOutputStream(new FileOutputStream(body))) {
                int b0 = in.read(), b1 = in.read();
                if (b0 != 0xFF || b1 != 0xD8) {
                    return null;
                }
                while (true) {
                    int c = in.read();
                    if (c < 0) {
                        break;
                    }
                    if (c != 0xFF) {
                        b.write(c);
                        copy(in, b);
                        break;
                    }
                    int m = in.read();
                    if (m < 0) {
                        return null;
                    }
                    while (m == 0xFF) {
                        m = in.read();
                        if (m < 0) {
                            return null;
                        }
                    }
                    if (m == 0xD9) {
                        b.write(0xFF);
                        b.write(m);
                        break;
                    }
                    if (m == 0xDA) {
                        b.write(0xFF);
                        b.write(m);
                        copy(in, b);
                        break;
                    }
                    if ((m >= 0xD0 && m <= 0xD7) || m == 0x01) {
                        b.write(0xFF);
                        b.write(m);
                        continue;
                    }
                    int hi = in.read(), lo = in.read();
                    if (lo < 0) {
                        return null;
                    }
                    int len = (hi << 8) | lo;
                    if (len < 2) {
                        return null;
                    }
                    byte[] seg = readN(in, len - 2);
                    if (seg == null) {
                        return null;
                    }
                    boolean drop = false;
                    if (m == 0xE1) {
                        if (startsWith(seg, 0, seg.length, "Exif\0\0")) {
                            orient = orientation(seg, 6, seg.length);
                            drop = true;
                        } else if (startsWith(seg, 0, seg.length, "http://ns.adobe.com/xap/1.0/")
                                || startsWith(seg, 0, seg.length, "http://ns.adobe.com/xmp/extension/")) {
                            drop = true;
                        }
                    } else if (m == 0xED || m == 0xFE) {
                        drop = true;
                    } else if (m == 0xE2) {
                        drop = !startsWith(seg, 0, seg.length, "ICC_PROFILE");
                    } else if ((m >= 0xE3 && m <= 0xEC) || m == 0xEF) {
                        drop = true;
                    }
                    if (drop) {
                        changed = true;
                    } else {
                        b.write(0xFF);
                        b.write(m);
                        b.write(hi);
                        b.write(lo);
                        b.write(seg);
                    }
                }
                ok = true;
            }
            if (!ok || !changed) {
                return null;
            }
            try (InputStream bin = new BufferedInputStream(new FileInputStream(body));
                 OutputStream out = new BufferedOutputStream(new FileOutputStream(dst))) {
                out.write(0xFF);
                out.write(0xD8);
                if (orient > 1) {
                    out.write(orientationSegment(orient));
                }
                copy(bin, out);
            }
        } finally {
            body.delete();
            if (!ok || !changed) {
                dst.delete();
            }
        }
        dst.setLastModified(System.currentTimeMillis());
        return dst.getAbsolutePath();
    }

    private static String cleanPng(File f) throws IOException {
        File dst = slot(f);
        if (dst == null) {
            return null;
        }
        boolean changed = false;
        boolean ok = false;
        try {
            try (InputStream in = new BufferedInputStream(new FileInputStream(f));
                 OutputStream out = new BufferedOutputStream(new FileOutputStream(dst))) {
                byte[] sig = readN(in, 8);
                if (sig == null || (sig[0] & 0xFF) != 0x89 || sig[1] != 'P' || sig[2] != 'N' || sig[3] != 'G') {
                    return null;
                }
                out.write(sig);
                long fileLen = f.length();
                while (true) {
                    byte[] hdr = readN(in, 8);
                    if (hdr == null) {
                        break;
                    }
                    long len = rd32(hdr, 0, false);
                    if (len < 0 || len > fileLen) {
                        return null;
                    }
                    String type = new String(hdr, 4, 4, "ISO-8859-1");
                    boolean drop = type.equals("tEXt") || type.equals("zTXt") || type.equals("iTXt")
                            || type.equals("eXIf") || type.equals("tIME");
                    if (drop) {
                        changed = true;
                        skipN(in, len + 4);
                    } else {
                        out.write(hdr);
                        copyN(in, out, len + 4);
                    }
                    if (type.equals("IEND")) {
                        break;
                    }
                }
                ok = true;
            }
        } finally {
            if (!ok || !changed) {
                dst.delete();
            }
        }
        if (!changed) {
            return null;
        }
        dst.setLastModified(System.currentTimeMillis());
        return dst.getAbsolutePath();
    }

    private static String cleanMp4(File f) throws IOException {
        List<long[]> hits = new ArrayList<long[]>();
        try (RandomAccessFile r = new RandomAccessFile(f, "r")) {
            scanBoxes(r, 0, r.length(), 0, hits);
        }
        if (hits.isEmpty()) {
            return null;
        }
        File dst = slot(f);
        if (dst == null) {
            return null;
        }
        try (InputStream in = new BufferedInputStream(new FileInputStream(f));
             OutputStream out = new BufferedOutputStream(new FileOutputStream(dst))) {
            copy(in, out);
        }
        byte[] zeros = new byte[65536];
        try (RandomAccessFile w = new RandomAccessFile(dst, "rw")) {
            for (long[] h : hits) {
                long start = h[0];
                long end = h[1];
                long payload = h[2];
                if (payload > end) {
                    continue;
                }
                w.seek(start + 4);
                w.write(new byte[]{'f', 'r', 'e', 'e'});
                long pos = payload;
                while (pos < end) {
                    int n = (int) Math.min(zeros.length, end - pos);
                    w.seek(pos);
                    w.write(zeros, 0, n);
                    pos += n;
                }
            }
            w.getFD().sync();
        } catch (IOException e) {
            dst.delete();
            throw e;
        }
        dst.setLastModified(System.currentTimeMillis());
        return dst.getAbsolutePath();
    }

    private static void scanBoxes(RandomAccessFile r, long start, long end, int depth, List<long[]> hits)
            throws IOException {
        long pos = start;
        byte[] h = new byte[16];
        while (pos + 8 <= end) {
            r.seek(pos);
            r.readFully(h, 0, 8);
            long size = rd32(h, 0, false);
            int hdr = 8;
            if (size == 1) {
                if (pos + 16 > end) {
                    return;
                }
                r.readFully(h, 8, 8);
                size = ((h[8] & 0xFFL) << 56) | ((h[9] & 0xFFL) << 48) | ((h[10] & 0xFFL) << 40)
                        | ((h[11] & 0xFFL) << 32) | ((h[12] & 0xFFL) << 24) | ((h[13] & 0xFFL) << 16)
                        | ((h[14] & 0xFFL) << 8) | (h[15] & 0xFFL);
                hdr = 16;
            } else if (size == 0) {
                size = end - pos;
            }
            if (size < hdr || pos + size > end) {
                return;
            }
            String type = new String(h, 4, 4, "ISO-8859-1");
            if (type.equals("udta") || type.equals("meta")) {
                hits.add(new long[]{pos, pos + size, pos + hdr});
            } else if (type.equals("uuid") && size >= hdr + 16) {
                byte[] u = new byte[16];
                r.seek(pos + hdr);
                r.readFully(u);
                if (java.util.Arrays.equals(u, UUID_XMP)) {
                    hits.add(new long[]{pos, pos + size, pos + hdr});
                }
            } else if (type.equals("moov") || (depth >= 1 && type.equals("trak"))) {
                scanBoxes(r, pos + hdr, pos + size, depth + 1, hits);
            }
            pos += size;
        }
    }

    public static String extOf(String name) {
        if (name == null) {
            return "";
        }
        int i = name.lastIndexOf('.');
        return i < 0 ? "" : name.substring(i + 1).toLowerCase(Locale.ROOT);
    }
}
