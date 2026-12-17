package com.leonaguillar.userauth.ui.login;

import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.data.local.User;
import com.leonaguillar.userauth.data.repository.RepositoryCallback;
import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.ui.common.AuthViewModel;
import com.leonaguillar.userauth.validation.EmailValidator;

public class LoginViewModel extends AuthViewModel {

    private final UserRepository userRepository;

    public LoginViewModel(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void login(String typedEmail, String password) {

        String email = typedEmail.trim();

        // A regra de tamanho da senha vale só no cadastro
        if (!EmailValidator.isValid(email) || password.isEmpty()) {
            finishWithError(R.string.login_invalid_data);
            return;
        }

        startLoading();

        userRepository.login(email, password, new RepositoryCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (user == null) {
                    finishWithError(R.string.login_wrong_credentials);
                } else {
                    finishWithSuccess(R.string.login_success);
                }
            }

            @Override
            public void onError(Exception exception) {
                finishWithUnexpectedError(exception);
            }
        });

    }

}
