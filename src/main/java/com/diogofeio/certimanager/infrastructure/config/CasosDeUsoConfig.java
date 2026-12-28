package com.diogofeio.certimanager.infrastructure.config;

import com.diogofeio.certimanager.application.port.out.EquipaRepository;
import com.diogofeio.certimanager.application.port.out.PasswordHasher;
import com.diogofeio.certimanager.application.port.out.UtilizadorRepository;
import com.diogofeio.certimanager.application.usecase.AderirEquipa;
import com.diogofeio.certimanager.application.usecase.CriarEquipaComChefe;
import com.diogofeio.certimanager.application.usecase.RegistarFuncionario;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CasosDeUsoConfig {
    @Bean
    public CriarEquipaComChefe criarEquipaComChefe(EquipaRepository equipaRepository, UtilizadorRepository utilizadorRepository, PasswordHasher passwordHasher){
        return new CriarEquipaComChefe(equipaRepository, utilizadorRepository, passwordHasher);
    }

    @Bean
    public RegistarFuncionario registarFuncionario(UtilizadorRepository utilizadorRepository, PasswordHasher passwordHasher){
        return new RegistarFuncionario(utilizadorRepository, passwordHasher);
    }

    @Bean
    public AderirEquipa aderirEquipa(UtilizadorRepository utilizadorRepository, EquipaRepository equipaRepository){
        return new AderirEquipa(utilizadorRepository, equipaRepository);
    }
}
