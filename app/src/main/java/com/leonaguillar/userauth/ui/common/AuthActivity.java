package com.leonaguillar.userauth.ui.common;

import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LiveData;

import com.google.android.material.textfield.TextInputLayout;
import com.leonaguillar.userauth.ui.home.HomeActivity;

// Comportamento compartilhado pelas telas de login e cadastro
public abstract class AuthActivity extends AppCompatActivity {

    // Os campos devem vir na ordem em que aparecem na tela
    protected void observe(AuthViewModel viewModel, View submitButton, TextInputLayout... fields) {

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

        viewModel.getFocusError().observe(this, event -> {
            if (event.consume() != null) {
                focusFirstError(fields);
            }
        });

    }

    // Mostra o erro embaixo do campo e remove quando o usuário volta a digitar
    protected void observeError(TextInputLayout field, EditText editText,
                                LiveData<Integer> error, Runnable clearError) {

        error.observe(this, text -> field.setError(text == null ? null : getString(text)));

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                // Ao girar a tela, o Android preenche os campos de novo antes do estado RESUMED.
                // Nesse caso o erro deve continuar visível.
                boolean typedByUser = getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED);
                if (typedByUser && error.getValue() != null) {
                    clearError.run();
                }
            }
        });

    }

    private void focusFirstError(TextInputLayout... fields) {
        for (TextInputLayout field : fields) {
            if (field.getError() != null) {
                field.requestFocus();
                return;
            }
        }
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
