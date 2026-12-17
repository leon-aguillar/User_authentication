package com.leonaguillar.userauth.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

// Consultas da tabela users. O Room gera a implementação na compilação.
@Dao
public interface UserDao {

    // Retorna null se não encontrar o usuário
    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    User findByEmailAndPassword(String email, String password);

    @Insert
    void insert(User user);

}
