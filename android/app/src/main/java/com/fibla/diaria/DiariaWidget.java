package com.fibla.diaria;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.view.View;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Home-screen widget. The web app writes a small JSON summary to the
 * "CapacitorStorage" SharedPreferences (key "widget") through @capacitor/preferences.
 * If the diary is PIN-locked, the app sends no task titles, only counts.
 */
public class DiariaWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        updateAll(ctx, mgr, ids);
    }

    public static void refreshAll(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, DiariaWidget.class));
        if (ids != null && ids.length > 0) updateAll(ctx, mgr, ids);
    }

    private static PendingIntent link(Context ctx, String url, int req) {
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        i.setClass(ctx, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(ctx, req, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static int color(JSONObject o, String key, String def) {
        try {
            return Color.parseColor(o.optString(key, def));
        } catch (Exception e) {
            return Color.parseColor(def);
        }
    }

    static void updateAll(Context ctx, AppWidgetManager mgr, int[] ids) {
        SharedPreferences sp = ctx.getSharedPreferences("CapacitorStorage", Context.MODE_PRIVATE);
        JSONObject d;
        try {
            String raw = sp.getString("widget", null);
            d = raw != null ? new JSONObject(raw) : new JSONObject();
        } catch (Exception e) {
            d = new JSONObject();
        }
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        boolean fresh = today.equals(d.optString("day", ""));

        int ink = color(d, "ink", "#2B2620");
        int muted = color(d, "muted", "#8A8073");
        int accent = color(d, "accent", "#C0703B");
        double lum = (0.299 * Color.red(ink) + 0.587 * Color.green(ink) + 0.114 * Color.blue(ink)) / 255.0;
        boolean dark = lum > 0.5;

        for (int id : ids) {
            RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_diaria);
            v.setInt(R.id.w_root, "setBackgroundResource", dark ? R.drawable.widget_bg_dark : R.drawable.widget_bg);

            v.setTextViewText(R.id.w_date, fresh ? d.optString("date", "Diaria") : "Diaria");
            v.setTextColor(R.id.w_date, muted);
            int streak = d.optInt("streak", 0);
            v.setTextViewText(R.id.w_streak, streak > 0 ? "🔥 " + streak : "");
            v.setTextColor(R.id.w_streak, accent);

            String mood = fresh ? d.optString("mood", "") : "";
            v.setTextViewText(R.id.w_mood, mood.isEmpty() ? "☀️" : mood);
            v.setTextViewText(R.id.w_moodtxt, fresh ? d.optString("moodTxt", "") : d.optString("newDay", "¡Nuevo día! Toca para empezar"));
            v.setTextColor(R.id.w_moodtxt, ink);
            v.setTextViewText(R.id.w_habits, fresh ? d.optString("habits", "") : "");
            v.setTextColor(R.id.w_habits, muted);

            int[] rows = {R.id.w_t1, R.id.w_t2, R.id.w_t3};
            JSONArray tasks = fresh ? d.optJSONArray("tasks") : null;
            for (int i = 0; i < rows.length; i++) {
                if (tasks != null && i < tasks.length()) {
                    v.setViewVisibility(rows[i], View.VISIBLE);
                    v.setTextViewText(rows[i], "○  " + tasks.optString(i));
                    v.setTextColor(rows[i], ink);
                } else {
                    v.setViewVisibility(rows[i], View.GONE);
                }
            }
            String info = fresh ? d.optString("more", "") : "";
            if (info.isEmpty() && fresh) info = d.optString("taskTxt", "");
            if (info.isEmpty()) {
                v.setViewVisibility(R.id.w_info, View.GONE);
            } else {
                v.setViewVisibility(R.id.w_info, View.VISIBLE);
                v.setTextViewText(R.id.w_info, info);
                v.setTextColor(R.id.w_info, muted);
            }

            v.setTextViewText(R.id.w_write, "✍  " + d.optString("write", "Escribir"));
            v.setTextViewText(R.id.w_task, "+  " + d.optString("task", "Tarea"));
            v.setTextColor(R.id.w_task, accent);

            v.setOnClickPendingIntent(R.id.w_root, link(ctx, "com.fibla.diaria://open", 1));
            v.setOnClickPendingIntent(R.id.w_tasks, link(ctx, "com.fibla.diaria://plan", 4));
            v.setOnClickPendingIntent(R.id.w_write, link(ctx, "com.fibla.diaria://new", 2));
            v.setOnClickPendingIntent(R.id.w_task, link(ctx, "com.fibla.diaria://task", 3));
            mgr.updateAppWidget(id, v);
        }
    }
}
