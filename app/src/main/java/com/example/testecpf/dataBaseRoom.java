package com.example.testecpf;

import androidx.room.Database;
import androidx.room.RoomDatabase;

/**
 * Configuração do banco de dados local, criado com a biblioteca Room sobre o SQLite.
 *
 * <p>O número de {@code version} deve aumentar sempre que a estrutura das tabelas mudar, com uma
 * migração correspondente. Sem isso, o aplicativo falha ao abrir um banco já existente.</p>
 */
@Database(entities = {Pessoa.class}, version = 1)
public abstract class dataBaseRoom extends RoomDatabase{

    /** Fornece o objeto usado para consultar e inserir usuários. */
    public abstract Pessoa_dao PegarPessoaDao();

}
