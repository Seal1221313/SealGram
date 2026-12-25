/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.telegram.messenger;

import java.nio.ByteBuffer;

public final class SealVoice {

    public static final int OFF = 0, DEEP = 1, HIGH = 2, CHIPMUNK = 3, MONSTER = 4, ROBOT = 5, ALIEN = 6,
            FEMALE = 7, MALE = 8, CHILD = 9, DEMON = 10, TELEPHONE = 11, MEGAPHONE = 12, ECHO = 13, GHOST = 14, UNDERWATER = 15, BIGROBOT = 16;
    public static final String[] KEYS = {"VoiceOff", "VoiceDeep", "VoiceHigh", "VoiceChipmunk", "VoiceMonster", "VoiceRobot", "VoiceAlien",
            "VoiceFemale", "VoiceMale", "VoiceChild", "VoiceDemon", "VoicePhone", "VoiceMegaphone", "VoiceEcho", "VoiceGhost", "VoiceWater", "VoiceBigRobot"};
    // Vector icons (Material Design Icons, Apache 2.0) instead of emoji glyphs.
    public static final int[] ICONS = {R.drawable.seal_voice_off, R.drawable.seal_voice_deep, R.drawable.seal_voice_high,
            R.drawable.seal_voice_chipmunk, R.drawable.seal_voice_monster, R.drawable.seal_voice_robot, R.drawable.seal_voice_alien,
            R.drawable.seal_voice_female, R.drawable.seal_voice_male, R.drawable.seal_voice_child, R.drawable.seal_voice_demon,
            R.drawable.seal_voice_telephone, R.drawable.seal_voice_megaphone, R.drawable.seal_voice_echo, R.drawable.seal_voice_ghost,
            R.drawable.seal_voice_underwater, R.drawable.seal_voice_bigrobot};

    static {
        installCallHook();
    }

    private SealVoice() {
    }

    /**
     * The WebRTC Java side now lives in its own Gradle module and cannot depend
     * on app classes, so it exposes a tiny factory that we install once here.
     */
    public static void installCallHook() {
        try {
            if (org.webrtc.audio.SealVoiceHook.factory != null) {
                return;
            }
            org.webrtc.audio.SealVoiceHook.factory = new org.webrtc.audio.SealVoiceHook.Factory() {
                @Override
                public boolean enabled() {
                    return forCalls();
                }

                @Override
                public org.webrtc.audio.SealVoiceHook.Processor create(int sampleRate, int channels) {
                    final Processor processor = new Processor(sampleRate, channels);
                    return (buffer, bytes) -> {
                        if (forCalls()) {
                            processor.process(buffer, bytes);
                        }
                    };
                }
            };
        } catch (Throwable ignore) {
        }
    }

    private static volatile int presetCache = -1;

    public static int preset() {
        int p = presetCache;
        if (p >= 0 && p < KEYS.length) {
            return p;
        }
        p = SealGram.intPref("voice_preset", OFF);
        if (p < 0 || p >= KEYS.length) {
            p = OFF;
        }
        presetCache = p;
        return p;
    }

    public static void setPreset(int p) {
        if (p < 0 || p >= KEYS.length) {
            p = OFF;
        }
        presetCache = p;
        SealGram.setIntPref("voice_preset", p);
    }

    public static boolean forCalls() {
        return preset() != OFF && SealGram.pref("voice_calls", true);
    }

    public static boolean forRound() {
        return preset() != OFF && SealGram.pref("voice_round", true);
    }

    public static boolean forMessages() {
        return preset() != OFF && SealGram.pref("voice_messages", true);
    }

    public static Processor create(int sampleRate) {
        return new Processor(sampleRate);
    }

    public static final class Processor {
        private final int rate;
        private final int channels;
        private final float[] ring = new float[8192];
        private final int minDelay;
        private final int maxDelay;
        private final int lagMin;
        private final int lagMax;
        private final int fadeLen;
        private final int match;
        private int w;
        private float delay;
        private float oldDelay;
        private int fade;
        private float inPower;
        private float outPower;
        private float level = 1f;
        private final float smooth;
        private int appliedPreset = -1;
        private float ratio = 1f;
        private float ringHz;
        private double phase;
        private int filterMode;
        private float tremHz;
        private float tremDepth;
        private double tremPhase;
        private float drive = 1f;
        private float[] echo;
        private int echoLen;
        private int echoPos;
        private float echoMix;
        private float echoFb;
        private final Biquad hp = new Biquad();
        private final Biquad lp = new Biquad();

        Processor(int sampleRate) {
            this(sampleRate, 1);
        }

        Processor(int sampleRate, int channelCount) {
            rate = sampleRate;
            channels = Math.max(1, channelCount);
            final int r = Math.min(sampleRate, 96000);
            minDelay = r * 8 / 1000;
            maxDelay = r * 34 / 1000;
            lagMin = r * 4 / 1000;
            lagMax = r * 22 / 1000;
            fadeLen = Math.max(32, r * 7 / 1000);
            match = Math.max(32, r * 8 / 1000);
            delay = minDelay + lagMax * 0.5f;
            smooth = 1f / (sampleRate * 0.08f);
        }

        private void configure(int p) {
            if (p == appliedPreset) return;
            appliedPreset = p;
            ringHz = 0f;
            filterMode = 0;
            tremHz = 0f;
            tremDepth = 0f;
            drive = 1f;
            echoLen = 0;
            echoMix = 0f;
            echoFb = 0f;
            hp.reset();
            lp.reset();
            switch (p) {
                case DEEP: ratio = 0.78f; break;
                case HIGH: ratio = 1.30f; break;
                case CHIPMUNK: ratio = 1.65f; break;
                case MONSTER: ratio = 0.60f; break;
                case ROBOT: ratio = 1f; ringHz = 70f; break;
                case ALIEN: ratio = 1.25f; ringHz = 30f; break;
                case FEMALE: ratio = 1.20f; break;
                case MALE: ratio = 0.84f; break;
                case CHILD: ratio = 1.45f; break;
                case DEMON: ratio = 0.52f; ringHz = 26f; break;
                case BIGROBOT: ratio = 0.80f; ringHz = 120f; break;
                case TELEPHONE:
                    ratio = 1f;
                    filterMode = 1;
                    hp.highpass(320f, rate);
                    lp.lowpass(3300f, rate);
                    drive = 1.4f;
                    break;
                case MEGAPHONE:
                    ratio = 1f;
                    filterMode = 2;
                    hp.highpass(600f, rate);
                    lp.lowpass(3000f, rate);
                    drive = 3f;
                    break;
                case ECHO:
                    ratio = 1f;
                    setEcho(0.22f, 0.45f, 0.6f);
                    break;
                case GHOST:
                    ratio = 0.93f;
                    tremHz = 5.5f;
                    tremDepth = 0.45f;
                    setEcho(0.18f, 0.5f, 0.55f);
                    break;
                case UNDERWATER:
                    ratio = 1f;
                    filterMode = 3;
                    lp.lowpass(650f, rate);
                    tremHz = 4f;
                    tremDepth = 0.35f;
                    break;
                default: ratio = 1f; break;
            }
        }

        private void setEcho(float seconds, float feedback, float mix) {
            echoLen = Math.max(1, (int) (rate * seconds));
            if (echo == null || echo.length < echoLen) {
                echo = new float[echoLen];
            } else {
                java.util.Arrays.fill(echo, 0f);
            }
            echoPos = 0;
            echoFb = feedback;
            echoMix = mix;
        }

        public void process(ByteBuffer buf, int bytes) {
            if (buf == null || bytes < 2) return;
            int p = preset();
            buf.order(java.nio.ByteOrder.nativeOrder());
            configure(p);
            if (p == OFF) return;
            int n = Math.min(bytes, buf.capacity()) / 2 / channels;
            if (n <= 0) return;
            float step = 1f - ratio;
            double inc = ringHz * 2.0 * Math.PI / rate;
            for (int i = 0; i < n; i++) {
                float in = 0f;
                for (int c = 0; c < channels; c++) {
                    in += buf.getShort((i * channels + c) * 2);
                }
                in /= channels;
                ring[w] = in;
                float out = ratio == 1f ? in : shift(step);
                if (ringHz > 0f) {
                    out *= (float) Math.sin(phase);
                    phase += inc;
                    if (phase > 6.283185307179586) phase -= 6.283185307179586;
                    out *= 1.6f;
                }
                if (tremHz > 0f) {
                    out *= 1f - tremDepth + tremDepth * (float) Math.sin(tremPhase);
                    tremPhase += tremHz * 2.0 * Math.PI / rate;
                    if (tremPhase > 6.283185307179586) tremPhase -= 6.283185307179586;
                }
                if (filterMode != 0) {
                    if (filterMode != 3) out = hp.run(out);
                    out = lp.run(out);
                }
                if (drive != 1f) {
                    final float x = out * drive;
                    out = x / (1f + Math.abs(x) / 32768f);
                }
                if (echoLen > 0) {
                    final float e = echo[echoPos];
                    final float mixed = out + e * echoMix;
                    echo[echoPos] = out + e * echoFb;
                    if (++echoPos >= echoLen) echoPos = 0;
                    out = mixed;
                }
                out = limit(out * loudness(in, out));
                for (int c = 0; c < channels; c++) {
                    buf.putShort((i * channels + c) * 2, (short) out);
                }
                w = (w + 1) & (ring.length - 1);
            }
        }

        private float shift(float step) {
            float out = tap(delay);
            if (fade > 0) {
                final float k = (float) fade / fadeLen;
                out = out * (1f - k) + tap(oldDelay) * k;
                oldDelay += step;
                fade--;
            }
            delay += step;
            if (fade == 0 && (delay < minDelay || delay > maxDelay)) {
                jump(delay < minDelay ? 1 : -1);
            }
            return out;
        }

        /** Splices at the lag where the waveform repeats best, so pitch periods stay whole. */
        private void jump(int direction) {
            final int from = w - (int) delay;
            int best = (lagMin + lagMax) / 2;
            float bestScore = -Float.MAX_VALUE;
            for (int lag = lagMin; lag <= lagMax; lag += 2) {
                final int to = from - direction * lag;
                float dot = 0f;
                float energy = 1f;
                for (int k = 0; k < match; k += 3) {
                    final float a = ring[(from - k) & (ring.length - 1)];
                    final float b = ring[(to - k) & (ring.length - 1)];
                    dot += a * b;
                    energy += b * b;
                }
                final float score = dot / (float) Math.sqrt(energy);
                if (score > bestScore) {
                    bestScore = score;
                    best = lag;
                }
            }
            oldDelay = delay;
            delay += direction * best;
            fade = fadeLen;
        }

        private float tap(float back) {
            float pos = w - back;
            if (pos < 0) pos += ring.length;
            final int i0 = (int) pos;
            final float f = pos - i0;
            return ring[i0 & (ring.length - 1)] * (1f - f) + ring[(i0 + 1) & (ring.length - 1)] * f;
        }

        /** Keeps the changed voice as loud as the original one. */
        private float loudness(float in, float out) {
            inPower += (in * in - inPower) * smooth;
            outPower += (out * out - outPower) * smooth;
            if (inPower > 10000f) {
                final float want = (float) Math.sqrt(inPower / (outPower + 1f));
                level += (Math.max(0.6f, Math.min(4f, want)) - level) * smooth;
            }
            return level;
        }

        private static float limit(float x) {
            final float knee = 22000f;
            final float a = Math.abs(x);
            if (a <= knee) return x;
            final float over = a - knee;
            final float range = 32767f - knee;
            return Math.signum(x) * (knee + range * over / (over + range));
        }
    }

    private static final class Biquad {
        private float b0, b1, b2, a1, a2, x1, x2, y1, y2;

        void reset() {
            x1 = x2 = y1 = y2 = 0f;
        }

        void lowpass(float fc, float rate) {
            final double w = 2.0 * Math.PI * fc / rate;
            final double cos = Math.cos(w);
            final double alpha = Math.sin(w) / (2.0 * 0.7071);
            final double a0 = 1.0 + alpha;
            b0 = (float) ((1.0 - cos) / 2.0 / a0);
            b1 = (float) ((1.0 - cos) / a0);
            b2 = b0;
            a1 = (float) (-2.0 * cos / a0);
            a2 = (float) ((1.0 - alpha) / a0);
            reset();
        }

        void highpass(float fc, float rate) {
            final double w = 2.0 * Math.PI * fc / rate;
            final double cos = Math.cos(w);
            final double alpha = Math.sin(w) / (2.0 * 0.7071);
            final double a0 = 1.0 + alpha;
            b0 = (float) ((1.0 + cos) / 2.0 / a0);
            b1 = (float) (-(1.0 + cos) / a0);
            b2 = b0;
            a1 = (float) (-2.0 * cos / a0);
            a2 = (float) ((1.0 - alpha) / a0);
            reset();
        }

        float run(float x) {
            final float y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2;
            x2 = x1;
            x1 = x;
            y2 = y1;
            y1 = y;
            return y;
        }
    }
}
