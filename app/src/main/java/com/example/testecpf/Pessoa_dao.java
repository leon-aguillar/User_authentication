package com.example.testecpf;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

// Consultas da tabela Pessoa. O Room gera a implementação na compilação.
@Dao
public interface Pessoa_dao {

    // Retorna null se não encontrar o usuário
    @Query("SELECT * FROM Pessoa WHERE campo_email = :emailDigitado AND campo_senha = :senhaDigitada")
    Pessoa fazerLogin(String emailDigitado, String senhaDigitada);

    @Insert
    void inserirPessoa(Pessoa pessoaNova);

}
