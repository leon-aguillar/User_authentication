package com.leonaguillar.userauth.ui.common;

// Valor entregue uma única vez. Evita repetir a mensagem quando a tela é girada.
public class Event<T> {

    private T content;

    public Event(T content) {
        this.content = content;
    }

    // Retorna null se o valor já foi usado
    public T consume() {
        T result = content;
        content = null;
        return result;
    }

}
