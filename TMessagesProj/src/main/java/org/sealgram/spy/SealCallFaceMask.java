/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.spy;

import android.os.SystemClock;

import org.telegram.messenger.FileLog;
import org.webrtc.CapturerObserver;
import org.webrtc.JavaI420Buffer;
import org.webrtc.VideoFrame;

import java.nio.ByteBuffer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Sits between the camera capturer and the native call source: every outgoing frame is
 * pixelated over the detected face before it is handed to WebRTC. Until the first detection
 * answer the whole frame is pixelated. If processing fails, the frame is dropped, never sent raw.
 */
public final class SealCallFaceMask implements CapturerObserver {

    private static final float[] COVER = {0.5f, 0.5f, 0.8f, 0.8f};
    private static final int DETECT_SIDE = 256;
    private static final long DETECT_INTERVAL_MS = 80;
    private static final long HOLD_MS = 800;

    private final CapturerObserver next;
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        final Thread t = new Thread(r, "SealCallFaceMask");
        t.setDaemon(true);
        return t;
    });
    private final AtomicBoolean busy = new AtomicBoolean(false);

    // {cx, cy, rx, ry} as fractions of the raw buffer, top-down; null = nothing to mask.
    private volatile float[] mask = COVER;
    private volatile int generation;

    private int lastW, lastH, lastRotation = -1;
    private long lastDetectMs;

    private float smCx, smCy, smRx, smRy;
    private int emptyStreak;
    private long lastSeenMs;

    public SealCallFaceMask(CapturerObserver next) {
        this.next = next;
        SealFaceMask.warmUp();
    }

    @Override
    public void onCapturerStarted(boolean success) {
        next.onCapturerStarted(success);
    }

    @Override
    public void onCapturerStopped() {
        next.onCapturerStopped();
    }

    @Override
    public void onFrameCaptured(VideoFrame frame) {
        if (!SealFaceMask.enabledForCalls()) {
            next.onFrameCaptured(frame);
            return;
        }
        final VideoFrame.Buffer buf = frame.getBuffer();
        final int w = buf.getWidth();
        final int h = buf.getHeight();
        final int rotation = frame.getRotation();
        if (w != lastW || h != lastH || rotation != lastRotation) {
            lastW = w;
            lastH = h;
            lastRotation = rotation;
            resetCover();
        }
        final long now = SystemClock.uptimeMillis();
        if (!busy.get() && now - lastDetectMs >= DETECT_INTERVAL_MS) {
            lastDetectMs = now;
            scheduleDetection(buf, w, h, rotation);
        }

        final float[] m = mask;
        if (m == null) {
            next.onFrameCaptured(frame);
            return;
        }
        VideoFrame.I420Buffer i420 = null;
        try {
            i420 = buf.toI420();
            if (i420 == null) {
                return;
            }
            if (i420 == buf) {
                final VideoFrame.I420Buffer copy = copyOf(i420);
                i420.release();
                i420 = copy;
            }
            pixelate(i420, m);
            final VideoFrame out = new VideoFrame(i420, rotation, frame.getTimestampNs());
            i420 = null;
            try {
                next.onFrameCaptured(out);
            } finally {
                out.release();
            }
        } catch (Throwable t) {
            FileLog.e(t);
        } finally {
            if (i420 != null) {
                i420.release();
            }
        }
    }

    private void resetCover() {
        generation++;
        lastSeenMs = 0;
        emptyStreak = 0;
        smRx = 0f;
        mask = COVER;
    }

    private void scheduleDetection(VideoFrame.Buffer buf, int w, int h, int rotation) {
        final int sw;
        final int sh;
        if (w >= h) {
            sw = DETECT_SIDE;
            sh = Math.max(2, Math.round(DETECT_SIDE * (float) h / w) & ~1);
        } else {
            sh = DETECT_SIDE;
            sw = Math.max(2, Math.round(DETECT_SIDE * (float) w / h) & ~1);
        }
        VideoFrame.Buffer scaled = null;
        VideoFrame.I420Buffer small = null;
        boolean started = false;
        try {
            scaled = buf.cropAndScale(0, 0, w, h, sw, sh);
            small = scaled.toI420();
            if (small == null) {
                return;
            }
            final boolean swap = rotation % 180 != 0;
            final int uw = swap ? sh : sw;
            final int uh = swap ? sw : sh;
            final byte[] nv21 = uprightNv21(small, rotation, uw, uh);
            final int gen = generation;
            busy.set(true);
            started = true;
            executor.execute(() -> runDetection(nv21, uw, uh, rotation, gen));
        } catch (Throwable t) {
            FileLog.e(t);
            if (started) {
                busy.set(false);
            }
        } finally {
            if (small != null) {
                small.release();
            }
            if (scaled != null) {
                scaled.release();
            }
        }
    }

    private static byte[] uprightNv21(VideoFrame.I420Buffer src, int rotation, int uw, int uh) {
        final int sw = src.getWidth();
        final int sh = src.getHeight();
        final ByteBuffer y = src.getDataY();
        final int stride = src.getStrideY();
        final byte[] out = new byte[uw * uh * 3 / 2];
        for (int uy = 0; uy < uh; uy++) {
            for (int ux = 0; ux < uw; ux++) {
                final int x;
                final int yy;
                switch (rotation) {
                    case 90:
                        x = uy;
                        yy = sh - 1 - ux;
                        break;
                    case 180:
                        x = sw - 1 - ux;
                        yy = sh - 1 - uy;
                        break;
                    case 270:
                        x = sw - 1 - uy;
                        yy = ux;
                        break;
                    default:
                        x = ux;
                        yy = uy;
                        break;
                }
                out[uy * uw + ux] = y.get(yy * stride + x);
            }
        }
        java.util.Arrays.fill(out, uw * uh, out.length, (byte) 128);
        return out;
    }

    private void runDetection(byte[] nv21, int uw, int uh, int rotation, int gen) {
        try {
            final float[] f = SealFaceMask.detectNv21(nv21, uw, uh);
            if (gen != generation) {
                return;
            }
            final long now = SystemClock.uptimeMillis();
            if (f == null) {
                if (++emptyStreak >= 3 && now - lastSeenMs > HOLD_MS) {
                    smRx = 0f;
                    mask = null;
                }
                return;
            }
            emptyStreak = 0;
            final float cx;
            final float cy;
            final float rx;
            final float ry;
            switch (rotation) {
                case 90:
                    cx = f[1];
                    cy = 1f - f[0];
                    rx = f[3];
                    ry = f[2];
                    break;
                case 180:
                    cx = 1f - f[0];
                    cy = 1f - f[1];
                    rx = f[2];
                    ry = f[3];
                    break;
                case 270:
                    cx = 1f - f[1];
                    cy = f[0];
                    rx = f[3];
                    ry = f[2];
                    break;
                default:
                    cx = f[0];
                    cy = f[1];
                    rx = f[2];
                    ry = f[3];
                    break;
            }
            final boolean fresh = smRx <= 0f || now - lastSeenMs > HOLD_MS;
            final float jump = Math.abs(cx - smCx) + Math.abs(cy - smCy);
            if (fresh || jump > 0.2f) {
                smCx = cx;
                smCy = cy;
                smRx = rx;
                smRy = ry;
            } else {
                smCx += (cx - smCx) * 0.7f;
                smCy += (cy - smCy) * 0.7f;
                smRx += (rx - smRx) * 0.5f;
                smRy += (ry - smRy) * 0.5f;
            }
            lastSeenMs = now;
            final float pad = fresh ? 0f : Math.min(0.12f, jump * 1.5f);
            mask = new float[]{smCx, smCy, smRx + pad, smRy + pad};
        } finally {
            busy.set(false);
        }
    }

    private static VideoFrame.I420Buffer copyOf(VideoFrame.I420Buffer src) {
        final int w = src.getWidth();
        final int h = src.getHeight();
        final int cw = (w + 1) / 2;
        final int ch = (h + 1) / 2;
        final ByteBuffer y = ByteBuffer.allocateDirect(w * h);
        final ByteBuffer u = ByteBuffer.allocateDirect(cw * ch);
        final ByteBuffer v = ByteBuffer.allocateDirect(cw * ch);
        copyPlane(src.getDataY(), src.getStrideY(), y, w, w, h);
        copyPlane(src.getDataU(), src.getStrideU(), u, cw, cw, ch);
        copyPlane(src.getDataV(), src.getStrideV(), v, cw, cw, ch);
        return JavaI420Buffer.wrap(w, h, y, w, u, cw, v, cw, null);
    }

    private static void copyPlane(ByteBuffer src, int srcStride, ByteBuffer dst, int dstStride, int w, int h) {
        final ByteBuffer s = src.duplicate();
        final ByteBuffer d = dst.duplicate();
        final byte[] row = new byte[w];
        for (int r = 0; r < h; r++) {
            s.position(r * srcStride);
            s.get(row, 0, w);
            d.position(r * dstStride);
            d.put(row, 0, w);
        }
    }

    private static void pixelate(VideoFrame.I420Buffer b, float[] m) {
        final int w = b.getWidth();
        final int h = b.getHeight();
        final float cx = m[0] * w;
        final float cy = m[1] * h;
        final float rx = Math.max(1f, m[2] * w);
        final float ry = Math.max(1f, m[3] * h);
        int bs = Math.round(Math.max(rx, ry) * 0.28f);
        bs = Math.max(4, bs & ~1);
        final int x0 = Math.max(0, (int) Math.floor(cx - rx));
        final int x1 = Math.min(w, (int) Math.ceil(cx + rx));
        final int y0 = Math.max(0, (int) Math.floor(cy - ry));
        final int y1 = Math.min(h, (int) Math.ceil(cy + ry));

        final ByteBuffer py = b.getDataY();
        final int sy = b.getStrideY();
        for (int y = y0; y < y1; y++) {
            final float dy = (y + 0.5f - cy) / ry;
            final int srcY = sampleIndex(y + 0.5f, cy, bs, h);
            for (int x = x0; x < x1; x++) {
                final float dx = (x + 0.5f - cx) / rx;
                if (dx * dx + dy * dy < 1f) {
                    final int srcX = sampleIndex(x + 0.5f, cx, bs, w);
                    py.put(y * sy + x, py.get(srcY * sy + srcX));
                }
            }
        }

        final int cw = (w + 1) / 2;
        final int chh = (h + 1) / 2;
        final ByteBuffer pu = b.getDataU();
        final ByteBuffer pv = b.getDataV();
        final int su = b.getStrideU();
        final int sv = b.getStrideV();
        for (int v = y0 / 2; v < Math.min(chh, (y1 + 1) / 2); v++) {
            final float ly = 2 * v + 1f;
            final float dy = (ly - cy) / ry;
            final int srcV = Math.min(chh - 1, sampleIndex(ly, cy, bs, h) / 2);
            for (int u = x0 / 2; u < Math.min(cw, (x1 + 1) / 2); u++) {
                final float lx = 2 * u + 1f;
                final float dx = (lx - cx) / rx;
                if (dx * dx + dy * dy < 1f) {
                    final int srcU = Math.min(cw - 1, sampleIndex(lx, cx, bs, w) / 2);
                    pu.put(v * su + u, pu.get(srcV * su + srcU));
                    pv.put(v * sv + u, pv.get(srcV * sv + srcU));
                }
            }
        }
    }

    /** Centre of the block (grid anchored at the face centre) that contains the position. */
    private static int sampleIndex(float pos, float center, int block, int limit) {
        final float c = center + ((float) Math.floor((pos - center) / block) + 0.5f) * block;
        return Math.max(0, Math.min(limit - 1, (int) c));
    }
}
