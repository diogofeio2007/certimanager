package com.diogofeio.certimanager.application.port.out;

import com.diogofeio.certimanager.domain.model.Equipa;

import java.util.Optional;
import java.util.UUID;

public interface EquipaRepository {
    public Equipa guardar(Equipa equipa);
    public Optional<Equipa> procurarPorId(UUID idEquipa);
    public Optional<Equipa> procurarPorCodigoAcesso(String codigoAcesso);
    public boolean existePorCodigoAcesso(String codigoAcesso);
}
