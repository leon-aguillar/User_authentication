package com.leonaguillar.userauth.ui.register;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.data.repository.RegisterResult;
import com.leonaguillar.userauth.data.repository.RepositoryCallback;
import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.ui.common.AuthViewModel;
import com.leonaguillar.userauth.validation.CpfValidator;
import com.leonaguillar.userauth.validation.PasswordValidator;

public class RegisterViewModel extends AuthViewModel {

    private final UserRepository userRepository;
    private final MutableLiveData<Integer> cpfError = new MutableLiveData<>();

    public RegisterViewModel(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public LiveData<Integer> getCpfError() {
        return cpfError;
    }

    public void setCpfError(@Nullable @StringRes Integer error) {
        cpfError.setValue(error);
    }

    public void register(String cpf, String typedEmail, String password) {

        String email = typedEmail.trim();

        Integer cpfError = validateCpf(cpf);
        Integer emailError = validateEmail(email);
        Integer passwordError = validatePassword(password);

        setCpfError(cpfError);
        setEmailError(emailError);
        setPasswordError(passwordError);

        if (cpfError != null || emailError != null || passwordError != null) {
            finishWithFieldError();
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

    @Nullable
    private static Integer validateCpf(String cpf) {
        if (cpf.isEmpty()) {
            return R.string.error_cpf_required;
        }
        return CpfValidator.isValid(cpf) ? null : R.string.error_cpf_invalid;
    }

    @Nullable
    private static Integer validatePassword(String password) {
        if (password.isEmpty()) {
            return R.string.error_password_required;
        }
        return PasswordValidator.isValid(password) ? null : R.string.error_password_invalid;
    }

    private void showResult(RegisterResult result) {
        switch (result) {
            case SUCCESS:
                finishWithSuccess(R.string.register_success);
                break;
            case EMAIL_ALREADY_USED:
                setEmailError(R.string.register_email_already_used);
                finishWithFieldError();
                break;
            case CPF_ALREADY_USED:
                setCpfError(R.string.register_cpf_already_used);
                finishWithFieldError();
                break;
        }
    }

}
