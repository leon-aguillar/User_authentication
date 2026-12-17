package com.leonaguillar.userauth.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

// Consultas da tabela users. O Room gera a implementação na compilação.
@Dao
public interface UserDao {

    // Retorna null se não encontrar o usuário
    @Query("SELECT * FROM users WHERE email = :email")
    User findByEmail(String email);

    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE email = :email)")
    boolean existsByEmail(String email);

    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE cpf = :cpf)")
    boolean existsByCpf(String cpf);

    // Retorna null se não encontrar o usuário
    @Query("SELECT * FROM users WHERE id = :id")
    User findById(int id);

    // Retorna o id do novo usuário
    @Insert
    long insert(User user);

}
