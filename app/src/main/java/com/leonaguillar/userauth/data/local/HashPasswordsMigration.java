package com.leonaguillar.userauth.data.local;

import android.database.Cursor;

import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.leonaguillar.userauth.security.PasswordHasher;

import java.util.Locale;

// Versão 1 para 2: troca as senhas em texto puro por hash e impede email e CPF repetidos
class HashPasswordsMigration extends Migration {

    private final PasswordHasher passwordHasher;

    HashPasswordsMigration(PasswordHasher passwordHasher) {
        super(1, 2);
        this.passwordHasher = passwordHasher;
    }

    @Override
    public void migrate(@NonNull SupportSQLiteDatabase database) {

        database.execSQL("CREATE TABLE users_new ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                + "email TEXT NOT NULL, "
                + "cpf TEXT NOT NULL, "
                + "password_hash TEXT NOT NULL)");
        database.execSQL("CREATE UNIQUE INDEX index_users_email ON users_new (email)");
        database.execSQL("CREATE UNIQUE INDEX index_users_cpf ON users_new (cpf)");

        copyUsers(database);

        database.execSQL("DROP TABLE users");
        database.execSQL("ALTER TABLE users_new RENAME TO users");
    }

    // Começa pelo cadastro mais recente. Os repetidos mais antigos são ignorados.
    private void copyUsers(SupportSQLiteDatabase database) {

        try (Cursor cursor = database.query("SELECT id, email, cpf, password FROM users "
                + "WHERE email IS NOT NULL AND cpf IS NOT NULL AND password IS NOT NULL "
                + "ORDER BY id DESC")) {

            while (cursor.moveToNext()) {
                database.execSQL("INSERT OR IGNORE INTO users_new (id, email, cpf, password_hash) "
                        + "VALUES (?, ?, ?, ?)", new Object[]{
                        cursor.getLong(0),
                        cursor.getString(1).toLowerCase(Locale.ROOT),
                        cursor.getString(2),
                        passwordHasher.hash(cursor.getString(3))
                });
            }
        }
    }

}
