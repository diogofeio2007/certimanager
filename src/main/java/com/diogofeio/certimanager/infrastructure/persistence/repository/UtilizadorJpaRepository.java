package com.diogofeio.certimanager.infrastructure.persistence.repository;

import com.diogofeio.certimanager.infrastructure.persistence.entity.UtilizadorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UtilizadorJpaRepository extends JpaRepository<UtilizadorEntity, UUID> {
    Optional<UtilizadorEntity> findByEmail(String email);
    boolean existsByEmail(String email);
}
