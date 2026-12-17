package com.userauth.app.ui.welcome;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.userauth.app.data.repository.UserRepository;
import com.userauth.app.databinding.ActivityWelcomeBinding;
import com.userauth.app.ui.common.WindowInsetsHelper;
import com.userauth.app.ui.home.HomeActivity;
import com.userauth.app.ui.login.LoginActivity;
import com.userauth.app.ui.register.RegisterActivity;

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
