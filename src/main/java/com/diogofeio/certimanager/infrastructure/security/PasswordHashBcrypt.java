package com.diogofeio.certimanager.infrastructure.security;

import com.diogofeio.certimanager.application.port.out.PasswordHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PasswordHashBcrypt implements PasswordHasher {
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    @Override
    public String gerarHash(String password) {
        return bCryptPasswordEncoder.encode(password);
    }

    @Override
    public boolean verificar(String password, String passwordHash) {
        return bCryptPasswordEncoder.matches(password, passwordHash);
    }
}
