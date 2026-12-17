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

/**
 * Tela de cadastro. Valida CPF, email e senha e salva o novo usuário no banco de dados local.
 *
 * <p>As regras de validação ficam no pacote {@code validadores}, separadas da tela, para que
 * também possam ser usadas no login.</p>
 */
public class tela_cadastro extends AppCompatActivity {

    // Valores digitados pelo usuário, lidos ao tocar no botão de cadastrar
    String email_Cadastro;
    String senha_Cadastro;
    String cpf_Cadastrado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.tela_cadastro);

        // Ajusta o espaçamento para o conteúdo não ficar atrás das barras do sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tela_cadastro), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Switch meuSwitch = findViewById(R.id.switch_tema);

        // Consulta o tema em uso para que a chave apareça na posição correta ao abrir a tela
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

    /**
     * Alterna entre o tema claro e o tema escuro em todo o aplicativo.
     *
     * @param ativado {@code true} para usar o tema escuro
     */
    public void mudarOModoDoTema(boolean ativado){

        if (ativado) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }
        else{
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

    }

    /**
     * Valida os dados digitados e realiza o cadastro.
     *
     * <p>É chamado pelo botão "Cadastrar", por meio do atributo {@code android:onClick} do layout
     * {@code tela_cadastro.xml}. Se este método for renomeado, o layout também deve ser alterado.</p>
     */
    public void botaoStart(View view) {

        // Obtém a referência de cada campo da tela e lê o valor digitado
        EditText campoCpf = findViewById(R.id.Campo_cpf);
        cpf_Cadastrado = campoCpf.getText().toString();

        EditText texto_email = findViewById(R.id.Campo_email);
        email_Cadastro = texto_email.getText().toString();

        EditText texto_senha = findViewById(R.id.Campo_senha);
        senha_Cadastro = texto_senha.getText().toString();

        // O cadastro só é realizado se os três dados forem válidos
        if (validaCpf.ValidadorCpf(cpf_Cadastrado) == true && validaEmail.ValidadorEmail(email_Cadastro) == true && validaSenha.ValidadorSenha(senha_Cadastro) == true){

            // Reúne os dados no objeto que será salvo como uma linha da tabela
            Pessoa pessoaCadastro = new Pessoa();
            pessoaCadastro.email = email_Cadastro;
            pessoaCadastro.senha = senha_Cadastro;
            pessoaCadastro.cpf = cpf_Cadastrado;

            // Abre o banco local, que é criado automaticamente no primeiro uso.
            // TODO: executar a inserção fora da thread principal e remover allowMainThreadQueries
            dataBaseRoom banco = Room.databaseBuilder(getApplicationContext(),
            dataBaseRoom.class, "bancoLocal")
            .allowMainThreadQueries()
            .build();
            banco.PegarPessoaDao().inserirPessoa(pessoaCadastro);

            Toast.makeText(this, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show();

            // CLEAR_TASK remove as telas anteriores da pilha, para que o botão voltar
            // não retorne ao formulário depois que o cadastro foi concluído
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
