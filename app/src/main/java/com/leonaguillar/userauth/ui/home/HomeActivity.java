package com.leonaguillar.userauth.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.databinding.ActivityHomeBinding;
import com.leonaguillar.userauth.ui.common.UserViewModelFactory;
import com.leonaguillar.userauth.ui.common.WindowInsetsHelper;
import com.leonaguillar.userauth.ui.welcome.WelcomeActivity;

// Tela exibida para quem está conectado
public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        ActivityHomeBinding binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.applyTo(binding.getRoot());

        HomeViewModel viewModel = new ViewModelProvider(this,
                new UserViewModelFactory(UserRepository.getInstance(this))).get(HomeViewModel.class);

        viewModel.getEmail().observe(this, binding.textEmail::setText);
        viewModel.getMaskedCpf().observe(this, binding.textCpf::setText);

        viewModel.getMessage().observe(this, event -> {
            Integer message = event.consume();
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getOpenWelcome().observe(this, event -> {
            if (event.consume() != null) {
                openWelcome();
            }
        });

        binding.buttonLogout.setOnClickListener(view -> viewModel.logout());

    }

    private void openWelcome() {

        // Limpa as telas anteriores para o botão voltar não reabrir a conta
        Intent intent = new Intent(this, WelcomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

    }

}
