package com.example.testecpf;

import android.annotation.SuppressLint;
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

import validadores.validaCpf;
import validadores.validaEmail;
import validadores.validaSenha;

/**
 * Tela de login. Valida o formato dos dados e procura o usuário no banco de dados local.
 */
public class tela_login extends AppCompatActivity {

    // Valores digitados pelo usuário, lidos ao tocar no botão de entrar
    String email_Login;
    String senha_Login;

    @SuppressLint("MissingInflatedId")
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.tela_login);

        // Ajusta o espaçamento para o conteúdo não ficar atrás das barras do sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tela_login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button entrar = findViewById(R.id.botao_entrar_login);
        entrar.setOnClickListener(v ->{
            Entrar(v);
        });

    }

    /**
     * Valida os dados digitados e realiza o login.
     *
     * <p>A mensagem de erro não informa se o problema está no email ou na senha, para não revelar
     * quais emails estão cadastrados.</p>
     */
    public void Entrar(View view){

        // Obtém a referência de cada campo da tela e lê o valor digitado
        EditText texto_email = findViewById(R.id.Campo_email_login);
        email_Login = texto_email.getText().toString();

        EditText texto_senha = findViewById(R.id.Campo_senha_login);
        senha_Login = texto_senha.getText().toString();

        // Verifica o formato antes de consultar o banco, o que evita buscas desnecessárias
        if (validaEmail.ValidadorEmail(email_Login) == true && validaSenha.ValidadorSenha(senha_Login) == true){

            // Abre o banco local. O nome "bancoLocal" deve ser o mesmo usado na tela de cadastro.
            // TODO: executar a consulta fora da thread principal e remover allowMainThreadQueries
            dataBaseRoom banco = Room.databaseBuilder(getApplicationContext(),
            dataBaseRoom.class, "bancoLocal")
            .allowMainThreadQueries()
            .build();

            // A consulta retorna null quando não existe usuário com esse email e essa senha
            Pessoa usuarioEncontardo = banco.PegarPessoaDao().fazerLogin(email_Login, senha_Login);

            if (usuarioEncontardo != null){
                Toast.makeText(this, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show();

                // CLEAR_TASK remove as telas anteriores da pilha, para que o botão voltar
                // não retorne à tela de login depois que o usuário entrou
                Intent mudarDeTela = new Intent(this, tela_Home_Page.class);
                mudarDeTela.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(mudarDeTela);
                finish();
            }
            else{
                Toast.makeText(this, "Email ou senha incorretos.", Toast.LENGTH_SHORT).show();
            }

        }
        else{
            Toast.makeText(this, "Email ou senha inválidos. Verifique os dados informados.", Toast.LENGTH_SHORT).show();
        }

    }

}