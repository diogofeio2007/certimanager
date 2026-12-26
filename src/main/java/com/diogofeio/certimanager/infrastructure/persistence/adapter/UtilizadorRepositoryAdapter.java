package com.diogofeio.certimanager.infrastructure.persistence.adapter;

import com.diogofeio.certimanager.application.port.out.UtilizadorRepository;
import com.diogofeio.certimanager.domain.model.Utilizador;
import com.diogofeio.certimanager.infrastructure.persistence.entity.EquipaEntity;
import com.diogofeio.certimanager.infrastructure.persistence.entity.UtilizadorEntity;
import com.diogofeio.certimanager.infrastructure.persistence.mapper.UtilizadorMapper;
import com.diogofeio.certimanager.infrastructure.persistence.repository.EquipaJpaRepository;
import com.diogofeio.certimanager.infrastructure.persistence.repository.UtilizadorJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class UtilizadorRepositoryAdapter implements UtilizadorRepository {
    private final UtilizadorJpaRepository utilizadorJpaRepository;
    private final EquipaJpaRepository equipaJpaRepository;

    @Override
    @Transactional
    public Utilizador guardar(Utilizador utilizador) {
        UUID idEquipa = utilizador.getIdEquipa();
        EquipaEntity equipaEntityFound = idEquipa == null ? null : equipaJpaRepository.getReferenceById(idEquipa);
        UtilizadorEntity utilizadorEntitySaved = utilizadorJpaRepository.save(UtilizadorMapper.toEntity(utilizador, equipaEntityFound));
        return UtilizadorMapper.toDomain(utilizadorEntitySaved);
    }

    @Override
    public Optional<Utilizador> procurarPorId(UUID idUtilizador) {
        Optional<UtilizadorEntity> utilizadorEntityFound = utilizadorJpaRepository.findById(idUtilizador);
        return utilizadorEntityFound.map(entity -> UtilizadorMapper.toDomain(entity));
    }

    @Override
    public Optional<Utilizador> procurarPorEmail(String email) {
        Optional<UtilizadorEntity> utilizadorEntityFound = utilizadorJpaRepository.findByEmail(email);
        return utilizadorEntityFound.map(entity -> UtilizadorMapper.toDomain(entity));
    }

    @Override
    public boolean existePorEmail(String email) {
        return utilizadorJpaRepository.existsByEmail(email);
    }

    @Override
    public long contar() {
        return utilizadorJpaRepository.count();
    }
}
