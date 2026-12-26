package com.diogofeio.certimanager.infrastructure.config;

import com.diogofeio.certimanager.application.port.out.EquipaRepository;
import com.diogofeio.certimanager.application.port.out.PasswordHasher;
import com.diogofeio.certimanager.application.port.out.UtilizadorRepository;
import com.diogofeio.certimanager.application.usecase.CriarEquipaComChefe;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CasosDeUsoConfig {
    @Bean
    public CriarEquipaComChefe criarEquipaComChefe(EquipaRepository equipaRepository, UtilizadorRepository utilizadorRepository, PasswordHasher passwordHasher){
        return new CriarEquipaComChefe(equipaRepository, utilizadorRepository, passwordHasher);
    }
}
