package com.leonaguillar.userauth.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

// Tabela de usuários no banco local
@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String email;

    // TODO: salvar a senha com hash
    public String password;

    public String cpf;

}
