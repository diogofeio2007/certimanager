package com.diogofeio.certimanager.infrastructure.persistence.mapper;

import com.diogofeio.certimanager.domain.model.Equipa;
import com.diogofeio.certimanager.infrastructure.persistence.entity.EquipaEntity;

public class EquipaMapper {
    public static EquipaEntity toEntity(Equipa equipa){
        return new EquipaEntity(
                equipa.getIdEquipa(),
                equipa.getDesignacao(),
                equipa.getCodigoAcesso()
        );
    }

    public static Equipa toDomain(EquipaEntity equipaEntity){
        return Equipa.reconstituir(
                equipaEntity.getId(),
                equipaEntity.getDesignacao(),
                equipaEntity.getCodigoAcesso()
        );
    }
}
