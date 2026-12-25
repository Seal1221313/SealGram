/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.spy;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.opengl.GLES20;
import android.os.SystemClock;

import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import org.telegram.messenger.FileLog;
import org.telegram.messenger.SealGram;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Face mask for round videos.
 *
 * A small copy of the visible camera frame is analysed by ML Kit face detection (local model,
 * tracking enabled). The face area is replaced by a hard mosaic inside every shader that samples
 * the camera texture, before the frame is encoded.
 *
 * Only the detected face is covered. After the face is lost the last position is held for
 * {@link #HOLD_MS}, then the mask disappears. All coordinates are in "sampling space" — the
 * coordinates the shaders use to read the camera texture.
 */
public final class SealFaceMask {

    /** How long the last face position is kept after the detector stops seeing a face. */
    private static final long HOLD_MS = 800;

    private static volatile float cx, cy, rx, ry;
    private static volatile long updated;

    private static final AtomicBoolean BUSY = new AtomicBoolean(false);
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private static volatile FaceDetector detector;

    private SealFaceMask() {
    }

    public static boolean enabled() {
        try {
            return SealGram.pref("face_mask", true);
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * Calls get their own switch, off by default: after the WebRTC update the
     * in-call mosaic could rotate over the preview on some devices. Round
     * videos keep using {@link #enabled()}.
     */
    public static boolean enabledForCalls() {
        try {
            return SealGram.pref("face_mask_calls", false);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean busy() {
        return BUSY.get();
    }

    /**
     * @param rgba RGBA pixels read from the camera texture rendered 1:1 as the user sees it
     *             (row 0 is the bottom of the frame, as returned by glReadPixels)
     * @param m    the SurfaceTexture transform matrix (display quad -> sampling coords)
     */
    public static void analyze(final byte[] rgba, final int w, final int h, final float[] m) {
        if (!BUSY.compareAndSet(false, true)) {
            return;
        }
        EXECUTOR.execute(() -> {
            try {
                process(rgba, w, h, m);
            } catch (Throwable t) {
                FileLog.e(t);
            } finally {
                BUSY.set(false);
            }
        });
    }

    private static void process(byte[] px, int w, int h, float[] m) {
        if (w <= 0 || h <= 0 || px == null || px.length < w * h * 4 || m == null || m.length < 16) {
            return;
        }

        final int[] argb = new int[w * h];
        for (int y = 0; y < h; y++) {
            // glReadPixels row 0 is the bottom of the displayed frame; Bitmap row 0 is the top.
            final int src = (h - 1 - y) * w;
            final int dst = y * w;
            for (int x = 0; x < w; x++) {
                final int i = (src + x) * 4;
                argb[dst + x] = 0xFF000000
                        | (px[i] & 0xFF) << 16
                        | (px[i + 1] & 0xFF) << 8
                        | (px[i + 2] & 0xFF);
            }
        }

        final FaceBox face;
        final Bitmap bitmap = Bitmap.createBitmap(argb, w, h, Bitmap.Config.ARGB_8888);
        try {
            face = detect(bitmap);
        } finally {
            bitmap.recycle();
        }
        if (face == null) {
            return;
        }

        // Face box is measured from the top-left of the displayed frame.
        final float dcx = face.cx / w;
        final float dcy = 1f - face.cy / h;
        final float drx = face.rx / w;
        final float dry = face.ry / h;

        final float ncx = m[0] * dcx + m[4] * dcy + m[12];
        final float ncy = m[1] * dcx + m[5] * dcy + m[13];
        final float nrx = Math.abs(m[0]) * drx + Math.abs(m[4]) * dry;
        final float nry = Math.abs(m[1]) * drx + Math.abs(m[5]) * dry;

        long now = SystemClock.uptimeMillis();
        if (rx > 0 && now - updated < HOLD_MS) {
            // Light temporal smoothing; ML Kit tracking already removes most jitter.
            cx = cx + (ncx - cx) * 0.45f;
            cy = cy + (ncy - cy) * 0.45f;
            rx = rx + (nrx - rx) * 0.35f;
            ry = ry + (nry - ry) * 0.35f;
        } else {
            cx = ncx;
            cy = ncy;
            rx = nrx;
            ry = nry;
        }
        updated = now;
    }

    /** Upright gray frame in NV21 -> {cx, cy, rx, ry}, all as fractions of the frame, top-down; margins included. */
    static synchronized float[] detectNv21(byte[] nv21, int w, int h) {
        final FaceDetector d = detector();
        if (d == null) {
            return null;
        }
        try {
            final InputImage image = InputImage.fromByteArray(nv21, w, h, 0, InputImage.IMAGE_FORMAT_NV21);
            final List<Face> faces = Tasks.await(d.process(image), 5, TimeUnit.SECONDS);
            Rect best = null;
            float bestArea = 0;
            for (int i = 0; i < faces.size(); i++) {
                final Rect b = faces.get(i).getBoundingBox();
                final float area = b.width() * (float) b.height();
                if (area > bestArea) {
                    bestArea = area;
                    best = b;
                }
            }
            if (best == null || best.width() <= 0 || best.height() <= 0) {
                return null;
            }
            return new float[]{
                    best.exactCenterX() / w,
                    best.exactCenterY() / h,
                    best.width() * 0.76f / w,
                    best.height() * 0.88f / h
            };
        } catch (Throwable t) {
            FileLog.e(t);
            return null;
        }
    }

    private static synchronized FaceBox detect(Bitmap bitmap) {
        final FaceDetector d = detector();
        if (d == null) {
            return null;
        }
        try {
            final InputImage image = InputImage.fromBitmap(bitmap, 0);
            final List<Face> faces = Tasks.await(d.process(image), 5, TimeUnit.SECONDS);
            Face best = null;
            float bestArea = 0;
            for (int i = 0; i < faces.size(); i++) {
                final Face f = faces.get(i);
                final Rect b = f.getBoundingBox();
                final float area = b.width() * (float) b.height();
                if (area > bestArea) {
                    bestArea = area;
                    best = f;
                }
            }
            if (best == null) {
                return null;
            }
            final Rect b = best.getBoundingBox();
            if (b.width() <= 0 || b.height() <= 0) {
                return null;
            }
            // ML Kit's box is the face; the radii add hair/chin margin.
            return new FaceBox(
                    b.exactCenterX(),
                    b.exactCenterY(),
                    b.width() * 0.76f,
                    b.height() * 0.88f
            );
        } catch (Throwable t) {
            FileLog.e(t);
            return null;
        }
    }

    private static final AtomicBoolean WARMING = new AtomicBoolean(false);

    /** Loads the ML Kit model ahead of time so the first real frame is not analysed cold. */
    public static void warmUp() {
        if (!enabled() || !WARMING.compareAndSet(false, true)) {
            return;
        }
        EXECUTOR.execute(() -> {
            Bitmap b = null;
            try {
                b = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888);
                b.eraseColor(0xFF808080);
                detect(b);
            } catch (Throwable t) {
                FileLog.e(t);
            } finally {
                if (b != null) {
                    b.recycle();
                }
            }
        });
    }

    public static float[] detectScreen(Bitmap bitmap) {
        if (bitmap == null) {
            return null;
        }
        final int w = bitmap.getWidth();
        final int h = bitmap.getHeight();
        if (w <= 0 || h <= 0) {
            return null;
        }
        final FaceBox f = detect(bitmap);
        if (f == null) {
            return null;
        }
        // Bitmap y is top-down; shader screen space is bottom-up.
        return new float[]{f.cx / w, 1f - f.cy / h, f.rx / w, f.ry / h};
    }

    private static FaceDetector detector() {
        if (detector != null) {
            return detector;
        }
        try {
            final FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                    .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                    .setMinFaceSize(0.08f)
                    .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
                    .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
                    .enableTracking()
                    .build();
            detector = FaceDetection.getClient(options);
            FileLog.d("SealFaceMask: ML Kit face detector ready");
        } catch (Throwable t) {
            FileLog.e(t);
        }
        return detector;
    }

    public static void upload(int handle) {
        if (handle < 0) {
            return;
        }
        final long now = SystemClock.uptimeMillis();
        if (enabled() && rx > 0 && now - updated < HOLD_MS) {
            GLES20.glUniform4f(handle, cx, cy, rx, ry);
        } else {
            GLES20.glUniform4f(handle, 0f, 0f, 0f, 0f);
        }
    }

    private static final class FaceBox {
        final float cx, cy, rx, ry;

        FaceBox(float cx, float cy, float rx, float ry) {
            this.cx = cx;
            this.cy = cy;
            this.rx = rx;
            this.ry = ry;
        }
    }

    private static final Pattern SAMPLE = Pattern.compile("texture2D\\(\\s*sTexture\\s*,");

    private static final String HELPER =
            "uniform highp mat4 uSTMatrix;\n" +
            "uniform mediump vec4 sealFace;\n" +
            "mediump vec4 sealMosaic(mediump vec2 uv, mediump vec2 center, mediump vec2 radii) {\n" +
            "    mediump vec2 d = (uv - center) / radii;\n" +
            "    if (length(d) >= 1.0) return texture2D(sTexture, uv);\n" +
            "    mediump vec2 blk = radii * 0.60;\n" +
            "    mediump vec2 q = center + (floor((uv - center) / blk) + 0.5) * blk;\n" +
            "    return texture2D(sTexture, q);\n" +
            "}\n" +
            "mediump vec4 sealTex(mediump vec2 uv) {\n" +
            "    if (sealFace.z > 0.0) {\n" +
            "        mediump vec2 d = (uv - sealFace.xy) / sealFace.zw;\n" +
            "        if (length(d) < 1.0) return sealMosaic(uv, sealFace.xy, sealFace.zw);\n" +
            "    }\n" +
            "    return texture2D(sTexture, uv);\n" +
            "}\n";

    /** Rewrites a fragment shader so every camera sample goes through the face mask. */
    public static String inject(String source) {
        if (source == null || !source.contains("samplerExternalOES") || !source.contains("sTexture")) {
            return source;
        }
        try {
            String out = SAMPLE.matcher(source).replaceAll(Matcher.quoteReplacement("sealTex("));
            int decl = out.indexOf("uniform samplerExternalOES sTexture;");
            if (decl < 0) {
                return source;
            }
            int end = out.indexOf('\n', decl);
            if (end < 0) {
                return source;
            }
            out = out.substring(0, end + 1) + HELPER + out.substring(end + 1);
            out = out.replace("precision lowp float;", "precision mediump float;");
            return out;
        } catch (Throwable t) {
            return source;
        }
    }
}
