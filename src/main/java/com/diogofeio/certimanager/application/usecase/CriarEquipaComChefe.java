package com.diogofeio.certimanager.application.usecase;

import com.diogofeio.certimanager.application.port.out.EquipaRepository;
import com.diogofeio.certimanager.application.port.out.PasswordHasher;
import com.diogofeio.certimanager.application.port.out.UtilizadorRepository;
import com.diogofeio.certimanager.domain.exception.RegraDeNegocioViolada;
import com.diogofeio.certimanager.domain.model.Equipa;
import com.diogofeio.certimanager.domain.model.Utilizador;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CriarEquipaComChefe {
    private static final int MAX_TENTATIVAS = 10;
    private final EquipaRepository equipaRepository;
    private final UtilizadorRepository utilizadorRepository;
    private final PasswordHasher passwordHasher;

    public Utilizador executar(String designacaoEquipa, String nome, String email, String password ){
        Equipa equipa;
        int tentativas = 0;
        if(utilizadorRepository.contar() > 0){
            throw new RegraDeNegocioViolada("Já existem utilizadores criados!");
        }

        if (password == null || password.isBlank() || password.length() < 8){
            throw new RegraDeNegocioViolada("A password deve conter pelo menos 8 caracteres!");
        }

        do {
            if(tentativas >= MAX_TENTATIVAS){
                throw new RegraDeNegocioViolada("Número de tentativas excedidas, tente novamente!");
            }
            equipa = Equipa.criar(designacaoEquipa);
            tentativas ++;
        } while (equipaRepository.existePorCodigoAcesso(equipa.getCodigoAcesso()));

        Equipa equipaSaved = equipaRepository.guardar(equipa);
        Utilizador utilizadorSaved = utilizadorRepository.guardar(Utilizador.criarChefe(nome, email, passwordHasher.gerarHash(password), equipaSaved.getIdEquipa()));

        return utilizadorSaved;
    }
}
