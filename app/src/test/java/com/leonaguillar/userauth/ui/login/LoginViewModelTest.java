package com.leonaguillar.userauth.ui.login;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;

import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.data.local.FakeUserDao;
import com.leonaguillar.userauth.data.local.User;
import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.data.session.FakeSessionStorage;
import com.leonaguillar.userauth.security.PasswordHasher;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class LoginViewModelTest {

    private static final String EMAIL = "leon@gmail.com";
    private static final String PASSWORD = "abcd1234";

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private final List<Runnable> pendingTasks = new ArrayList<>();
    private LoginViewModel viewModel;

    @Before
    public void setUp() {
        PasswordHasher passwordHasher = new PasswordHasher(4);
        FakeUserDao userDao = new FakeUserDao();
        userDao.insert(new User(EMAIL, "52998224725", passwordHasher.hash(PASSWORD)));

        // As tarefas do banco esperam até runPendingTasks, como se fossem demoradas
        viewModel = new LoginViewModel(new UserRepository(
                userDao, passwordHasher, new FakeSessionStorage(), pendingTasks::add, Runnable::run));
    }

    @Test
    public void opensHomeWhenCredentialsMatch() {
        viewModel.login(" " + EMAIL + " ", PASSWORD);
        runPendingTasks();

        assertMessage(R.string.login_success);
        assertNotNull(viewModel.getOpenHome().getValue());
    }

    @Test
    public void showsErrorWhenPasswordIsWrong() {
        viewModel.login(EMAIL, "errada123");
        runPendingTasks();

        assertError(R.string.login_wrong_credentials, viewModel.getPasswordError());
        assertNull(viewModel.getOpenHome().getValue());
        assertFalse(viewModel.isLoading().getValue());
    }

    @Test
    public void doesNotAccessDatabaseWhenDataIsInvalid() {
        viewModel.login("leon", "");

        assertError(R.string.error_email_invalid, viewModel.getEmailError());
        assertError(R.string.error_password_required, viewModel.getPasswordError());
        assertTrue(pendingTasks.isEmpty());
    }

    @Test
    public void clearsPreviousErrorsWhenDataIsFixed() {
        viewModel.login("", "");
        assertError(R.string.error_email_required, viewModel.getEmailError());

        viewModel.login(EMAIL, PASSWORD);

        assertError(null, viewModel.getEmailError());
        assertError(null, viewModel.getPasswordError());
    }

    @Test
    public void staysLoadingUntilDatabaseAnswers() {
        viewModel.login(EMAIL, "errada123");
        assertTrue(viewModel.isLoading().getValue());

        runPendingTasks();
        assertFalse(viewModel.isLoading().getValue());
    }

    @Test
    public void messageIsDeliveredOnlyOnce() {
        viewModel.login(EMAIL, PASSWORD);
        runPendingTasks();

        assertNotNull(viewModel.getMessage().getValue().consume());
        assertNull(viewModel.getMessage().getValue().consume());
    }

    private void runPendingTasks() {
        for (Runnable task : pendingTasks) {
            task.run();
        }
        pendingTasks.clear();
    }

    private void assertMessage(int expected) {
        assertEquals(Integer.valueOf(expected), viewModel.getMessage().getValue().consume());
    }

    private static void assertError(Integer expected, LiveData<Integer> error) {
        assertEquals(expected, error.getValue());
    }

}
