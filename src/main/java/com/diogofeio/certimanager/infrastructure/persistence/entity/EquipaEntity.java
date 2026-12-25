package com.diogofeio.certimanager.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "equipa")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class EquipaEntity {
    @Id
    private UUID id;

    @Column(length = 120, nullable = false)
    private String designacao;

    @Column(name = "codigo_acesso", length = 6, nullable = false, unique = true)
    private String codigoAcesso;
}
