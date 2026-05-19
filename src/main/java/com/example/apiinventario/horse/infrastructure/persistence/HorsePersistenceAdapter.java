package com.example.apiinventario.horse.infrastructure.persistence;

import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.horse.domain.model.Horse;
import com.example.apiinventario.horse.domain.port.out.HorseRepositoryPort;
import com.example.apiinventario.security.infrastructure.persistence.SpringDataAccessUserRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HorsePersistenceAdapter implements HorseRepositoryPort {

    private final SpringDataHorseRepository repository;
    private final SpringDataAccessUserRepository accessUserRepository;
    private final HorseMapper mapper;

    public HorsePersistenceAdapter(SpringDataHorseRepository repository,
                                   SpringDataAccessUserRepository accessUserRepository,
                                   HorseMapper mapper) {
        this.repository = repository;
        this.accessUserRepository = accessUserRepository;
        this.mapper = mapper;
    }

    @Override
    public Horse save(Horse horse) {
        var createdBy = accessUserRepository.findById(horse.createdByUserId())
                .orElseThrow(() -> new BusinessException("Usuario no encontrado con id " + horse.createdByUserId()));
        return mapper.toDomain(repository.save(mapper.toEntity(horse, createdBy)));
    }

    @Override
    public List<Horse> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }
}
