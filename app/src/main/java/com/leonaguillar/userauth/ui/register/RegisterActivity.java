package com.leonaguillar.userauth.ui.register;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.lifecycle.ViewModelProvider;

import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.databinding.ActivityRegisterBinding;
import com.leonaguillar.userauth.ui.common.AuthActivity;
import com.leonaguillar.userauth.ui.common.UserViewModelFactory;
import com.leonaguillar.userauth.ui.common.WindowInsetsHelper;

public class RegisterActivity extends AuthActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        ActivityRegisterBinding binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.applyTo(binding.getRoot());

        RegisterViewModel viewModel = new ViewModelProvider(this,
                new UserViewModelFactory(UserRepository.getInstance(this))).get(RegisterViewModel.class);

        observeError(binding.inputCpf, binding.editCpf,
                viewModel.getCpfError(), () -> viewModel.setCpfError(null));
        observeError(binding.inputEmail, binding.editEmail,
                viewModel.getEmailError(), () -> viewModel.setEmailError(null));
        observeError(binding.inputPassword, binding.editPassword,
                viewModel.getPasswordError(), () -> viewModel.setPasswordError(null));
        observe(viewModel, binding.buttonRegister,
                binding.inputCpf, binding.inputEmail, binding.inputPassword);

        binding.buttonRegister.setOnClickListener(view -> viewModel.register(
                String.valueOf(binding.editCpf.getText()),
                String.valueOf(binding.editEmail.getText()),
                String.valueOf(binding.editPassword.getText())));

    }

    // TODO: salvar um email e uma senha padrão
}
