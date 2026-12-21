package io.github.hlh1000.ephemeris;

import android.content.Context;
import android.content.SharedPreferences;

public final class WidgetStore {

    private static final String PREFS_NAME = "ephemeris_widget_prefs";

    public static final String KEY_LAST_PLANET = "last_planet";
    public static final String KEY_LAST_ASPECT = "last_aspect";
    public static final String KEY_LAST_MOON_SIGN = "last_moon_sign";
    public static final String KEY_LAST_PLANET_SIGN = "last_planet_sign";
    public static final String KEY_LAST_TIME = "last_time";

    public static final String KEY_HERO_LABEL = "hero_label";
    public static final String KEY_HERO_IS_VOC = "hero_is_voc";
    public static final String KEY_HERO_PLANET = "hero_planet";
    public static final String KEY_HERO_ASPECT = "hero_aspect";
    public static final String KEY_HERO_MOON_SIGN = "hero_moon_sign";
    public static final String KEY_HERO_PLANET_SIGN = "hero_planet_sign";
    public static final String KEY_HERO_NEXT_SIGN = "hero_next_sign";
    public static final String KEY_HERO_TIME = "hero_time";
    public static final String KEY_HERO_VOC_UNTIL_MS = "hero_voc_until_ms";

    public static final String KEY_ASC_SIGN = "asc_sign";
    public static final String KEY_ASC_DEG = "asc_deg";

    public static final String KEY_HAS_COORDS = "has_coords";
    public static final String KEY_LAT = "lat";
    public static final String KEY_LON = "lon";
    public static final String KEY_UPDATED_MS = "updated_ms";

    private WidgetStore() {}

    public static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void saveSnapshot(
            Context context,
            String lastPlanet,
            String lastAspect,
            String lastMoonSign,
            String lastPlanetSign,
            String lastTime,
            String heroLabel,
            boolean heroIsVoc,
            String heroPlanet,
            String heroAspect,
            String heroMoonSign,
            String heroPlanetSign,
            String heroNextSign,
            String heroTime,
            long heroVocUntilMs,
            String ascSign,
            String ascDeg,
            boolean hasCoords,
            double lat,
            double lon
    ) {
        SharedPreferences.Editor editor = prefs(context).edit();
        editor.putString(KEY_LAST_PLANET, safe(lastPlanet, ""));
        editor.putString(KEY_LAST_ASPECT, safe(lastAspect, ""));
        editor.putString(KEY_LAST_MOON_SIGN, safe(lastMoonSign, ""));
        editor.putString(KEY_LAST_PLANET_SIGN, safe(lastPlanetSign, ""));
        editor.putString(KEY_LAST_TIME, safe(lastTime, "—"));

        editor.putString(KEY_HERO_LABEL, safe(heroLabel, "NEXT MOON"));
        editor.putBoolean(KEY_HERO_IS_VOC, heroIsVoc);
        editor.putString(KEY_HERO_PLANET, safe(heroPlanet, ""));
        editor.putString(KEY_HERO_ASPECT, safe(heroAspect, ""));
        editor.putString(KEY_HERO_MOON_SIGN, safe(heroMoonSign, ""));
        editor.putString(KEY_HERO_PLANET_SIGN, safe(heroPlanetSign, ""));
        editor.putString(KEY_HERO_NEXT_SIGN, safe(heroNextSign, ""));
        editor.putString(KEY_HERO_TIME, safe(heroTime, "Tap to sync"));
        editor.putLong(KEY_HERO_VOC_UNTIL_MS, heroVocUntilMs);

        editor.putString(KEY_ASC_SIGN, safe(ascSign, "Ari"));
        editor.putString(KEY_ASC_DEG, safe(ascDeg, "—"));

        editor.putBoolean(KEY_HAS_COORDS, hasCoords);
        if (hasCoords) {
            editor.putFloat(KEY_LAT, (float) lat);
            editor.putFloat(KEY_LON, (float) lon);
        }
        editor.putLong(KEY_UPDATED_MS, System.currentTimeMillis());
        editor.apply();
    }

    private static String safe(String value, String fallback) {
        if (value == null) return fallback;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }
}
