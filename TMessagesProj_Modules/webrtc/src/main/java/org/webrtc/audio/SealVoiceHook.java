/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.webrtc.audio;

import java.nio.ByteBuffer;

/**
 * Tiny bridge between the WebRTC audio module and SealGram's voice changer.
 * The module must not depend on the app, so the app installs a factory here
 * once at startup and the audio thread calls it only while a call is active.
 */
public final class SealVoiceHook {

    public interface Processor {
        void process(ByteBuffer buffer, int bytes);
    }

    public interface Factory {
        boolean enabled();

        Processor create(int sampleRate, int channels);
    }

    public static volatile Factory factory;

    private SealVoiceHook() {
    }
}
