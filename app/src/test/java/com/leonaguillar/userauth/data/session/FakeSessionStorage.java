package com.leonaguillar.userauth.data.session;

// Substitui as preferências do Android nos testes unitários
public class FakeSessionStorage implements SessionStorage {

    private int userId = NO_USER;

    @Override
    public int getUserId() {
        return userId;
    }

    @Override
    public void saveUserId(int userId) {
        this.userId = userId;
    }

    @Override
    public void clear() {
        userId = NO_USER;
    }

}
