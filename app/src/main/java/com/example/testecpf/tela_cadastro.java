package com.example.testecpf;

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

import validadores.validaCpf;
import validadores.validaEmail;
import validadores.validaSenha;

public class tela_cadastro extends AppCompatActivity {

    String email_Cadastro;
    String senha_Cadastro;
    String cpf_Cadastrado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.tela_cadastro);

        // Evita que o conteúdo fique atrás das barras do sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tela_cadastro), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Switch meuSwitch = findViewById(R.id.switch_tema);

        // Deixa a chave na posição do tema atual
        int modoAtual = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;

        if (modoAtual == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
            meuSwitch.setChecked(true);
        }

        meuSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                mudarOModoDoTema(isChecked);
            }
        });

    }

    public void mudarOModoDoTema(boolean ativado){

        if (ativado) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }
        else{
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

    }

    // Chamado pelo onClick do botão em tela_cadastro.xml
    public void botaoStart(View view) {

        EditText campoCpf = findViewById(R.id.Campo_cpf);
        cpf_Cadastrado = campoCpf.getText().toString();

        EditText texto_email = findViewById(R.id.Campo_email);
        email_Cadastro = texto_email.getText().toString().trim();

        EditText texto_senha = findViewById(R.id.Campo_senha);
        senha_Cadastro = texto_senha.getText().toString();

        if (validaCpf.ValidadorCpf(cpf_Cadastrado)
                && validaEmail.ValidadorEmail(email_Cadastro)
                && validaSenha.ValidadorSenha(senha_Cadastro)){

            Pessoa pessoaCadastro = new Pessoa();
            pessoaCadastro.email = email_Cadastro;
            pessoaCadastro.senha = senha_Cadastro;
            pessoaCadastro.cpf = cpf_Cadastrado;

            // TODO: tirar o acesso ao banco da thread principal
            dataBaseRoom banco = Room.databaseBuilder(getApplicationContext(),
            dataBaseRoom.class, "bancoLocal")
            .allowMainThreadQueries()
            .build();
            banco.PegarPessoaDao().inserirPessoa(pessoaCadastro);

            Toast.makeText(this, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show();

            // Limpa as telas anteriores para o botão voltar não reabrir o cadastro
            Intent mudarDeTelaCadastro = new Intent(this, tela_Home_Page.class);
            mudarDeTelaCadastro.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(mudarDeTelaCadastro);

        }
        else{
            Toast.makeText(tela_cadastro.this, "CPF, email ou senha inválidos. Verifique os dados informados.", Toast.LENGTH_SHORT).show();
        }

    }

    // TODO: salvar um email e uma senha padrão
}
