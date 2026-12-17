package com.leonaguillar.userauth.ui.register;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.data.local.FakeUserDao;
import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.security.PasswordHasher;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class RegisterViewModelTest {

    private static final String CPF = "52998224725";
    private static final String EMAIL = "leon@gmail.com";
    private static final String PASSWORD = "abcd1234";

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private FakeUserDao userDao;
    private RegisterViewModel viewModel;

    @Before
    public void setUp() {
        userDao = new FakeUserDao();
        viewModel = new RegisterViewModel(new UserRepository(
                userDao, new PasswordHasher(4), Runnable::run, Runnable::run));
    }

    @Test
    public void savesUserAndOpensHome() {
        viewModel.register(CPF, EMAIL, PASSWORD);

        assertMessage(R.string.register_success);
        assertNotNull(viewModel.getOpenHome().getValue());
        assertEquals(1, userDao.users.size());
    }

    @Test
    public void doesNotSaveInvalidData() {
        viewModel.register("11111111111", EMAIL, PASSWORD);
        assertMessage(R.string.register_invalid_data);

        viewModel.register(CPF, "leon", PASSWORD);
        assertMessage(R.string.register_invalid_data);

        viewModel.register(CPF, EMAIL, "123456");
        assertMessage(R.string.register_invalid_data);

        assertTrue(userDao.users.isEmpty());
        assertNull(viewModel.getOpenHome().getValue());
    }

    @Test
    public void showsWhichDataIsAlreadyUsed() {
        viewModel.register(CPF, EMAIL, PASSWORD);

        viewModel.register("11144477735", EMAIL, PASSWORD);
        assertMessage(R.string.register_email_already_used);

        viewModel.register(CPF, "outro@gmail.com", PASSWORD);
        assertMessage(R.string.register_cpf_already_used);
    }

    @Test
    public void allowsNewAttemptWhenDatabaseFails() {
        userDao.failure = new IllegalStateException("Banco indisponível");

        viewModel.register(CPF, EMAIL, PASSWORD);

        assertMessage(R.string.error_unexpected);
        assertFalse(viewModel.isLoading().getValue());
    }

    private void assertMessage(int expected) {
        assertEquals(Integer.valueOf(expected), viewModel.getMessage().getValue().consume());
    }

}
