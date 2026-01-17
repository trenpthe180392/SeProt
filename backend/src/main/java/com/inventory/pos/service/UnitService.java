package com.inventory.pos.service;

import com.inventory.pos.dto.UnitDTO;
import com.inventory.pos.entity.Unit;
import com.inventory.pos.exception.ResourceNotFoundException;
import com.inventory.pos.repository.UnitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UnitService {
    @Autowired
    private UnitRepository unitRepository;

    public UnitDTO createUnit(UnitDTO unitDTO) {
        Unit unit = new Unit(unitDTO.getName());
        unit = unitRepository.save(unit);
        return toDTO(unit);
    }

    public UnitDTO getUnit(Long id) {
        Unit unit = unitRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Unit not found with id: " + id));
        return toDTO(unit);
    }

    public List<UnitDTO> getAllUnits() {
        return unitRepository.findAll().stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    private UnitDTO toDTO(Unit unit) {
        return new UnitDTO(unit.getId(), unit.getName());
    }

    public Unit getUnitEntity(Long id) {
        return unitRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Unit not found with id: " + id));
    }
}
