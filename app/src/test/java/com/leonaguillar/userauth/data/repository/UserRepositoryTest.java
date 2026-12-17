package com.leonaguillar.userauth.data.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.leonaguillar.userauth.data.local.FakeUserDao;
import com.leonaguillar.userauth.data.local.User;
import com.leonaguillar.userauth.data.session.FakeSessionStorage;
import com.leonaguillar.userauth.security.PasswordHasher;

import org.junit.Before;
import org.junit.Test;

public class UserRepositoryTest {

    private static final String EMAIL = "leon@gmail.com";
    private static final String PASSWORD = "abcd1234";
    private static final String CPF = "52998224725";
    private static final String OTHER_CPF = "11144477735";

    private FakeUserDao userDao;
    private UserRepository repository;

    @Before
    public void setUp() {
        userDao = new FakeUserDao();
        // Executa tudo na mesma thread para o teste não precisar esperar
        repository = new UserRepository(userDao, new PasswordHasher(4),
                new FakeSessionStorage(), Runnable::run, Runnable::run);
    }

    @Test
    public void registerSavesUserWithHashedPassword() {
        assertEquals(RegisterResult.SUCCESS, register(CPF, EMAIL).result);

        assertEquals(1, userDao.users.size());
        assertNotEquals(PASSWORD, userDao.users.get(0).passwordHash);
    }

    @Test
    public void registerRejectsRepeatedEmailIgnoringCase() {
        register(CPF, EMAIL);

        assertEquals(RegisterResult.EMAIL_ALREADY_USED, register(OTHER_CPF, "Leon@Gmail.com").result);
        assertEquals(1, userDao.users.size());
    }

    @Test
    public void registerRejectsRepeatedCpf() {
        register(CPF, EMAIL);

        assertEquals(RegisterResult.CPF_ALREADY_USED, register(CPF, "outro@gmail.com").result);
        assertEquals(1, userDao.users.size());
    }

    @Test
    public void loginReturnsUserWhenCredentialsMatch() {
        register(CPF, EMAIL);

        assertNotNull(login(EMAIL, PASSWORD).result);
        assertNotNull(login("LEON@gmail.com", PASSWORD).result);
    }

    @Test
    public void loginReturnsNullWhenCredentialsAreWrong() {
        register(CPF, EMAIL);

        assertNull(login(EMAIL, "errada123").result);
        assertNull(login("outro@gmail.com", PASSWORD).result);
    }

    @Test
    public void registerStartsSession() {
        register(CPF, EMAIL);

        assertTrue(repository.isLoggedIn());
        assertEquals(EMAIL, getLoggedInUser().email);
    }

    @Test
    public void loginStartsSessionOnlyWhenCredentialsMatch() {
        register(CPF, EMAIL);
        register(OTHER_CPF, "outro@gmail.com");
        repository.logout();

        login(EMAIL, "errada123");
        assertFalse(repository.isLoggedIn());

        login(EMAIL, PASSWORD);
        assertEquals(EMAIL, getLoggedInUser().email);
    }

    @Test
    public void logoutEndsSession() {
        register(CPF, EMAIL);

        repository.logout();

        assertFalse(repository.isLoggedIn());
        assertNull(getLoggedInUser());
    }

    @Test
    public void reportsErrorWhenDatabaseFails() {
        userDao.failure = new IllegalStateException("Banco indisponível");

        FakeCallback<RegisterResult> callback = register(CPF, EMAIL);

        assertNull(callback.result);
        assertEquals(userDao.failure, callback.error);
    }

    private FakeCallback<RegisterResult> register(String cpf, String email) {
        FakeCallback<RegisterResult> callback = new FakeCallback<>();
        repository.register(cpf, email, PASSWORD, callback);
        return callback;
    }

    private User getLoggedInUser() {
        FakeCallback<User> callback = new FakeCallback<>();
        repository.getLoggedInUser(callback);
        assertTrue(callback.succeeded);
        return callback.result;
    }

    private FakeCallback<User> login(String email, String password) {
        FakeCallback<User> callback = new FakeCallback<>();
        repository.login(email, password, callback);
        assertTrue(callback.succeeded);
        return callback;
    }

    private static class FakeCallback<T> implements RepositoryCallback<T> {

        boolean succeeded;
        T result;
        Exception error;

        @Override
        public void onSuccess(T result) {
            this.succeeded = true;
            this.result = result;
        }

        @Override
        public void onError(Exception exception) {
            this.error = exception;
        }
    }

}
