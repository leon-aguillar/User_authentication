package com.leonaguillar.userauth.ui.register;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.data.local.AppDatabase;
import com.leonaguillar.userauth.data.local.User;
import com.leonaguillar.userauth.ui.home.HomeActivity;
import com.leonaguillar.userauth.validation.CpfValidator;
import com.leonaguillar.userauth.validation.EmailValidator;
import com.leonaguillar.userauth.validation.PasswordValidator;

public class RegisterActivity extends AppCompatActivity {

    String email;
    String password;
    String cpf;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        // Evita que o conteúdo fique atrás das barras do sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Switch switchTheme = findViewById(R.id.switch_theme);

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
        cpf = editCpf.getText().toString();

        EditText editEmail = findViewById(R.id.edit_email);
        email = editEmail.getText().toString().trim();

        EditText editPassword = findViewById(R.id.edit_password);
        password = editPassword.getText().toString();

        if (CpfValidator.isValid(cpf)
                && EmailValidator.isValid(email)
                && PasswordValidator.isValid(password)) {

            User user = new User();
            user.email = email;
            user.password = password;
            user.cpf = cpf;

            // TODO: tirar o acesso ao banco da thread principal
            AppDatabase database = Room.databaseBuilder(getApplicationContext(),
                            AppDatabase.class, "user_auth.db")
                    .allowMainThreadQueries()
                    .build();
            database.userDao().insert(user);

            Toast.makeText(this, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show();

            // Limpa as telas anteriores para o botão voltar não reabrir o cadastro
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

        } else {
            Toast.makeText(this, "CPF, email ou senha inválidos. Verifique os dados informados.", Toast.LENGTH_SHORT).show();
        }

    }

    // TODO: salvar um email e uma senha padrão
}
