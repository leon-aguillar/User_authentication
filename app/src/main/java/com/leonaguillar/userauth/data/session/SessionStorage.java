package com.leonaguillar.userauth.data.session;

// Lembra qual usuário está conectado
public interface SessionStorage {

    int NO_USER = -1;

    // Retorna NO_USER quando ninguém está conectado
    int getUserId();

    void saveUserId(int userId);

    void clear();

}
