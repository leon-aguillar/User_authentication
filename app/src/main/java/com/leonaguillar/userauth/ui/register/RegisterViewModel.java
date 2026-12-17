package com.leonaguillar.userauth.ui.register;

import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.data.repository.RegisterResult;
import com.leonaguillar.userauth.data.repository.RepositoryCallback;
import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.ui.common.AuthViewModel;
import com.leonaguillar.userauth.validation.CpfValidator;
import com.leonaguillar.userauth.validation.EmailValidator;
import com.leonaguillar.userauth.validation.PasswordValidator;

public class RegisterViewModel extends AuthViewModel {

    private final UserRepository userRepository;

    public RegisterViewModel(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void register(String cpf, String typedEmail, String password) {

        String email = typedEmail.trim();

        if (!CpfValidator.isValid(cpf)
                || !EmailValidator.isValid(email)
                || !PasswordValidator.isValid(password)) {
            finishWithError(R.string.register_invalid_data);
            return;
        }

        startLoading();

        userRepository.register(cpf, email, password, new RepositoryCallback<RegisterResult>() {
            @Override
            public void onSuccess(RegisterResult result) {
                showResult(result);
            }

            @Override
            public void onError(Exception exception) {
                finishWithUnexpectedError(exception);
            }
        });

    }

    private void showResult(RegisterResult result) {
        switch (result) {
            case SUCCESS:
                finishWithSuccess(R.string.register_success);
                break;
            case EMAIL_ALREADY_USED:
                finishWithError(R.string.register_email_already_used);
                break;
            case CPF_ALREADY_USED:
                finishWithError(R.string.register_cpf_already_used);
                break;
        }
    }

}
