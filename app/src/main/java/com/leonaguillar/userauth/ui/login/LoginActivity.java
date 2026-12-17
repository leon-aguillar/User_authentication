package com.leonaguillar.userauth.ui.login;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.lifecycle.ViewModelProvider;

import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.databinding.ActivityLoginBinding;
import com.leonaguillar.userauth.ui.common.AuthActivity;
import com.leonaguillar.userauth.ui.common.UserViewModelFactory;
import com.leonaguillar.userauth.ui.common.WindowInsetsHelper;

public class LoginActivity extends AuthActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        ActivityLoginBinding binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.applyTo(binding.getRoot());

        LoginViewModel viewModel = new ViewModelProvider(this,
                new UserViewModelFactory(UserRepository.getInstance(this))).get(LoginViewModel.class);

        observeError(binding.inputEmail, binding.editEmail,
                viewModel.getEmailError(), () -> viewModel.setEmailError(null));
        observeError(binding.inputPassword, binding.editPassword,
                viewModel.getPasswordError(), () -> viewModel.setPasswordError(null));
        observe(viewModel, binding.buttonLogin, binding.inputEmail, binding.inputPassword);

        binding.buttonLogin.setOnClickListener(view -> viewModel.login(
                String.valueOf(binding.editEmail.getText()),
                String.valueOf(binding.editPassword.getText())));

    }

}
