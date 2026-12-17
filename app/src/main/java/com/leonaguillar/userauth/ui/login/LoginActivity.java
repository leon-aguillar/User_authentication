package com.leonaguillar.userauth.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import com.leonaguillar.userauth.R;
import com.leonaguillar.userauth.data.local.AppDatabase;
import com.leonaguillar.userauth.data.local.User;
import com.leonaguillar.userauth.ui.home.HomeActivity;
import com.leonaguillar.userauth.validation.EmailValidator;

public class LoginActivity extends AppCompatActivity {

    String email;
    String password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // Evita que o conteúdo fique atrás das barras do sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button buttonLogin = findViewById(R.id.button_login);
        buttonLogin.setOnClickListener(v -> {
            onLoginClick(v);
        });

    }

    public void onLoginClick(View view) {

        EditText editEmail = findViewById(R.id.edit_email);
        email = editEmail.getText().toString().trim();

        EditText editPassword = findViewById(R.id.edit_password);
        password = editPassword.getText().toString();

        // A regra de tamanho da senha vale só no cadastro
        if (EmailValidator.isValid(email) && !password.isEmpty()) {

            // TODO: tirar o acesso ao banco da thread principal
            AppDatabase database = Room.databaseBuilder(getApplicationContext(),
                            AppDatabase.class, "user_auth.db")
                    .allowMainThreadQueries()
                    .build();

            // Retorna null quando o email ou a senha não conferem
            User user = database.userDao().findByEmailAndPassword(email, password);

            if (user != null) {
                Toast.makeText(this, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show();

                // Limpa as telas anteriores para o botão voltar não reabrir o login
                Intent intent = new Intent(this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Email ou senha incorretos.", Toast.LENGTH_SHORT).show();
            }

        } else {
            Toast.makeText(this, "Email ou senha inválidos. Verifique os dados informados.", Toast.LENGTH_SHORT).show();
        }

    }

}
