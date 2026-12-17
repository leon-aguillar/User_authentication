package com.userauth.app.ui.common;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.userauth.app.data.repository.UserRepository;
import com.userauth.app.ui.home.HomeViewModel;
import com.userauth.app.ui.login.LoginViewModel;
import com.userauth.app.ui.register.RegisterViewModel;

// Cria os ViewModels que precisam do repositório
public class UserViewModelFactory implements ViewModelProvider.Factory {

    private final UserRepository userRepository;

    public UserViewModelFactory(UserRepository userRepository) {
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
        if (modelClass == HomeViewModel.class) {
            return modelClass.cast(new HomeViewModel(userRepository));
        }

        throw new IllegalArgumentException("ViewModel desconhecido: " + modelClass.getName());
    }

}
