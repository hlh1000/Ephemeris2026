package io.github.hlh1000.ephemeris;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.widget.RemoteViews;

import java.util.Locale;

public class EphemerisWidgetProvider extends AppWidgetProvider {

    private static final String[] SIGN_GLYPHS = {
            "♈", "♉", "♊", "♋", "♌", "♍",
            "♎", "♏", "♐", "♑", "♒", "♓"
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

        // Left: Last Moon Aspect
        views.setTextViewText(R.id.widget_last_glyphs, p.getString(WidgetStore.KEY_LAST_GLYPHS, "☽ —"));
        views.setTextViewText(R.id.widget_last_meta, p.getString(WidgetStore.KEY_LAST_META, "—"));
        views.setTextViewText(R.id.widget_last_time, p.getString(WidgetStore.KEY_LAST_TIME, ""));

        // Center: Next Moon Aspect Hero (or Void of Course)
        views.setTextViewText(R.id.widget_hero_label, p.getString(WidgetStore.KEY_HERO_LABEL, "NEXT MOON"));
        views.setTextViewText(R.id.widget_hero_glyphs, p.getString(WidgetStore.KEY_HERO_GLYPHS, "☽ —"));
        views.setTextViewText(R.id.widget_hero_aspect, p.getString(WidgetStore.KEY_HERO_ASPECT, "Tap to sync"));
        views.setTextViewText(R.id.widget_hero_time, p.getString(WidgetStore.KEY_HERO_TIME, ""));

        // Right: Rising Sign (recomputed live from cached coordinates when available)
        if (p.getBoolean(WidgetStore.KEY_HAS_COORDS, false)) {
            double lat = p.getFloat(WidgetStore.KEY_LAT, 0f);
            double lon = p.getFloat(WidgetStore.KEY_LON, 0f);
            double asc = computeAscendantDeg(System.currentTimeMillis(), lat, lon);
            int idx = ((int) Math.floor(asc / 30.0)) % 12;
            if (idx < 0) idx += 12;
            double within = asc - idx * 30.0;
            int d = (int) Math.floor(within);
            int m = (int) Math.floor((within - d) * 60.0);

            views.setTextViewText(R.id.widget_asc_glyph, SIGN_GLYPHS[idx]);
            views.setTextViewText(R.id.widget_asc_detail, SIGN_ABBR[idx]);
            views.setTextViewText(R.id.widget_asc_deg, String.format(Locale.US, "%d°%02d′", d, m));
        } else {
            views.setTextViewText(R.id.widget_asc_glyph, p.getString(WidgetStore.KEY_ASC_GLYPH, "ASC"));
            views.setTextViewText(R.id.widget_asc_detail, p.getString(WidgetStore.KEY_ASC_SIGN, "—"));
            views.setTextViewText(R.id.widget_asc_deg, p.getString(WidgetStore.KEY_ASC_DEG, ""));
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
