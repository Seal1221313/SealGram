/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.spy;

import android.location.Location;
import android.os.SystemClock;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.SealGram;

import java.util.Locale;
import java.util.Random;

/**
 * Geo spoof state and the single place where real coordinates are replaced.
 * Works inside the client only (no system mock location).
 */
public final class SealGeoSpoof {

    public static final class Country {
        public final String code;
        public final double lat;
        public final double lon;
        public final double radiusKm;

        Country(String code, double lat, double lon, double radiusKm) {
            this.code = code;
            this.lat = lat;
            this.lon = lon;
            this.radiusKm = radiusKm;
        }

        public String title() {
            Locale l = LocaleController.getInstance().getCurrentLocale();
            String name = new Locale("", code).getDisplayCountry(l != null ? l : Locale.getDefault());
            return name == null || name.isEmpty() ? code : name;
        }
    }

    private static final Country[] COUNTRIES = {
            new Country("UA", 50.4501, 30.5234, 7),
            new Country("PL", 52.2297, 21.0122, 6),
            new Country("DE", 52.5200, 13.4050, 7),
            new Country("FR", 48.8566, 2.3522, 6),
            new Country("GB", 51.5074, -0.1278, 7),
            new Country("US", 40.7128, -74.0060, 8),
            new Country("CA", 43.6532, -79.3832, 7),
            new Country("NL", 52.3676, 4.9041, 5),
            new Country("ES", 40.4168, -3.7038, 6),
            new Country("IT", 41.9028, 12.4964, 6),
            new Country("PT", 38.7223, -9.1393, 5),
            new Country("IE", 53.3498, -6.2603, 5),
            new Country("CZ", 50.0755, 14.4378, 5),
            new Country("AT", 48.2082, 16.3738, 5),
            new Country("CH", 47.3769, 8.5417, 4),
            new Country("SE", 59.3293, 18.0686, 6),
            new Country("NO", 59.9139, 10.7522, 5),
            new Country("FI", 60.1699, 24.9384, 5),
            new Country("LT", 54.6872, 25.2797, 4),
            new Country("LV", 56.9496, 24.1052, 4),
            new Country("EE", 59.4370, 24.7536, 4),
            new Country("RO", 44.4268, 26.1025, 6),
            new Country("BG", 42.6977, 23.3219, 5),
            new Country("HU", 47.4979, 19.0402, 5),
            new Country("MD", 47.0105, 28.8638, 4),
            new Country("GE", 41.7151, 44.8271, 4),
            new Country("TR", 41.0082, 28.9784, 9),
            new Country("AE", 25.2048, 55.2708, 8),
            new Country("IL", 32.0853, 34.7818, 5),
            new Country("KZ", 43.2220, 76.8512, 7),
            new Country("JP", 35.6762, 139.6503, 8),
            new Country("KR", 37.5665, 126.9780, 7),
            new Country("SG", 1.3521, 103.8198, 5),
            new Country("AU", -33.8688, 151.2093, 8),
            new Country("BR", -23.5505, -46.6333, 9),
            new Country("MX", 19.4326, -99.1332, 9),
    };

    private static final String K_ACTIVE = "geo_active";
    private static final String K_AUTO = "geo_auto_start";
    private static final String K_COUNTRY = "geo_country";
    private static final String K_LAT = "geo_lat";
    private static final String K_LON = "geo_lon";

    private static final Random RNG = new Random();
    private static volatile boolean initialized;

    private SealGeoSpoof() {
    }

    public static Country[] countries() {
        return COUNTRIES;
    }

    public static Country find(String code) {
        for (Country c : COUNTRIES) {
            if (c.code.equals(code)) {
                return c;
            }
        }
        return null;
    }

    private static void init() {
        if (initialized) {
            return;
        }
        synchronized (SealGeoSpoof.class) {
            if (initialized) {
                return;
            }
            initialized = true;
            if (autoStart() && hasTarget()) {
                SealGram.setPref(K_ACTIVE, true);
            }
        }
    }

    public static boolean hasTarget() {
        return !SealGram.stringPref(K_COUNTRY, "").isEmpty() && parse(K_LAT) != null && parse(K_LON) != null;
    }

    private static Double parse(String key) {
        try {
            String s = SealGram.stringPref(key, "");
            return s.isEmpty() ? null : Double.valueOf(s);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isActive() {
        init();
        return SealGram.pref(K_ACTIVE, false) && hasTarget();
    }

    public static void setActive(boolean active) {
        init();
        SealGram.setPref(K_ACTIVE, active);
    }

    /** Picks a random country and point, then turns the geo spoof on. Used when no country was chosen yet. */
    public static void activateRandom() {
        Country country = COUNTRIES[RNG.nextInt(COUNTRIES.length)];
        selectCountry(country.code);
        setActive(true);
    }

    public static boolean autoStart() {
        return SealGram.pref(K_AUTO, false);
    }

    public static void setAutoStart(boolean enabled) {
        SealGram.setPref(K_AUTO, enabled);
    }

    public static String countryCode() {
        return SealGram.stringPref(K_COUNTRY, "");
    }

    public static String countryTitle() {
        Country c = find(countryCode());
        return c == null ? null : c.title();
    }

    public static String coordsText() {
        Double lat = parse(K_LAT);
        Double lon = parse(K_LON);
        if (lat == null || lon == null) {
            return "";
        }
        return String.format(Locale.US, "%.5f, %.5f", lat, lon);
    }

    /** Pick a country and a random point within its city radius; the point stays fixed until re-rolled. */
    public static void selectCountry(String code) {
        Country c = find(code);
        if (c == null) {
            return;
        }
        SealGram.setStringPref(K_COUNTRY, c.code);
        rollPoint(c);
    }

    public static void rerollPoint() {
        Country c = find(countryCode());
        if (c != null) {
            rollPoint(c);
        }
    }

    private static void rollPoint(Country c) {
        double dist = Math.sqrt(RNG.nextDouble()) * c.radiusKm;
        double bearing = RNG.nextDouble() * Math.PI * 2;
        double lat = c.lat + (dist * Math.cos(bearing)) / 111.32;
        double lon = c.lon + (dist * Math.sin(bearing)) / (111.32 * Math.cos(Math.toRadians(c.lat)));
        SealGram.setStringPref(K_LAT, Double.toString(lat));
        SealGram.setStringPref(K_LON, Double.toString(lon));
    }

    /** Replaces a real fix. Null or inactive input is returned unchanged. */
    public static Location fix(Location src) {
        if (src == null || !isActive()) {
            return src;
        }
        return build();
    }

    /** Like {@link #fix}, but a missing real fix is also replaced while the spoof is on. */
    public static Location fixOrCurrent(Location src) {
        if (!isActive()) {
            return src;
        }
        return build();
    }

    public static Location current() {
        return isActive() ? build() : null;
    }

    private static Location build() {
        Double lat = parse(K_LAT);
        Double lon = parse(K_LON);
        if (lat == null || lon == null) {
            return null;
        }
        Location l = new Location("gps");
        l.setLatitude(lat + (RNG.nextDouble() - 0.5) * 0.00008);
        l.setLongitude(lon + (RNG.nextDouble() - 0.5) * 0.00010);
        l.setAccuracy(6f + RNG.nextFloat() * 14f);
        l.setAltitude(30 + RNG.nextDouble() * 40);
        l.setSpeed(0f);
        l.setTime(System.currentTimeMillis());
        l.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
        return l;
    }
}
