package com.leonaguillar.userauth.ui.register;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.data.repository.RegisterResult;
import com.leonaguillar.userauth.data.repository.RepositoryCallback;
import com.leonaguillar.userauth.data.repository.UserRepository;
import com.leonaguillar.userauth.ui.common.WindowInsetsHelper;
import com.leonaguillar.userauth.ui.home.HomeActivity;
import com.leonaguillar.userauth.validation.CpfValidator;
import com.leonaguillar.userauth.validation.EmailValidator;
import com.leonaguillar.userauth.validation.PasswordValidator;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";

    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        userRepository = UserRepository.getInstance(this);

        WindowInsetsHelper.applyTo(findViewById(R.id.main));

        MaterialSwitch switchTheme = findViewById(R.id.switch_theme);

        // Deixa a chave na posição do tema atual
        int currentNightMode = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;

        if (currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
            switchTheme.setChecked(true);
        }

        switchTheme.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                applyTheme(isChecked);
            }
        });

    }

    public void applyTheme(boolean darkMode) {

        if (darkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

    }

    // Chamado pelo onClick do botão em activity_register.xml
    public void onRegisterClick(View view) {

        EditText editCpf = findViewById(R.id.edit_cpf);
        String cpf = editCpf.getText().toString();

        EditText editEmail = findViewById(R.id.edit_email);
        String email = editEmail.getText().toString().trim();

        EditText editPassword = findViewById(R.id.edit_password);
        String password = editPassword.getText().toString();

        if (!CpfValidator.isValid(cpf)
                || !EmailValidator.isValid(email)
                || !PasswordValidator.isValid(password)) {
            showMessage(R.string.register_invalid_data);
            return;
        }

        // Evita dois cadastros com toques seguidos no botão
        view.setEnabled(false);

        userRepository.register(cpf, email, password, new RepositoryCallback<RegisterResult>() {
            @Override
            public void onSuccess(RegisterResult result) {

                if (result == RegisterResult.SUCCESS) {
                    showMessage(R.string.register_success);
                    openHome();
                    return;
                }

                view.setEnabled(true);
                showMessage(result == RegisterResult.EMAIL_ALREADY_USED
                        ? R.string.register_email_already_used
                        : R.string.register_cpf_already_used);
            }

            @Override
            public void onError(Exception exception) {
                Log.e(TAG, "Erro ao cadastrar o usuário", exception);
                view.setEnabled(true);
                showMessage(R.string.error_unexpected);
            }
        });

    }

    private void openHome() {

        // Limpa as telas anteriores para o botão voltar não reabrir o cadastro
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

    }

    private void showMessage(@StringRes int message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    // TODO: salvar um email e uma senha padrão
}
