package com.leonaguillar.userauth.data.settings;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

// Guarda a escolha de tema. Antes da primeira escolha, vale o tema do celular.
public class ThemePreferences {

    private static final String FILE_NAME = "settings";
    private static final String KEY_NIGHT_MODE = "night_mode";

    private final SharedPreferences preferences;

    public ThemePreferences(Context context) {
        preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    public void applySavedTheme() {
        AppCompatDelegate.setDefaultNightMode(preferences.getInt(
                KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
    }

    public void setDarkTheme(boolean darkTheme) {
        int nightMode = darkTheme
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO;

        preferences.edit().putInt(KEY_NIGHT_MODE, nightMode).apply();
        AppCompatDelegate.setDefaultNightMode(nightMode);
    }

}
