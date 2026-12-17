package com.leonaguillar.userauth.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

// Tabela de usuários no banco local. Email e CPF não podem se repetir.
@Entity(tableName = "users", indices = {
        @Index(value = "email", unique = true),
        @Index(value = "cpf", unique = true)
})
public class User {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public final String email;

    @NonNull
    public final String cpf;

    @NonNull
    @ColumnInfo(name = "password_hash")
    public final String passwordHash;

    public User(@NonNull String email, @NonNull String cpf, @NonNull String passwordHash) {
        this.email = email;
        this.cpf = cpf;
        this.passwordHash = passwordHash;
    }

}
