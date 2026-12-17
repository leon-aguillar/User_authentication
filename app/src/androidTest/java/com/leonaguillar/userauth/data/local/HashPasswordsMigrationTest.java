package com.leonaguillar.userauth.data.local;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.database.Cursor;

import androidx.room.testing.MigrationTestHelper;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.leonaguillar.userauth.security.PasswordHasher;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

@RunWith(AndroidJUnit4.class)
public class HashPasswordsMigrationTest {

    private static final String TEST_DATABASE = "migration_test.db";

    @Rule
    public MigrationTestHelper helper = new MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(), AppDatabase.class);

    @Test
    public void hashesPasswordsAndKeepsNewestUser() throws IOException {

        try (SupportSQLiteDatabase database = helper.createDatabase(TEST_DATABASE, 1)) {
            insertUser(database, "leon@gmail.com", "52998224725", "123456");
            insertUser(database, "Leon@gmail.com", "52998224725", "abcd1234");
            insertUser(database, "outro@gmail.com", "11144477735", "senha123");
        }

        PasswordHasher passwordHasher = new PasswordHasher(4);
        // Também confere se a estrutura final é igual à esperada pelo Room
        SupportSQLiteDatabase database = helper.runMigrationsAndValidate(
                TEST_DATABASE, 2, true, new HashPasswordsMigration(passwordHasher));

        try (Cursor cursor = database.query("SELECT email, password_hash FROM users ORDER BY id")) {
            assertEquals(2, cursor.getCount());

            cursor.moveToFirst();
            assertEquals("leon@gmail.com", cursor.getString(0));
            assertTrue(passwordHasher.verify("abcd1234", cursor.getString(1)));

            cursor.moveToNext();
            assertEquals("outro@gmail.com", cursor.getString(0));
            assertTrue(passwordHasher.verify("senha123", cursor.getString(1)));
        }
    }

    private static void insertUser(SupportSQLiteDatabase database,
                                   String email, String cpf, String password) {
        database.execSQL("INSERT INTO users (email, cpf, password) VALUES (?, ?, ?)",
                new Object[]{email, cpf, password});
    }

}
