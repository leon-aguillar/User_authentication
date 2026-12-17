package com.leonaguillar.userauth.ui.home;

final class CpfMask {

    private CpfMask() {
    }

    // 52998224725 vira ***.982.247-**
    static String apply(String cpf) {
        return "***." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-**";
    }

}
