package com.leonaguillar.userauth.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.leonaguillar.userauth.security.PasswordHasher;

// Aumentar a versão e criar uma migração sempre que uma tabela mudar
@Database(entities = {User.class}, version = 2)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "user_auth.db";

    private static volatile AppDatabase instance;

    public abstract UserDao userDao();

    // Abrir o banco é caro, então o aplicativo inteiro usa a mesma instância
    public static AppDatabase getInstance(Context context) {

        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, DATABASE_NAME)
                            .addMigrations(new HashPasswordsMigration(new PasswordHasher()))
                            .build();
                }
            }
        }

        return instance;
    }

}
