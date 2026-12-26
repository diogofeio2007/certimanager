package com.diogofeio.certimanager.infrastructure.config;

import com.diogofeio.certimanager.application.port.out.UtilizadorRepository;
import com.diogofeio.certimanager.application.usecase.CriarEquipaComChefe;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@RequiredArgsConstructor
public class DadosIniciais implements ApplicationRunner {
    private final CriarEquipaComChefe criarEquipaComChefe;
    private final UtilizadorRepository utilizadorRepository;
    private final TransactionTemplate transactionTemplate;

    @Value("${certimanager.inicial.equipa.designacao}")
    private String designacaoEquipa;

    @Value("${certimanager.inicial.chefe.nome}")
    private String nomeChefe;

    @Value("${certimanager.inicial.chefe.email}")
    private String emailChefe;

    @Value("${certimanager.inicial.chefe.password}")
    private String passwordChefe;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (utilizadorRepository.contar() > 0){
            return;
        }

        if(designacaoEquipa == null || designacaoEquipa.isBlank()){
            throw new IllegalStateException("A variável EQUIPA_INICIAL_DESIGNACAO não está configurada!");
        }

        if(nomeChefe == null || nomeChefe.isBlank()){
            throw new IllegalStateException("A variável CHEFE_INICIAL_NOME não está configurada!");
        }

        if(emailChefe == null || emailChefe.isBlank()){
            throw new IllegalStateException("A variável CHEFE_INICIAL_EMAIL não está configurada!");
        }

        if(passwordChefe == null || passwordChefe.isBlank()){
            throw new IllegalStateException("A variável CHEFE_INICIAL_PASSWORD não está configurada!");
        }

        transactionTemplate.executeWithoutResult(status -> {
            criarEquipaComChefe.executar(designacaoEquipa, nomeChefe, emailChefe, passwordChefe);
        });
    }
}
