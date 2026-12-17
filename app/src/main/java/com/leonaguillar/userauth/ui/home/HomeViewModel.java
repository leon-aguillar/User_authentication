package com.leonaguillar.userauth.ui.home;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.data.local.User;
import com.leonaguillar.userauth.data.repository.RepositoryCallback;
import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.ui.common.Event;

public class HomeViewModel extends ViewModel {

    private static final String TAG = "HomeViewModel";

    private final UserRepository userRepository;
    private final MutableLiveData<String> email = new MutableLiveData<>();
    private final MutableLiveData<String> maskedCpf = new MutableLiveData<>();
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> openWelcome = new MutableLiveData<>();

    public HomeViewModel(UserRepository userRepository) {
        this.userRepository = userRepository;
        loadUser();
    }

    public LiveData<String> getEmail() {
        return email;
    }

    public LiveData<String> getMaskedCpf() {
        return maskedCpf;
    }

    public LiveData<Event<Integer>> getMessage() {
        return message;
    }

    public LiveData<Event<Boolean>> getOpenWelcome() {
        return openWelcome;
    }

    public void logout() {
        userRepository.logout();
        openWelcome.setValue(new Event<>(true));
    }

    private void loadUser() {

        userRepository.getLoggedInUser(new RepositoryCallback<User>() {
            @Override
            public void onSuccess(User user) {

                // A conta da sessão não existe mais no banco
                if (user == null) {
                    logout();
                    return;
                }

                email.setValue(user.email);
                maskedCpf.setValue(CpfMask.apply(user.cpf));
            }

            @Override
            public void onError(Exception exception) {
                Log.e(TAG, "Erro ao carregar o usuário", exception);
                message.setValue(new Event<>(R.string.error_unexpected));
            }
        });

    }

}
