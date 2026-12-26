package com.diogofeio.certimanager.infrastructure.persistence.mapper;

import com.diogofeio.certimanager.domain.model.Utilizador;
import com.diogofeio.certimanager.infrastructure.persistence.entity.EquipaEntity;
import com.diogofeio.certimanager.infrastructure.persistence.entity.UtilizadorEntity;

public class UtilizadorMapper {
    public static UtilizadorEntity toEntity(Utilizador utilizador, EquipaEntity equipaEntity){
        return new UtilizadorEntity(
                utilizador.getIdUtilizador(),
                utilizador.getNome(),
                utilizador.getEmail(),
                utilizador.getPasswordHash(),
                utilizador.getPerfil(),
                utilizador.getIdEquipa() == null ? null : equipaEntity
        );
    }

    public static Utilizador toDomain(UtilizadorEntity utilizadorEntity){
        EquipaEntity equipaEntity = utilizadorEntity.getEquipaEntity();
        return Utilizador.reconstituir(
                utilizadorEntity.getId(),
                utilizadorEntity.getNome(),
                utilizadorEntity.getEmail(),
                utilizadorEntity.getPasswordHash(),
                utilizadorEntity.getPerfil(),
                equipaEntity == null ? null : equipaEntity.getId()
        );
    }
}
