package com.userauth.app.ui.home;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.userauth.app.R;
import com.userauth.app.data.local.FakeUserDao;
import com.userauth.app.data.local.User;
import com.userauth.app.data.repository.UserRepository;
import com.userauth.app.data.session.FakeSessionStorage;
import com.userauth.app.security.PasswordHasher;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class HomeViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private FakeUserDao userDao;
    private UserRepository repository;

    @Before
    public void setUp() {
        userDao = new FakeUserDao();
        FakeSessionStorage sessionStorage = new FakeSessionStorage();
        repository = new UserRepository(userDao, new PasswordHasher(4),
                sessionStorage, Runnable::run, Runnable::run);

        long userId = userDao.insert(new User("leon@gmail.com", "52998224725", "hash"));
        sessionStorage.saveUserId((int) userId);
    }

    @Test
    public void showsEmailAndMaskedCpf() {
        HomeViewModel viewModel = new HomeViewModel(repository);

        assertEquals("leon@gmail.com", viewModel.getEmail().getValue());
        assertEquals("***.982.247-**", viewModel.getMaskedCpf().getValue());
        assertNull(viewModel.getOpenWelcome().getValue());
    }

    @Test
    public void logoutEndsSessionAndOpensWelcome() {
        HomeViewModel viewModel = new HomeViewModel(repository);

        viewModel.logout();

        assertFalse(repository.isLoggedIn());
        assertNotNull(viewModel.getOpenWelcome().getValue());
    }

    @Test
    public void endsSessionWhenAccountNoLongerExists() {
        userDao.users.clear();

        HomeViewModel viewModel = new HomeViewModel(repository);

        assertFalse(repository.isLoggedIn());
        assertNotNull(viewModel.getOpenWelcome().getValue());
    }

    @Test
    public void showsErrorWhenDatabaseFails() {
        userDao.failure = new IllegalStateException("Banco indisponível");

        HomeViewModel viewModel = new HomeViewModel(repository);

        assertEquals(Integer.valueOf(R.string.error_unexpected),
                viewModel.getMessage().getValue().consume());
    }

}
