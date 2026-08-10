package com.example.vocabdaily;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.RemoteViews;
import java.time.LocalDate;

public class VocabWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_NEXT = "com.example.vocabdaily.ACTION_NEXT";
    public static final String ACTION_TOGGLE = "com.example.vocabdaily.ACTION_TOGGLE";
    public static final String ACTION_REFRESH = "com.example.vocabdaily.ACTION_REFRESH";
    private static final String PREFS = "vocab_widget_prefs";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) refreshAsync(context, manager, id, false);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (action == null) return;
        int widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        AppWidgetManager manager = AppWidgetManager.getInstance(context);

        if (ACTION_NEXT.equals(action) && widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            long today = LocalDate.now().toEpochDay();
            long storedDay = prefs.getLong("day_" + widgetId, Long.MIN_VALUE);
            int skip = storedDay == today ? prefs.getInt("skip_" + widgetId, 0) + 1 : 1;
            prefs.edit().putLong("day_" + widgetId, today).putInt("skip_" + widgetId, skip).apply();
            refreshAsync(context, manager, widgetId, true);
        } else if (ACTION_TOGGLE.equals(action) && widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            boolean expanded = !prefs.getBoolean("expanded_" + widgetId, false);
            prefs.edit().putBoolean("expanded_" + widgetId, expanded).apply();
            refreshAsync(context, manager, widgetId, false);
        } else if (ACTION_REFRESH.equals(action)) {
            ComponentName component = new ComponentName(context, VocabWidgetProvider.class);
            int[] ids = manager.getAppWidgetIds(component);
            for (int id : ids) refreshAsync(context, manager, id, false);
        }
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        SharedPreferences.Editor e = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
        for (int id : appWidgetIds) {
            e.remove("day_" + id);
            e.remove("skip_" + id);
            e.remove("expanded_" + id);
        }
        e.apply();
    }

    public static void refreshAsync(Context context, AppWidgetManager manager, int widgetId, boolean collapseExample) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long today = LocalDate.now().toEpochDay();
        long storedDay = prefs.getLong("day_" + widgetId, Long.MIN_VALUE);
        int skip = storedDay == today ? prefs.getInt("skip_" + widgetId, 0) : 0;
        if (storedDay != today) {
            prefs.edit().putLong("day_" + widgetId, today).putInt("skip_" + widgetId, 0).apply();
        }
        if (collapseExample) prefs.edit().putBoolean("expanded_" + widgetId, false).apply();

        int index = Math.floorMod((int)(today + skip), WordBank.WORDS.length);
        String word = WordBank.WORDS[index];

        RemoteViews loading = baseViews(context, widgetId);
        loading.setTextViewText(R.id.word, capitalize(word));
        loading.setTextViewText(R.id.part_of_speech, "loading…");
        loading.setTextViewText(R.id.meaning, "Fetching today’s definition…");
        loading.setViewVisibility(R.id.example, View.GONE);
        manager.updateAppWidget(widgetId, loading);

        Context appContext = context.getApplicationContext();
        new Thread(() -> {
            DictionaryEntry entry = DictionaryClient.fetch(word);
            RemoteViews views = baseViews(appContext, widgetId);
            views.setTextViewText(R.id.word, capitalize(entry.word));
            views.setTextViewText(R.id.part_of_speech, entry.partOfSpeech);
            views.setTextViewText(R.id.meaning, entry.definition);
            views.setTextViewText(R.id.example, "“" + entry.example + "”");
            boolean expanded = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getBoolean("expanded_" + widgetId, false);
            views.setViewVisibility(R.id.example, expanded ? View.VISIBLE : View.GONE);
            manager.updateAppWidget(widgetId, views);
        }).start();
    }

    private static RemoteViews baseViews(Context context, int widgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_vocab);
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int opacity = prefs.getInt("opacity", 90);
        views.setInt(R.id.widget_root, "setBackgroundResource", backgroundFor(opacity));
        views.setTextViewText(R.id.source, "dictionaryapi.dev • tap card for example");

        Intent next = new Intent(context, VocabWidgetProvider.class).setAction(ACTION_NEXT);
        next.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        PendingIntent nextPi = PendingIntent.getBroadcast(context, widgetId * 10 + 1, next,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.next_button, nextPi);

        Intent toggle = new Intent(context, VocabWidgetProvider.class).setAction(ACTION_TOGGLE);
        toggle.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        PendingIntent togglePi = PendingIntent.getBroadcast(context, widgetId * 10 + 2, toggle,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, togglePi);
        return views;
    }

    private static int backgroundFor(int opacity) {
        switch (opacity) {
            case 100: return R.drawable.widget_bg_100;
            case 80: return R.drawable.widget_bg_80;
            case 70: return R.drawable.widget_bg_70;
            case 60: return R.drawable.widget_bg_60;
            case 50: return R.drawable.widget_bg_50;
            default: return R.drawable.widget_bg_90;
        }
    }

    private static String capitalize(String word) {
        if (word == null || word.isEmpty()) return word;
        return Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }
}
