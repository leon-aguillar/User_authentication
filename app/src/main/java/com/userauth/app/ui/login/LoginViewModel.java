package com.userauth.app.ui.login;

import com.userauth.app.R;
import com.userauth.app.data.local.User;
import com.userauth.app.data.repository.RepositoryCallback;
import com.userauth.app.data.repository.UserRepository;
import com.userauth.app.ui.common.AuthViewModel;

public class LoginViewModel extends AuthViewModel {

    private final UserRepository userRepository;

    public LoginViewModel(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void login(String typedEmail, String password) {

        String email = typedEmail.trim();

        // A regra de tamanho da senha vale só no cadastro
        Integer emailError = validateEmail(email);
        Integer passwordError = password.isEmpty() ? R.string.error_password_required : null;

        setEmailError(emailError);
        setPasswordError(passwordError);

        if (emailError != null || passwordError != null) {
            finishWithFieldError();
            return;
        }

        startLoading();

        userRepository.login(email, password, new RepositoryCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (user == null) {
                    // Não diz qual dos dois está errado para não revelar os emails cadastrados
                    setPasswordError(R.string.login_wrong_credentials);
                    finishWithFieldError();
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
