package com.diogofeio.certimanager.application.usecase;

import com.diogofeio.certimanager.application.port.out.PasswordHasher;
import com.diogofeio.certimanager.application.port.out.UtilizadorRepository;
import com.diogofeio.certimanager.domain.exception.RegraDeNegocioViolada;
import com.diogofeio.certimanager.domain.model.Utilizador;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class RegistarFuncionario {
    private final UtilizadorRepository utilizadorRepository;
    private final PasswordHasher passwordHasher;

    public Utilizador executar(String nome, String email, String password){
        if (password == null || password.isBlank() || password.length() < 8){
            throw new RegraDeNegocioViolada("A password deve conter pelo menos 8 caracteres!");
        }

        Utilizador utilizadorCreated = Utilizador.criarFuncionario(nome, email, passwordHasher.gerarHash(password));

        if(utilizadorRepository.existePorEmail(utilizadorCreated.getEmail())){
            throw new RegraDeNegocioViolada("O email já existe!");
        }

        return utilizadorRepository.guardar(utilizadorCreated);
    }
}
