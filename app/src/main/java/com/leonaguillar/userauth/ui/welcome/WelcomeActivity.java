package com.leonaguillar.userauth.ui.welcome;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.ui.login.LoginActivity;
import com.leonaguillar.userauth.ui.register.RegisterActivity;

public class WelcomeActivity extends AppCompatActivity {
    private Button buttonRegister;
    private Button buttonLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_welcome);

        // Evita que o conteúdo fique atrás das barras do sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        buttonRegister = findViewById(R.id.button_register);
        buttonRegister.setOnClickListener(view -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });

        buttonLogin = findViewById(R.id.button_login);
        buttonLogin.setOnClickListener(view -> {
            startActivity(new Intent(this, LoginActivity.class));
        });

    }

}
