package com.leonaguillar.userauth.data.session;

import android.content.Context;
import android.content.SharedPreferences;

// Guarda apenas o identificador do usuário. A senha nunca é salva aqui.
public class PreferencesSessionStorage implements SessionStorage {

    private static final String FILE_NAME = "session";
    private static final String KEY_USER_ID = "user_id";

    private final SharedPreferences preferences;

    public PreferencesSessionStorage(Context context) {
        preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    @Override
    public int getUserId() {
        return preferences.getInt(KEY_USER_ID, NO_USER);
    }

    @Override
    public void saveUserId(int userId) {
        preferences.edit().putInt(KEY_USER_ID, userId).apply();
    }

    @Override
    public void clear() {
        preferences.edit().clear().apply();
    }

}
