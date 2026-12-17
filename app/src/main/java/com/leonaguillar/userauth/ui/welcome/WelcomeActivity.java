package com.leonaguillar.userauth.ui.welcome;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.databinding.ActivityWelcomeBinding;
import com.leonaguillar.userauth.ui.common.WindowInsetsHelper;
import com.leonaguillar.userauth.ui.home.HomeActivity;
import com.leonaguillar.userauth.ui.login.LoginActivity;
import com.leonaguillar.userauth.ui.register.RegisterActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // Quem já entrou vai direto para a tela principal
        if (UserRepository.getInstance(this).isLoggedIn()) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        ActivityWelcomeBinding binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.applyTo(binding.getRoot());

        binding.buttonRegister.setOnClickListener(view ->
                startActivity(new Intent(this, RegisterActivity.class)));

        binding.buttonLogin.setOnClickListener(view ->
                startActivity(new Intent(this, LoginActivity.class)));

    }

}
