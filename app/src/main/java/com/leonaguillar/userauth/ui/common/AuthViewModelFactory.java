package com.leonaguillar.userauth.ui.common;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.ui.login.LoginViewModel;
import com.leonaguillar.userauth.ui.register.RegisterViewModel;

// Cria os ViewModels que precisam do repositório
public class AuthViewModelFactory implements ViewModelProvider.Factory {

    private final UserRepository userRepository;

    public AuthViewModelFactory(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {

        if (modelClass == LoginViewModel.class) {
            return modelClass.cast(new LoginViewModel(userRepository));
        }
        if (modelClass == RegisterViewModel.class) {
            return modelClass.cast(new RegisterViewModel(userRepository));
        }

        throw new IllegalArgumentException("ViewModel desconhecido: " + modelClass.getName());
    }

}
