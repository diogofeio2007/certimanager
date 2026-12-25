package com.diogofeio.certimanager.infrastructure.persistence.adapter;

import com.diogofeio.certimanager.application.port.out.EquipaRepository;
import com.diogofeio.certimanager.domain.model.Equipa;
import com.diogofeio.certimanager.infrastructure.persistence.entity.EquipaEntity;
import com.diogofeio.certimanager.infrastructure.persistence.mapper.EquipaMapper;
import com.diogofeio.certimanager.infrastructure.persistence.repository.EquipaJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class EquipaRepositoryAdapter implements EquipaRepository {
    private final EquipaJpaRepository equipaJpaRepository;

    @Override
    public Equipa guardar(Equipa equipa) {
        EquipaEntity equipaEntitySaved = equipaJpaRepository.save(EquipaMapper.toEntity(equipa));
        return EquipaMapper.toDomain(equipaEntitySaved);
    }

    @Override
    public Optional<Equipa> procurarPorId(UUID idEquipa) {
        Optional<EquipaEntity> equipaEntityFound = equipaJpaRepository.findById(idEquipa);
        return equipaEntityFound.map(entity -> EquipaMapper.toDomain(entity));
    }

    @Override
    public Optional<Equipa> procurarPorCodigoAcesso(String codigoAcesso) {
        Optional<EquipaEntity> equipaEntityFound = equipaJpaRepository.findByCodigoAcesso(codigoAcesso);
        return equipaEntityFound.map(entity -> EquipaMapper.toDomain(entity));
    }

    @Override
    public boolean existePorCodigoAcesso(String codigoAcesso) {
        return equipaJpaRepository.existsByCodigoAcesso(codigoAcesso);
    }
}
