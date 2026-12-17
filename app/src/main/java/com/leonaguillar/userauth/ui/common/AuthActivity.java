package com.leonaguillar.userauth.ui.common;

import android.content.Intent;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.leonaguillar.userauth.ui.home.HomeActivity;

// Comportamento compartilhado pelas telas de login e cadastro
public abstract class AuthActivity extends AppCompatActivity {

    protected void observe(AuthViewModel viewModel, View submitButton) {

        viewModel.isLoading().observe(this, loading -> submitButton.setEnabled(!loading));

        viewModel.getMessage().observe(this, event -> {
            Integer message = event.consume();
            if (message != null) {
                showMessage(message);
            }
        });

        viewModel.getOpenHome().observe(this, event -> {
            if (event.consume() != null) {
                openHome();
            }
        });

    }

    private void showMessage(@StringRes int message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void openHome() {

        // Limpa as telas anteriores para o botão voltar não reabrir o formulário
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

    }

}
