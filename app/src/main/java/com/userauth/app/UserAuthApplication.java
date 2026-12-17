package com.userauth.app;

import android.app.Application;

import com.userauth.app.data.settings.ThemePreferences;

public class UserAuthApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Precisa acontecer antes de abrir a primeira tela
        new ThemePreferences(this).applySavedTheme();
    }

}
