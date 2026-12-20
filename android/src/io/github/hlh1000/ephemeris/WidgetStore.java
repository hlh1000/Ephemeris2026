package io.github.hlh1000.ephemeris;

import android.content.Context;
import android.content.SharedPreferences;

public final class WidgetStore {

    private static final String PREFS_NAME = "ephemeris_widget_prefs";

    public static final String KEY_LAST_GLYPHS = "last_glyphs";
    public static final String KEY_LAST_META = "last_meta";
    public static final String KEY_LAST_TIME = "last_time";

    public static final String KEY_HERO_LABEL = "hero_label";
    public static final String KEY_HERO_GLYPHS = "hero_glyphs";
    public static final String KEY_HERO_ASPECT = "hero_aspect";
    public static final String KEY_HERO_TIME = "hero_time";

    public static final String KEY_ASC_GLYPH = "asc_glyph";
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
            String lastGlyphs,
            String lastMeta,
            String lastTime,
            String heroLabel,
            String heroGlyphs,
            String heroAspect,
            String heroTime,
            String ascGlyph,
            String ascSign,
            String ascDeg,
            boolean hasCoords,
            double lat,
            double lon
    ) {
        SharedPreferences.Editor editor = prefs(context).edit();
        editor.putString(KEY_LAST_GLYPHS, safe(lastGlyphs, "☽ —"));
        editor.putString(KEY_LAST_META, safe(lastMeta, "—"));
        editor.putString(KEY_LAST_TIME, safe(lastTime, ""));

        editor.putString(KEY_HERO_LABEL, safe(heroLabel, "NEXT MOON"));
        editor.putString(KEY_HERO_GLYPHS, safe(heroGlyphs, "☽ —"));
        editor.putString(KEY_HERO_ASPECT, safe(heroAspect, "Open to sync"));
        editor.putString(KEY_HERO_TIME, safe(heroTime, ""));

        editor.putString(KEY_ASC_GLYPH, safe(ascGlyph, "ASC"));
        editor.putString(KEY_ASC_SIGN, safe(ascSign, "—"));
        editor.putString(KEY_ASC_DEG, safe(ascDeg, ""));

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
