package com.leonaguillar.userauth.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;

// Aumentar a versão e criar uma migração sempre que uma tabela mudar
@Database(entities = {User.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao userDao();

}
