package com.leonaguillar.userauth.data.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.leonaguillar.userauth.data.local.User;
import com.leonaguillar.userauth.data.local.UserDao;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class UserRepositoryTest {

    private FakeUserDao userDao;
    private UserRepository repository;

    @Before
    public void setUp() {
        userDao = new FakeUserDao();
        // Executa tudo na mesma thread para o teste não precisar esperar
        repository = new UserRepository(userDao, Runnable::run, Runnable::run);
    }

    @Test
    public void registerSavesUser() {
        FakeCallback<Void> callback = new FakeCallback<>();

        repository.register(createUser(), callback);

        assertTrue(callback.succeeded);
        assertEquals(1, userDao.users.size());
    }

    @Test
    public void loginReturnsUserWhenCredentialsMatch() {
        userDao.users.add(createUser());
        FakeCallback<User> callback = new FakeCallback<>();

        repository.login("leon@gmail.com", "abcd1234", callback);

        assertNotNull(callback.result);
        assertEquals("leon@gmail.com", callback.result.email);
    }

    @Test
    public void loginReturnsNullWhenPasswordIsWrong() {
        userDao.users.add(createUser());
        FakeCallback<User> callback = new FakeCallback<>();

        repository.login("leon@gmail.com", "errada123", callback);

        assertTrue(callback.succeeded);
        assertNull(callback.result);
    }

    @Test
    public void reportsErrorWhenDatabaseFails() {
        userDao.failure = new IllegalStateException("Banco indisponível");
        FakeCallback<Void> callback = new FakeCallback<>();

        repository.register(createUser(), callback);

        assertEquals(userDao.failure, callback.error);
    }

    private static User createUser() {
        User user = new User();
        user.email = "leon@gmail.com";
        user.password = "abcd1234";
        user.cpf = "52998224725";
        return user;
    }

    private static class FakeUserDao implements UserDao {

        final List<User> users = new ArrayList<>();
        RuntimeException failure;

        @Override
        public User findByEmailAndPassword(String email, String password) {
            for (User user : users) {
                if (user.email.equals(email) && user.password.equals(password)) {
                    return user;
                }
            }
            return null;
        }

        @Override
        public void insert(User user) {
            if (failure != null) {
                throw failure;
            }
            users.add(user);
        }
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
