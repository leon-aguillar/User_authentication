package com.leonaguillar.userauth.security;

import at.favre.lib.crypto.bcrypt.BCrypt;
import at.favre.lib.crypto.bcrypt.LongPasswordStrategies;
import at.favre.lib.crypto.bcrypt.LongPasswordStrategy;

public class PasswordHasher {

    // Cada ponto a mais dobra o tempo do cálculo e dificulta ataques de força bruta
    private static final int DEFAULT_COST = 12;

    private static final BCrypt.Version VERSION = BCrypt.Version.VERSION_2A;

    // O BCrypt aceita até 72 bytes. Senhas maiores passam antes por SHA-512.
    private static final LongPasswordStrategy LONG_PASSWORD = LongPasswordStrategies.hashSha512(VERSION);

    private final int cost;

    public PasswordHasher() {
        this(DEFAULT_COST);
    }

    public PasswordHasher(int cost) {
        this.cost = cost;
    }

    // O salt é aleatório e fica guardado dentro do próprio hash
    public String hash(String password) {
        return BCrypt.with(VERSION, LONG_PASSWORD).hashToString(cost, password.toCharArray());
    }

    public boolean verify(String password, String passwordHash) {
        return BCrypt.verifyer(VERSION, LONG_PASSWORD).verify(password.toCharArray(), passwordHash).verified;
    }

}
