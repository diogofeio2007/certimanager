package com.diogofeio.certimanager.infrastructure.persistence.entity;

import com.diogofeio.certimanager.domain.model.Perfil;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "utilizador")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class UtilizadorEntity {
    @Id
    private UUID id;

    @Column(length = 120, nullable = false)
    private String nome;

    @Column(length = 254, nullable = false, unique = true)
    private String email;

    @Column(length = 100, nullable = false)
    private String passwordHash;

    @Column(length = 20, nullable = false)
    @Enumerated(EnumType.STRING)
    private Perfil perfil;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "equipa_id", nullable = false)
    private EquipaEntity equipaEntity;
}
