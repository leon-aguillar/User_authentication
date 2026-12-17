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
import com.leonaguillar.userauth.data.session.FakeSessionStorage;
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
                userDao, new PasswordHasher(4), new FakeSessionStorage(), Runnable::run, Runnable::run));
    }

    @Test
    public void savesUserAndOpensHome() {
        viewModel.register(CPF, EMAIL, PASSWORD);

        assertMessage(R.string.register_success);
        assertNotNull(viewModel.getOpenHome().getValue());
        assertEquals(1, userDao.users.size());
    }

    @Test
    public void showsErrorOnlyInInvalidField() {
        viewModel.register("11111111111", EMAIL, PASSWORD);
        assertErrors(R.string.error_cpf_invalid, null, null);

        viewModel.register(CPF, "leon", PASSWORD);
        assertErrors(null, R.string.error_email_invalid, null);

        viewModel.register(CPF, EMAIL, "123456");
        assertErrors(null, null, R.string.error_password_invalid);

        assertTrue(userDao.users.isEmpty());
        assertNull(viewModel.getOpenHome().getValue());
    }

    @Test
    public void showsErrorInAllEmptyFields() {
        viewModel.register("", " ", "");

        assertErrors(R.string.error_cpf_required,
                R.string.error_email_required,
                R.string.error_password_required);
        assertNotNull(viewModel.getFocusError().getValue().consume());
    }

    @Test
    public void showsWhichDataIsAlreadyUsed() {
        viewModel.register(CPF, EMAIL, PASSWORD);

        viewModel.register("11144477735", EMAIL, PASSWORD);
        assertErrors(null, R.string.register_email_already_used, null);

        viewModel.register(CPF, "outro@gmail.com", PASSWORD);
        assertErrors(R.string.register_cpf_already_used, null, null);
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

    private void assertErrors(Integer cpf, Integer email, Integer password) {
        assertEquals(cpf, viewModel.getCpfError().getValue());
        assertEquals(email, viewModel.getEmailError().getValue());
        assertEquals(password, viewModel.getPasswordError().getValue());
    }

}
