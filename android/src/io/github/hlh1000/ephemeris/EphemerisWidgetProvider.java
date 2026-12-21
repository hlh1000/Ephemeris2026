package io.github.hlh1000.ephemeris;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.view.View;
import android.widget.RemoteViews;

import java.util.Locale;

public class EphemerisWidgetProvider extends AppWidgetProvider {

    private static final int[] SIGN_DRAWABLES = {
            R.drawable.glyph_sign_ari,
            R.drawable.glyph_sign_taur,
            R.drawable.glyph_sign_gem,
            R.drawable.glyph_sign_can,
            R.drawable.glyph_sign_leo,
            R.drawable.glyph_sign_vir,
            R.drawable.glyph_sign_lib,
            R.drawable.glyph_sign_sco,
            R.drawable.glyph_sign_sag,
            R.drawable.glyph_sign_cap,
            R.drawable.glyph_sign_aqu,
            R.drawable.glyph_sign_pisc
    };

    private static final String[] SIGN_ABBR = {
            "Ari", "Taur", "Gem", "Can", "Leo", "Vir",
            "Lib", "Sco", "Sag", "Cap", "Aqu", "Pisc"
    };

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId);
        }
    }

    public static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName provider = new ComponentName(context, EphemerisWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(provider);
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    private static void updateWidget(Context context, AppWidgetManager manager, int appWidgetId) {
        SharedPreferences p = WidgetStore.prefs(context);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.ephemeris_widget);

        // Left: Last Moon Aspect -> [Moon] [Aspect shape] [Planet] + [sign] time [sign]
        int lastPlanetRes = planetDrawable(p.getString(WidgetStore.KEY_LAST_PLANET, ""));
        int lastAspectRes = aspectDrawable(p.getString(WidgetStore.KEY_LAST_ASPECT, ""));
        int lastMoonSignRes = signDrawable(p.getString(WidgetStore.KEY_LAST_MOON_SIGN, ""));
        int lastPlanetSignRes = signDrawable(p.getString(WidgetStore.KEY_LAST_PLANET_SIGN, ""));

        views.setImageViewResource(R.id.widget_last_moon_img, R.drawable.glyph_planet_moon);
        setOptionalImage(views, R.id.widget_last_aspect_img, lastAspectRes);
        setOptionalImage(views, R.id.widget_last_planet_img, lastPlanetRes);
        setOptionalImage(views, R.id.widget_last_moon_sign_img, lastMoonSignRes);
        setOptionalImage(views, R.id.widget_last_planet_sign_img, lastPlanetSignRes);
        views.setTextViewText(R.id.widget_last_time, p.getString(WidgetStore.KEY_LAST_TIME, "—"));

        // Center: Next Moon Aspect Hero (or Void of Course)
        String heroLabel = p.getString(WidgetStore.KEY_HERO_LABEL, "NEXT MOON");
        boolean isVoc = p.getBoolean(WidgetStore.KEY_HERO_IS_VOC, false);
        long vocUntilMs = p.getLong(WidgetStore.KEY_HERO_VOC_UNTIL_MS, 0L);
        long nowMs = System.currentTimeMillis();
        views.setImageViewResource(R.id.widget_hero_moon_img, R.drawable.glyph_planet_moon);

        if (isVoc) {
            int nextSignRes = signDrawable(p.getString(WidgetStore.KEY_HERO_NEXT_SIGN, ""));
            int heroMoonSignRes = signDrawable(p.getString(WidgetStore.KEY_HERO_MOON_SIGN, ""));
            if (vocUntilMs > 0L && nowMs >= vocUntilMs) {
                // Moon has already entered the next sign since last sync
                views.setTextViewText(R.id.widget_hero_label, "NEXT MOON");
                views.setViewVisibility(R.id.widget_hero_aspect_img, View.GONE);
                setOptionalImage(views, R.id.widget_hero_planet_img, nextSignRes);
                setOptionalImage(views, R.id.widget_hero_moon_sign_img, nextSignRes);
                views.setViewVisibility(R.id.widget_hero_planet_sign_img, View.GONE);
                views.setTextViewText(R.id.widget_hero_time, "Tap to sync");
            } else {
                views.setTextViewText(R.id.widget_hero_label, "VOID OF COURSE");
                views.setImageViewResource(R.id.widget_hero_aspect_img, R.drawable.glyph_arrow_right);
                views.setViewVisibility(R.id.widget_hero_aspect_img, View.VISIBLE);
                setOptionalImage(views, R.id.widget_hero_planet_img, nextSignRes);
                setOptionalImage(views, R.id.widget_hero_moon_sign_img, heroMoonSignRes);
                views.setViewVisibility(R.id.widget_hero_planet_sign_img, View.GONE);
                views.setTextViewText(R.id.widget_hero_time, p.getString(WidgetStore.KEY_HERO_TIME, "Tap to sync"));
            }
        } else {
            views.setTextViewText(R.id.widget_hero_label, heroLabel);
            int heroPlanetRes = planetDrawable(p.getString(WidgetStore.KEY_HERO_PLANET, ""));
            int heroAspectRes = aspectDrawable(p.getString(WidgetStore.KEY_HERO_ASPECT, ""));
            int heroMoonSignRes = signDrawable(p.getString(WidgetStore.KEY_HERO_MOON_SIGN, ""));
            int heroPlanetSignRes = signDrawable(p.getString(WidgetStore.KEY_HERO_PLANET_SIGN, ""));
            setOptionalImage(views, R.id.widget_hero_aspect_img, heroAspectRes);
            setOptionalImage(views, R.id.widget_hero_planet_img, heroPlanetRes);
            setOptionalImage(views, R.id.widget_hero_moon_sign_img, heroMoonSignRes);
            setOptionalImage(views, R.id.widget_hero_planet_sign_img, heroPlanetSignRes);
            views.setTextViewText(R.id.widget_hero_time, p.getString(WidgetStore.KEY_HERO_TIME, "Tap to sync"));
        }

        // Right: Rising Sign (AstroChart zodiac glyph + deg°min′)
        if (p.getBoolean(WidgetStore.KEY_HAS_COORDS, false)) {
            double lat = p.getFloat(WidgetStore.KEY_LAT, 0f);
            double lon = p.getFloat(WidgetStore.KEY_LON, 0f);
            double asc = computeAscendantDeg(System.currentTimeMillis(), lat, lon);
            int idx = ((int) Math.floor(asc / 30.0)) % 12;
            if (idx < 0) idx += 12;
            double within = asc - idx * 30.0;
            int d = (int) Math.floor(within);
            int m = (int) Math.floor((within - d) * 60.0);

            views.setImageViewResource(R.id.widget_asc_glyph_img, SIGN_DRAWABLES[idx]);
            views.setTextViewText(R.id.widget_asc_deg, String.format(Locale.US, "%d°%02d′", d, m));
        } else {
            int ascSignRes = signDrawable(p.getString(WidgetStore.KEY_ASC_SIGN, "Ari"));
            setOptionalImage(views, R.id.widget_asc_glyph_img, ascSignRes != 0 ? ascSignRes : R.drawable.glyph_sign_ari);
            views.setTextViewText(R.id.widget_asc_deg, p.getString(WidgetStore.KEY_ASC_DEG, "—"));
        }

        // Tapping anywhere on the widget opens Ephemeris
        Intent launchIntent = new Intent(context, MainActivity.class);
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, launchIntent, flags);
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent);

        manager.updateAppWidget(appWidgetId, views);
    }

    private static void setOptionalImage(RemoteViews views, int viewId, int resId) {
        if (resId != 0) {
            views.setImageViewResource(viewId, resId);
            views.setViewVisibility(viewId, View.VISIBLE);
        } else {
            views.setViewVisibility(viewId, View.GONE);
        }
    }

    private static int planetDrawable(String name) {
        if (name == null) return 0;
        switch (name.trim().toLowerCase(Locale.US)) {
            case "sun": return R.drawable.glyph_planet_sun;
            case "moon": return R.drawable.glyph_planet_moon;
            case "mercury": return R.drawable.glyph_planet_mercury;
            case "venus": return R.drawable.glyph_planet_venus;
            case "mars": return R.drawable.glyph_planet_mars;
            case "jupiter": return R.drawable.glyph_planet_jupiter;
            case "saturn": return R.drawable.glyph_planet_saturn;
            case "uranus": return R.drawable.glyph_planet_uranus;
            case "neptune": return R.drawable.glyph_planet_neptune;
            case "pluto": return R.drawable.glyph_planet_pluto;
            default: return 0;
        }
    }

    private static int aspectDrawable(String name) {
        if (name == null) return 0;
        String lower = name.trim().toLowerCase(Locale.US);
        if (lower.startsWith("conj")) return R.drawable.glyph_aspect_conjunct;
        if (lower.startsWith("sext")) return R.drawable.glyph_aspect_sextile;
        if (lower.startsWith("sq")) return R.drawable.glyph_aspect_square;
        if (lower.startsWith("tr")) return R.drawable.glyph_aspect_trine;
        if (lower.startsWith("opp")) return R.drawable.glyph_aspect_opposition;
        return 0;
    }

    private static int signDrawable(String abbr) {
        if (abbr == null) return 0;
        String trimmed = abbr.trim();
        for (int i = 0; i < SIGN_ABBR.length; i++) {
            if (SIGN_ABBR[i].equalsIgnoreCase(trimmed)) {
                return SIGN_DRAWABLES[i];
            }
        }
        String lower = trimmed.toLowerCase(Locale.US);
        if (lower.startsWith("ari")) return R.drawable.glyph_sign_ari;
        if (lower.startsWith("tau")) return R.drawable.glyph_sign_taur;
        if (lower.startsWith("gem")) return R.drawable.glyph_sign_gem;
        if (lower.startsWith("can")) return R.drawable.glyph_sign_can;
        if (lower.startsWith("leo")) return R.drawable.glyph_sign_leo;
        if (lower.startsWith("vir")) return R.drawable.glyph_sign_vir;
        if (lower.startsWith("lib")) return R.drawable.glyph_sign_lib;
        if (lower.startsWith("sco")) return R.drawable.glyph_sign_sco;
        if (lower.startsWith("sag")) return R.drawable.glyph_sign_sag;
        if (lower.startsWith("cap")) return R.drawable.glyph_sign_cap;
        if (lower.startsWith("aqu")) return R.drawable.glyph_sign_aqu;
        if (lower.startsWith("pis")) return R.drawable.glyph_sign_pisc;
        return 0;
    }

    private static double n360(double deg) {
        double r = deg % 360.0;
        return r < 0 ? r + 360.0 : r;
    }

    /** Matches the GMST/obliquity fallback formula in index.html for offline widget ticks. */
    private static double computeAscendantDeg(long epochMs, double latDeg, double lonDeg) {
        double jd = epochMs / 86400000.0 + 2440587.5;
        double t = (jd - 2451545.0) / 36525.0;
        double gmst = n360(
                280.46061837
                        + 360.98564736629 * (jd - 2451545.0)
                        + 0.000387933 * t * t
                        - (t * t * t) / 38710000.0
        );
        double lst = Math.toRadians(n360(gmst + lonDeg));
        double eps = Math.toRadians(23.439291 - 0.0130042 * t);
        double lat = Math.toRadians(latDeg);
        return n360(Math.toDegrees(Math.atan2(
                -Math.cos(lst),
                Math.sin(lst) * Math.cos(eps) + Math.tan(lat) * Math.sin(eps)
        )));
    }
}
