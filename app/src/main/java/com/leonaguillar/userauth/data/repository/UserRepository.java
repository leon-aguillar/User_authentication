package com.leonaguillar.userauth.data.repository;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.leonaguillar.userauth.data.local.AppDatabase;
import com.leonaguillar.userauth.data.local.User;
import com.leonaguillar.userauth.data.local.UserDao;
import com.leonaguillar.userauth.data.session.PreferencesSessionStorage;
import com.leonaguillar.userauth.data.session.SessionStorage;
import com.leonaguillar.userauth.security.PasswordHasher;

import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

// As telas usam esta classe e não acessam o banco diretamente
public class UserRepository {

    private static volatile UserRepository instance;

    private final UserDao userDao;
    private final PasswordHasher passwordHasher;
    private final SessionStorage sessionStorage;
    private final Executor databaseExecutor;
    private final Executor mainExecutor;

    public UserRepository(UserDao userDao, PasswordHasher passwordHasher,
                          SessionStorage sessionStorage,
                          Executor databaseExecutor, Executor mainExecutor) {
        this.userDao = userDao;
        this.passwordHasher = passwordHasher;
        this.sessionStorage = sessionStorage;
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
                            new PasswordHasher(),
                            new PreferencesSessionStorage(appContext),
                            Executors.newSingleThreadExecutor(),
                            ContextCompat.getMainExecutor(appContext));
                }
            }
        }

        return instance;
    }

    public void register(String cpf, String email, String password,
                         RepositoryCallback<RegisterResult> callback) {
        execute(() -> {
            String normalizedEmail = normalizeEmail(email);

            if (userDao.existsByEmail(normalizedEmail)) {
                return RegisterResult.EMAIL_ALREADY_USED;
            }
            if (userDao.existsByCpf(cpf)) {
                return RegisterResult.CPF_ALREADY_USED;
            }

            long userId = userDao.insert(new User(normalizedEmail, cpf, passwordHasher.hash(password)));
            sessionStorage.saveUserId((int) userId);
            return RegisterResult.SUCCESS;
        }, callback);
    }

    // O resultado é null quando o email ou a senha não conferem
    public void login(String email, String password, RepositoryCallback<User> callback) {
        execute(() -> {
            User user = userDao.findByEmail(normalizeEmail(email));

            if (user == null || !passwordHasher.verify(password, user.passwordHash)) {
                return null;
            }

            sessionStorage.saveUserId(user.id);
            return user;
        }, callback);
    }

    public boolean isLoggedIn() {
        return sessionStorage.getUserId() != SessionStorage.NO_USER;
    }

    // O resultado é null quando ninguém está conectado
    public void getLoggedInUser(RepositoryCallback<User> callback) {
        execute(() -> userDao.findById(sessionStorage.getUserId()), callback);
    }

    public void logout() {
        sessionStorage.clear();
    }

    // Leon@gmail.com e leon@gmail.com são a mesma conta
    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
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
