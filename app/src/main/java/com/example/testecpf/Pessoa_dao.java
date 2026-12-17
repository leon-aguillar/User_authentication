package com.example.testecpf;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

/**
 * Operações de acesso à tabela {@link Pessoa}.
 *
 * <p>DAO significa Data Access Object (objeto de acesso a dados). O Room gera a implementação
 * desta interface durante a compilação, a partir das anotações de cada método.</p>
 */
@Dao
public interface Pessoa_dao {

    /**
     * Busca o usuário que tenha exatamente o email e a senha informados.
     *
     * <p>Os parâmetros com dois-pontos, como {@code :emailDigitado}, são substituídos pelo Room
     * de forma segura, o que evita injeção de SQL.</p>
     *
     * @return o usuário encontrado ou {@code null} se nenhum registro corresponder
     */
    @Query("SELECT * FROM Pessoa WHERE campo_email = :emailDigitado AND campo_senha = :senhaDigitada")
    Pessoa fazerLogin(String emailDigitado, String senhaDigitada);

    /** Insere um novo usuário na tabela. */
    @Insert
    void inserirPessoa(Pessoa pessoaNova);

}
