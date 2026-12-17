package com.leonaguillar.userauth.data.local;

import java.util.ArrayList;
import java.util.List;

// Substitui o banco nos testes unitários
public class FakeUserDao implements UserDao {

    public final List<User> users = new ArrayList<>();
    public RuntimeException failure;

    @Override
    public User findByEmail(String email) {
        for (User user : users) {
            if (user.email.equals(email)) {
                return user;
            }
        }
        return null;
    }

    @Override
    public boolean existsByEmail(String email) {
        return findByEmail(email) != null;
    }

    @Override
    public boolean existsByCpf(String cpf) {
        for (User user : users) {
            if (user.cpf.equals(cpf)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public User findById(int id) {
        if (failure != null) {
            throw failure;
        }
        for (User user : users) {
            if (user.id == id) {
                return user;
            }
        }
        return null;
    }

    @Override
    public long insert(User user) {
        if (failure != null) {
            throw failure;
        }
        users.add(user);
        user.id = users.size();
        return user.id;
    }

}
