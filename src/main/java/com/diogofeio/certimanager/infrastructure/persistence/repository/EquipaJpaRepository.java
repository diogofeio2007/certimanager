package com.diogofeio.certimanager.infrastructure.persistence.repository;

import com.diogofeio.certimanager.infrastructure.persistence.entity.EquipaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EquipaJpaRepository extends JpaRepository<EquipaEntity, UUID> {
    Optional<EquipaEntity> findByCodigoAcesso(String codigoAcesso);
    boolean existsByCodigoAcesso(String codigoAcesso);
}
