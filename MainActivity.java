package com.example.vocabdaily;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int[] VALUES = {100, 90, 80, 70, 60, 50};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        setup(false, AppWidgetManager.INVALID_APPWIDGET_ID);
    }

    protected void setup(boolean configuring, int widgetId) {
        Spinner spinner = findViewById(R.id.opacity_spinner);
        String[] labels = {"100% — solid", "90% — subtle", "80% — airy", "70% — translucent", "60% — glassy", "50% — lightest"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels);
        spinner.setAdapter(adapter);

        SharedPreferences prefs = getSharedPreferences("vocab_widget_prefs", MODE_PRIVATE);
        int current = prefs.getInt("opacity", 90);
        int selected = 1;
        for (int i = 0; i < VALUES.length; i++) if (VALUES[i] == current) selected = i;
        spinner.setSelection(selected);

        Button apply = findViewById(R.id.apply_button);
        apply.setText(configuring ? "Add widget" : "Apply to widgets");
        apply.setOnClickListener(v -> {
            int opacity = VALUES[spinner.getSelectedItemPosition()];
            prefs.edit().putInt("opacity", opacity).apply();
            AppWidgetManager manager = AppWidgetManager.getInstance(this);
            ComponentName component = new ComponentName(this, VocabWidgetProvider.class);
            int[] ids = manager.getAppWidgetIds(component);
            for (int id : ids) VocabWidgetProvider.refreshAsync(this, manager, id, false);

            if (configuring && widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                VocabWidgetProvider.refreshAsync(this, manager, widgetId, false);
                Intent result = new Intent();
                result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
                setResult(RESULT_OK, result);
                finish();
            } else {
                Toast.makeText(this, "Widget appearance updated", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
