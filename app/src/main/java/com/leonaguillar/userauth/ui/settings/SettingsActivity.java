package com.leonaguillar.userauth.ui.settings;

import android.content.res.Configuration;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.leonaguillar.userauth.data.settings.ThemePreferences;
import com.leonaguillar.userauth.databinding.ActivitySettingsBinding;
import com.leonaguillar.userauth.ui.common.WindowInsetsHelper;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        ActivitySettingsBinding binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.applyTo(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(view -> finish());

        ThemePreferences themePreferences = new ThemePreferences(this);

        binding.switchDarkTheme.setChecked(isDarkTheme());
        binding.switchDarkTheme.setOnCheckedChangeListener((button, checked) ->
                themePreferences.setDarkTheme(checked));

    }

    private boolean isDarkTheme() {
        int nightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return nightMode == Configuration.UI_MODE_NIGHT_YES;
    }

}
