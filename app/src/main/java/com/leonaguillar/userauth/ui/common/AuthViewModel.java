package com.leonaguillar.userauth.ui.common;

import android.util.Log;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.leonaguillar.userauth.R;

// Estado compartilhado pelas telas de login e cadastro
public abstract class AuthViewModel extends ViewModel {

    private static final String TAG = "AuthViewModel";

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> openHome = new MutableLiveData<>();

    public LiveData<Boolean> isLoading() {
        return loading;
    }

    public LiveData<Event<Integer>> getMessage() {
        return message;
    }

    public LiveData<Event<Boolean>> getOpenHome() {
        return openHome;
    }

    protected void startLoading() {
        loading.setValue(true);
    }

    // O botão continua desativado porque a tela vai fechar
    protected void finishWithSuccess(@StringRes int text) {
        message.setValue(new Event<>(text));
        openHome.setValue(new Event<>(true));
    }

    protected void finishWithError(@StringRes int text) {
        loading.setValue(false);
        message.setValue(new Event<>(text));
    }

    protected void finishWithUnexpectedError(Exception exception) {
        Log.e(TAG, "Erro ao acessar os dados do usuário", exception);
        finishWithError(R.string.error_unexpected);
    }

}
