package com.example.apiinventario.horse.infrastructure.persistence;

import com.example.apiinventario.horse.domain.model.Horse;
import com.example.apiinventario.horse.infrastructure.persistence.entity.HorseEntity;
import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import org.springframework.stereotype.Component;

@Component
public class HorseMapper {

    HorseEntity toEntity(Horse horse, AccessUserEntity createdBy) {
        HorseEntity entity = new HorseEntity();
        entity.setId(horse.id());
        entity.setName(horse.name());
        entity.setFather(horse.father());
        entity.setMother(horse.mother());
        entity.setPreferredDistance(horse.preferredDistance());
        entity.setPreferredTrack(horse.preferredTrack());
        entity.setCoatColor(horse.coatColor());
        entity.setBirthDate(horse.birthDate());
        entity.setUnitPrice(horse.unitPrice());
        entity.setCreatedBy(createdBy);
        entity.setCreatedAt(horse.createdAt());
        return entity;
    }

    Horse toDomain(HorseEntity entity) {
        return new Horse(
                entity.getId(),
                entity.getName(),
                entity.getFather(),
                entity.getMother(),
                entity.getPreferredDistance(),
                entity.getPreferredTrack(),
                entity.getCoatColor(),
                entity.getBirthDate(),
                entity.getUnitPrice(),
                entity.getCreatedBy().getId(),
                entity.getCreatedAt()
        );
    }
}
