package com.example.testecpf;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Representa um usuário cadastrado.
 *
 * <p>Com a anotação {@code @Entity}, o Room cria uma tabela chamada {@code Pessoa}, em que cada
 * atributo da classe corresponde a uma coluna.</p>
 */
@Entity
public class Pessoa {

        // Identificador gerado automaticamente pelo banco a cada novo cadastro
        @PrimaryKey(autoGenerate = true)
        public int id;

        @ColumnInfo(name = "campo_email")
        public String email;

        // TODO: armazenar o hash da senha no lugar do texto original
        @ColumnInfo(name = "campo_senha")
        public String senha;

        @ColumnInfo(name = "campo_cpf")
        public String cpf;
}

