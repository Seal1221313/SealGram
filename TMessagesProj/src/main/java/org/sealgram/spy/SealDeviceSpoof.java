/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.spy;

import android.content.pm.PackageInfo;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.SealGram;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;

import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Device spoof state backed by the built-in device database ({@link SealDeviceDb}).
 *
 * Spoofing is strictly opt-in: on the first launch after installing this version the state is
 * migrated to "off" (STATE_VERSION = 2), so users who already had SealGram keep their real
 * device data until they enable spoofing or pick/regenerate a device in settings.
 *
 * There is no silent random pick on enable: if no device has been chosen yet, the user must
 * explicitly pick one from the database or press "regenerate" (random).
 *
 * The chosen device (model + Android/iOS system version + official Telegram build) is stored
 * in SharedPreferences and never changes on restart or app update; it changes only when the
 * user regenerates/picks a device or clears app data. Language fields stay real.
 */
public final class SealDeviceSpoof {

    public static final class Device {
        public final String brand;   // Build.MANUFACTURER for Android, "Apple" for iPhone
        public final String model;   // Build.MODEL for Android, marketing name for iPhone
        public final int sdk;        // Build.VERSION.SDK_INT for Android, 0 for iOS
        public final boolean ios;
        public final String iosVersion;
        public final String iosAppVersion;

        Device(String brand, String model, int sdk) {
            this.brand = brand;
            this.model = model;
            this.sdk = sdk;
            this.ios = false;
            this.iosVersion = null;
            this.iosAppVersion = null;
        }

        Device(String brand, String model, String iosVersion, String iosAppVersion) {
            this.brand = brand;
            this.model = model;
            this.sdk = 0;
            this.ios = true;
            this.iosVersion = iosVersion;
            this.iosAppVersion = iosAppVersion;
        }

        /** Android: manufacturer + Build.MODEL. iPhone: marketing name (like official Telegram iOS). */
        public String deviceModel() {
            return ios ? model : brand + model;
        }

        public String label() {
            return ios ? "Apple " + model : brand + " " + model;
        }

        public String osLabel() {
            if (ios) {
                return "iOS " + iosVersion;
            }
            return "Android " + SealDeviceSpoof.androidRelease(sdk) + " (SDK " + sdk + ")";
        }
    }

    private static final String K_ENABLED = "device_spoof_enabled";
    private static final String K_STATE = "device_spoof_state_version";
    private static final String K_BRAND = "device_spoof_brand";
    private static final String K_MODEL = "device_spoof_model";
    private static final String K_SDK = "device_spoof_sdk";
    private static final String K_IOS = "device_spoof_ios_version";
    private static final String K_APP = "device_spoof_app_version";

    /** Bumped when the default/opt-in behaviour changes. Version 1 was auto-enabled at install. */
    private static final int STATE_VERSION = 2;

    private static final Random RNG = new Random();

    private SealDeviceSpoof() {
    }

    /**
     * One-time migration: every install that has not seen STATE_VERSION 2 is forced to "off".
     * This covers both fresh installs and users updating from builds where spoofing was auto-enabled.
     */
    private static synchronized void ensureState() {
        if (SealGram.intPref(K_STATE, 0) < STATE_VERSION) {
            SealGram.setPref(K_ENABLED, false);
            SealGram.setIntPref(K_STATE, STATE_VERSION);
        }
    }

    private static boolean hasStoredDevice() {
        if (SealGram.stringPref(K_BRAND, "").isEmpty() || SealGram.stringPref(K_MODEL, "").isEmpty()) {
            return false;
        }
        return SealGram.intPref(K_SDK, 0) > 0 || !SealGram.stringPref(K_IOS, "").isEmpty();
    }

    private static Device storedDevice() {
        String brand = SealGram.stringPref(K_BRAND, "");
        String model = SealGram.stringPref(K_MODEL, "");
        String ios = SealGram.stringPref(K_IOS, "");
        if (!ios.isEmpty()) {
            return new Device(brand, model, ios, SealGram.stringPref(K_APP, ""));
        }
        return new Device(brand, model, SealGram.intPref(K_SDK, 0));
    }

    private static void storeDevice(Device device, boolean refreshAppVersion) {
        SealGram.setStringPref(K_BRAND, device.brand);
        SealGram.setStringPref(K_MODEL, device.model);
        if (device.ios) {
            SealGram.setIntPref(K_SDK, 0);
            SealGram.setStringPref(K_IOS, device.iosVersion);
            SealGram.setStringPref(K_APP, device.iosAppVersion != null && !device.iosAppVersion.isEmpty()
                    ? device.iosAppVersion : officialIosAppVersion());
        } else {
            SealGram.setIntPref(K_SDK, device.sdk);
            SealGram.setStringPref(K_IOS, "");
            if (refreshAppVersion || SealGram.stringPref(K_APP, "").isEmpty()) {
                SealGram.setStringPref(K_APP, officialAppVersion());
            }
        }
    }

    /** Creates a stored selection if there is none yet. Only used to repair corrupted enabled state. */
    private static void ensureSelectionLocked() {
        if (!hasStoredDevice()) {
            Device[] pool = SealDeviceDb.all();
            storeDevice(randomDevice(null, pool), true);
        } else if (SealGram.stringPref(K_APP, "").isEmpty()) {
            Device device = storedDevice();
            SealGram.setStringPref(K_APP, device.ios ? officialIosAppVersion() : officialAppVersion());
        }
    }

    private static Device randomDevice(Device exclude, Device[] pool) {
        if (pool == null || pool.length == 0) {
            return new Device("Google", "Pixel 8", 35);
        }
        if (pool.length == 1 || exclude == null) {
            return pool[RNG.nextInt(pool.length)];
        }
        String excludeKey = excludeKey(exclude);
        for (int attempt = 0; attempt < 64; attempt++) {
            Device candidate = pool[RNG.nextInt(pool.length)];
            if (!excludeKey(candidate).equals(excludeKey)) {
                return candidate;
            }
        }
        return pool[RNG.nextInt(pool.length)];
    }

    private static String excludeKey(Device device) {
        return device.brand + "|" + device.model + "|" + device.sdk + "|" + device.iosVersion;
    }

    /** Device database (for the picker in settings). */
    public static Device[] devices() {
        return SealDeviceDb.all();
    }

    public static synchronized boolean hasSelection() {
        ensureState();
        return hasStoredDevice();
    }

    public static synchronized boolean isEnabled() {
        ensureState();
        return SealGram.pref(K_ENABLED, false);
    }

    /**
     * Enables only if a device was already chosen explicitly (or generated with reroll).
     * Never picks a random device silently.
     */
    public static synchronized void setEnabled(boolean enabled) {
        ensureState();
        if (enabled && !hasStoredDevice()) {
            return;
        }
        SealGram.setPref(K_ENABLED, enabled);
        apply();
    }

    /** Explicitly generates a new random device, persists it and enables/applies spoofing. */
    public static synchronized void reroll() {
        ensureState();
        Device current = hasStoredDevice() ? storedDevice() : null;
        Device next = randomDevice(current, SealDeviceDb.all());
        storeDevice(next, true);
        SealGram.setPref(K_ENABLED, true);
        apply();
    }

    /** Explicitly picks a specific device from the database, persists it and enables/applies spoofing. */
    public static synchronized void select(Device device) {
        if (device == null || device.brand == null || device.brand.isEmpty()
                || device.model == null || device.model.isEmpty()) {
            return;
        }
        if (!device.ios && device.sdk <= 0) {
            return;
        }
        if (device.ios && (device.iosVersion == null || device.iosVersion.isEmpty())) {
            return;
        }
        ensureState();
        storeDevice(device, true);
        SealGram.setPref(K_ENABLED, true);
        apply();
    }

    /** Non-null spoofed device_model when spoofing is enabled. */
    public static synchronized String spoofDeviceModel() {
        ensureState();
        if (!SealGram.pref(K_ENABLED, false)) {
            return null;
        }
        ensureSelectionLocked();
        return storedDevice().deviceModel();
    }

    public static synchronized String spoofSystemVersion() {
        ensureState();
        ensureSelectionLocked();
        Device device = storedDevice();
        return device.ios ? device.iosVersion : "SDK " + device.sdk;
    }

    public static synchronized String spoofAppVersion() {
        ensureState();
        ensureSelectionLocked();
        Device device = storedDevice();
        String stored = SealGram.stringPref(K_APP, "");
        if (!stored.isEmpty()) {
            return stored;
        }
        return device.ios ? officialIosAppVersion() : officialAppVersion();
    }

    /** Stored device label or null when no device has been chosen yet. */
    public static synchronized String deviceLabel() {
        ensureState();
        if (!hasStoredDevice()) {
            return null;
        }
        return storedDevice().label();
    }

    public static synchronized int spoofSdk() {
        ensureState();
        if (!hasStoredDevice()) {
            return 0;
        }
        return SealGram.intPref(K_SDK, 0);
    }

    /** e.g. "Android 14 (SDK 34)" or "iOS 26.1", or null when no device has been chosen yet. */
    public static String systemVersionLabel() {
        synchronized (SealDeviceSpoof.class) {
            ensureState();
            if (!hasStoredDevice()) {
                return null;
            }
            return storedDevice().osLabel();
        }
    }

    public static synchronized String appVersionLabel() {
        ensureState();
        if (!hasStoredDevice()) {
            return null;
        }
        Device device = storedDevice();
        String stored = SealGram.stringPref(K_APP, "");
        if (!stored.isEmpty()) {
            return stored;
        }
        return device.ios ? officialIosAppVersion() : officialAppVersion();
    }

    public static String androidRelease(int sdk) {
        switch (sdk) {
            case 36: return "16";
            case 35: return "15";
            case 34: return "14";
            case 33: return "13";
            case 32: return "12L";
            case 31: return "12";
            case 30: return "11";
            case 29: return "10";
            case 28: return "9";
            case 27: return "8.1";
            case 26: return "8.0";
            case 25: return "7.1";
            case 24: return "7.0";
            case 23: return "6.0";
            default: return String.valueOf(sdk);
        }
    }

    /** Applies the current choice (spoofed or real) to every initialized account immediately. */
    public static void apply() {
        String model;
        String systemVersion;
        String appVersion;
        synchronized (SealDeviceSpoof.class) {
            ensureState();
            if (SealGram.pref(K_ENABLED, false)) {
                ensureSelectionLocked();
                Device device = storedDevice();
                model = device.deviceModel();
                systemVersion = device.ios ? device.iosVersion : "SDK " + device.sdk;
                String stored = SealGram.stringPref(K_APP, "");
                appVersion = !stored.isEmpty() ? stored : (device.ios ? officialIosAppVersion() : officialAppVersion());
            } else {
                model = realDeviceModel();
                systemVersion = "SDK " + android.os.Build.VERSION.SDK_INT;
                appVersion = realAppVersion();
            }
        }
        try {
            ConnectionsManager.applyDeviceInfo(model, systemVersion, appVersion);
        } catch (Throwable ignore) {
        }
    }

    /** Used by the local "current session" placeholder on the Devices screen. */
    public static void applyToSession(TLRPC.TL_authorization session) {
        if (session == null) {
            return;
        }
        synchronized (SealDeviceSpoof.class) {
            ensureState();
            if (!SealGram.pref(K_ENABLED, false)) {
                return;
            }
            ensureSelectionLocked();
            Device device = storedDevice();
            session.device_model = device.deviceModel();
            session.system_version = device.ios ? device.iosVersion : "SDK " + device.sdk;
            String stored = SealGram.stringPref(K_APP, "");
            session.app_version = !stored.isEmpty() ? stored : (device.ios ? officialIosAppVersion() : officialAppVersion());
        }
    }

    /** Device model for local placeholders (spoofed when active, real otherwise). */
    public static synchronized String sessionDeviceModel() {
        ensureState();
        if (SealGram.pref(K_ENABLED, false)) {
            ensureSelectionLocked();
            return storedDevice().deviceModel();
        }
        return android.os.Build.MANUFACTURER + android.os.Build.MODEL;
    }

    public static String realDeviceModel() {
        String model = android.os.Build.MANUFACTURER + android.os.Build.MODEL;
        return model == null || model.trim().isEmpty() ? "Android unknown" : model;
    }

    public static String realAppVersion() {
        try {
            PackageInfo pInfo = ApplicationLoader.applicationContext.getPackageManager()
                    .getPackageInfo(ApplicationLoader.applicationContext.getPackageName(), 0);
            String version = pInfo.versionName + " (" + pInfo.versionCode + ")";
            if (BuildVars.DEBUG_PRIVATE_VERSION) {
                version += " pbeta";
            } else if (BuildVars.DEBUG_VERSION) {
                version += " beta";
            }
            return version;
        } catch (Exception e) {
            return "App version unknown";
        }
    }

    /**
     * Official-looking Telegram Android app_version for the current base version.
     * CI builds are "13.4.3-b<run> (<(7403+run+1000)*10+abi>)"; the official build is
     * "13.4.3 (74039)" (base code * 10 + afat abi digit).
     */
    public static String officialAppVersion() {
        try {
            PackageInfo pInfo = ApplicationLoader.applicationContext.getPackageManager()
                    .getPackageInfo(ApplicationLoader.applicationContext.getPackageName(), 0);
            String cleanName = cleanVersionName(pInfo.versionName);
            int versionCode = pInfo.versionCode;
            Matcher matcher = Pattern.compile("^(.*?)-b(\\d+)$").matcher(cleanName);
            if (matcher.matches()) {
                String baseName = matcher.group(1);
                int run = Integer.parseInt(matcher.group(2));
                int abiDigit = versionCode % 10;
                int baseCode = (versionCode - abiDigit) / 10 - 1000 - run;
                if (baseCode > 0) {
                    return baseName + " (" + (baseCode * 10 + abiDigit) + ")";
                }
                return baseName;
            }
            if (cleanName.isEmpty()) {
                return "Telegram Android";
            }
            return cleanName + " (" + versionCode + ")";
        } catch (Exception e) {
            return "13.4.3 (74039)";
        }
    }

    /** Official-looking Telegram iOS build number for the current base version, e.g. "13.4.3 (3043)". */
    public static String officialIosAppVersion() {
        String base = officialBaseName();
        try {
            String[] parts = base.split("\\.");
            int minor = parts.length > 1 ? Integer.parseInt(parts[1].replaceAll("[^0-9]", "")) : 0;
            int patch = parts.length > 2 ? Integer.parseInt(parts[2].replaceAll("[^0-9]", "")) : 0;
            int build = 3000 + minor * 10 + patch;
            return base + " (" + build + ")";
        } catch (Throwable ignore) {
            return base + " (3043)";
        }
    }

    private static String officialBaseName() {
        try {
            PackageInfo pInfo = ApplicationLoader.applicationContext.getPackageManager()
                    .getPackageInfo(ApplicationLoader.applicationContext.getPackageName(), 0);
            String cleanName = cleanVersionName(pInfo.versionName);
            Matcher matcher = Pattern.compile("^(.*?)-b(\\d+)$").matcher(cleanName);
            if (matcher.matches()) {
                return matcher.group(1);
            }
            return cleanName.isEmpty() ? "13.4.3" : cleanName;
        } catch (Exception e) {
            return "13.4.3";
        }
    }

    private static String cleanVersionName(String versionName) {
        String cleanName = versionName == null ? "" : versionName;
        if (cleanName.endsWith(" pbeta")) {
            cleanName = cleanName.substring(0, cleanName.length() - 6);
        } else if (cleanName.endsWith(" beta")) {
            cleanName = cleanName.substring(0, cleanName.length() - 5);
        }
        if (cleanName.endsWith(".beta")) {
            cleanName = cleanName.substring(0, cleanName.length() - 5);
        }
        return cleanName;
    }
}
