package com.leonaguillar.userauth.ui.common;

import android.util.Log;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.validation.EmailValidator;

// Estado compartilhado pelas telas de login e cadastro
public abstract class AuthViewModel extends ViewModel {

    private static final String TAG = "AuthViewModel";

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> openHome = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> focusError = new MutableLiveData<>();

    // Texto do erro de cada campo, ou null quando não há erro
    private final MutableLiveData<Integer> emailError = new MutableLiveData<>();
    private final MutableLiveData<Integer> passwordError = new MutableLiveData<>();

    public LiveData<Boolean> isLoading() {
        return loading;
    }

    public LiveData<Event<Integer>> getMessage() {
        return message;
    }

    public LiveData<Event<Boolean>> getOpenHome() {
        return openHome;
    }

    public LiveData<Event<Boolean>> getFocusError() {
        return focusError;
    }

    public LiveData<Integer> getEmailError() {
        return emailError;
    }

    public LiveData<Integer> getPasswordError() {
        return passwordError;
    }

    public void setEmailError(@Nullable @StringRes Integer error) {
        emailError.setValue(error);
    }

    public void setPasswordError(@Nullable @StringRes Integer error) {
        passwordError.setValue(error);
    }

    @Nullable
    protected Integer validateEmail(String email) {
        if (email.isEmpty()) {
            return R.string.error_email_required;
        }
        return EmailValidator.isValid(email) ? null : R.string.error_email_invalid;
    }

    protected void startLoading() {
        loading.setValue(true);
    }

    // O botão continua desativado porque a tela vai fechar
    protected void finishWithSuccess(@StringRes int text) {
        message.setValue(new Event<>(text));
        openHome.setValue(new Event<>(true));
    }

    // Libera o botão e leva o cursor para o primeiro campo com erro
    protected void finishWithFieldError() {
        loading.setValue(false);
        focusError.setValue(new Event<>(true));
    }

    protected void finishWithUnexpectedError(Exception exception) {
        Log.e(TAG, "Erro ao acessar os dados do usuário", exception);
        loading.setValue(false);
        message.setValue(new Event<>(R.string.error_unexpected));
    }

}
