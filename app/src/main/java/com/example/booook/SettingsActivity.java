package com.example.booook;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.google.android.material.materialswitch.MaterialSwitch;

// Настройки: переключатель напоминаний и показ уведомления в строке состояния.

public class SettingsActivity extends BaseActivity {

    private static final int REQUEST_NOTIFICATIONS = 100;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        setupBottomNav(R.id.nav_settings);
        NotificationHelper.createChannel(this);

        // Положение переключателя сохраняем в SharedPreferences
        prefs = getSharedPreferences("settings", Context.MODE_PRIVATE);
        MaterialSwitch reminders = findViewById(R.id.switch_reminders);
        reminders.setChecked(prefs.getBoolean("reminders", false));
        reminders.setOnCheckedChangeListener((button, isChecked) -> {
            prefs.edit().putBoolean("reminders", isChecked).apply();
            // Включили напоминания, а разрешения нет: просим (Android 13+)
            if (isChecked && !NotificationHelper.hasPermission(this)) {
                requestNotificationPermission();
            }
        });

        findViewById(R.id.show_notification_button).setOnClickListener(v -> {
            if (NotificationHelper.hasPermission(this)) {
                NotificationHelper.show(this);
            } else {
                requestNotificationPermission();
            }
        });
    }

    private void requestNotificationPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                REQUEST_NOTIFICATIONS);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                NotificationHelper.show(this);
            } else {
                Toast.makeText(this, R.string.toast_permission_denied, Toast.LENGTH_SHORT).show();
            }
        }
    }
}