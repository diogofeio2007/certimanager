package com.diogofeio.certimanager.application.usecase;

import com.diogofeio.certimanager.application.port.out.EquipaRepository;
import com.diogofeio.certimanager.application.port.out.UtilizadorRepository;
import com.diogofeio.certimanager.domain.exception.NaoEncontrado;
import com.diogofeio.certimanager.domain.exception.RegraDeNegocioViolada;
import com.diogofeio.certimanager.domain.model.Equipa;
import com.diogofeio.certimanager.domain.model.Utilizador;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class AderirEquipa {
    private final UtilizadorRepository utilizadorRepository;
    private final EquipaRepository equipaRepository;

    public Utilizador executar(UUID idUtilizador, String codigoAcesso){
        if(idUtilizador == null){
            throw new RegraDeNegocioViolada("O utilizador deve conter um id!");
        }

        if(codigoAcesso == null || !codigoAcesso.matches("\\d{6}")){
            throw new RegraDeNegocioViolada("O código de acesso não é válido!");
        }

        Utilizador utilizadorFound = utilizadorRepository.procurarPorId(idUtilizador).orElseThrow(
                () -> new NaoEncontrado("Nenhum utilizador encontrado!")
        );

        Equipa equipaFound = equipaRepository.procurarPorCodigoAcesso(codigoAcesso).orElseThrow(
                () -> new NaoEncontrado("Nenhuma equipa encontrada!")
        );

        utilizadorFound.aderirEquipa(equipaFound.getIdEquipa());
        return utilizadorRepository.guardar(utilizadorFound);
    }
}
