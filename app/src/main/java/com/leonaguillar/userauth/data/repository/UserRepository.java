package com.leonaguillar.userauth.data.repository;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.leonaguillar.userauth.data.local.AppDatabase;
import com.leonaguillar.userauth.data.local.User;
import com.leonaguillar.userauth.data.local.UserDao;

import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

// As telas usam esta classe e não acessam o banco diretamente
public class UserRepository {

    private static volatile UserRepository instance;

    private final UserDao userDao;
    private final Executor databaseExecutor;
    private final Executor mainExecutor;

    UserRepository(UserDao userDao, Executor databaseExecutor, Executor mainExecutor) {
        this.userDao = userDao;
        this.databaseExecutor = databaseExecutor;
        this.mainExecutor = mainExecutor;
    }

    public static UserRepository getInstance(Context context) {

        if (instance == null) {
            synchronized (UserRepository.class) {
                if (instance == null) {
                    Context appContext = context.getApplicationContext();
                    instance = new UserRepository(
                            AppDatabase.getInstance(appContext).userDao(),
                            Executors.newSingleThreadExecutor(),
                            ContextCompat.getMainExecutor(appContext));
                }
            }
        }

        return instance;
    }

    public void register(User user, RepositoryCallback<Void> callback) {
        execute(() -> {
            userDao.insert(user);
            return null;
        }, callback);
    }

    // O resultado é null quando o email ou a senha não conferem
    public void login(String email, String password, RepositoryCallback<User> callback) {
        execute(() -> userDao.findByEmailAndPassword(email, password), callback);
    }

    // Acessa o banco em segundo plano e devolve a resposta na thread da tela
    private <T> void execute(Callable<T> operation, RepositoryCallback<T> callback) {
        databaseExecutor.execute(() -> {
            try {
                T result = operation.call();
                mainExecutor.execute(() -> callback.onSuccess(result));
            } catch (Exception exception) {
                mainExecutor.execute(() -> callback.onError(exception));
            }
        });
    }

}
