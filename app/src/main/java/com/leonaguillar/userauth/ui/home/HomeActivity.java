package com.leonaguillar.userauth.ui.home;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.ui.common.WindowInsetsHelper;

// Tela exibida depois do cadastro ou do login
public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        WindowInsetsHelper.applyTo(findViewById(R.id.main));

    }

}
