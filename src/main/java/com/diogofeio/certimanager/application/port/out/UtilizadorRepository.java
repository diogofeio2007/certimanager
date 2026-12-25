package com.diogofeio.certimanager.application.port.out;

import com.diogofeio.certimanager.domain.model.Utilizador;

import java.util.Optional;
import java.util.UUID;

public interface UtilizadorRepository {
    public Utilizador guardar(Utilizador utilizador);
    public Optional<Utilizador> procurarPorId(UUID idUtilizador);
    public Optional<Utilizador> procurarPorEmail(String email);
    public boolean existePorEmail(String email);
    public long contar();
}
