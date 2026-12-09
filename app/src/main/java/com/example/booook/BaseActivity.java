package com.example.booook;

import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

// Общий родитель экранов с нижним меню: по нажатию на пункт
// запускается нужное активити через явное намерение

public abstract class BaseActivity extends AppCompatActivity {


    protected void setupBottomNav(int selectedItemId) {
        BottomNavigationView nav = findViewById(R.id.bottom_nav);
        nav.setSelectedItemId(selectedItemId);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedItemId) {

                if (this instanceof BookActivity) {
                    finish();
                }
                return true;
            }
            Class<?> target;
            if (id == R.id.nav_home) {
                target = MainActivity.class;
            } else if (id == R.id.nav_shelf) {
                target = ShelfActivity.class;
            } else if (id == R.id.nav_add) {
                target = EditBookActivity.class;
            } else if (id == R.id.nav_settings) {
                target = SettingsActivity.class;
            } else {
                target = AboutActivity.class;
            }
            Intent intent = new Intent(this, target);
            startActivity(intent);
            if (!(this instanceof MainActivity)) {
                finish(); // главный экран остаётся внизу стека
            }
            return false;
        });
    }
}