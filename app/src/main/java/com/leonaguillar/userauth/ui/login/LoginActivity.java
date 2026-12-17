package com.leonaguillar.userauth.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.data.local.User;
import com.leonaguillar.userauth.data.repository.RepositoryCallback;
import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.ui.common.WindowInsetsHelper;
import com.leonaguillar.userauth.ui.home.HomeActivity;
import com.leonaguillar.userauth.validation.EmailValidator;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        userRepository = UserRepository.getInstance(this);

        WindowInsetsHelper.applyTo(findViewById(R.id.main));

        Button buttonLogin = findViewById(R.id.button_login);
        buttonLogin.setOnClickListener(v -> {
            onLoginClick(v);
        });

    }

    public void onLoginClick(View view) {

        EditText editEmail = findViewById(R.id.edit_email);
        String email = editEmail.getText().toString().trim();

        EditText editPassword = findViewById(R.id.edit_password);
        String password = editPassword.getText().toString();

        // A regra de tamanho da senha vale só no cadastro
        if (!EmailValidator.isValid(email) || password.isEmpty()) {
            showMessage(R.string.login_invalid_data);
            return;
        }

        view.setEnabled(false);

        userRepository.login(email, password, new RepositoryCallback<User>() {
            @Override
            public void onSuccess(User user) {

                if (user == null) {
                    view.setEnabled(true);
                    showMessage(R.string.login_wrong_credentials);
                    return;
                }

                showMessage(R.string.login_success);
                openHome();
            }

            @Override
            public void onError(Exception exception) {
                Log.e(TAG, "Erro ao fazer login", exception);
                view.setEnabled(true);
                showMessage(R.string.error_unexpected);
            }
        });

    }

    private void openHome() {

        // Limpa as telas anteriores para o botão voltar não reabrir o login
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

    }

    private void showMessage(@StringRes int message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

}
