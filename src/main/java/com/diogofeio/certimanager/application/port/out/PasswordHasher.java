package com.diogofeio.certimanager.application.port.out;

public interface PasswordHasher {
    public String gerarHash(String password);
    public boolean verificar(String password, String passwordHash);
}
