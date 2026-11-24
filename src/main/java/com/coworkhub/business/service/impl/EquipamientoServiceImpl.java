package com.coworkhub.business.service.impl;

import com.coworkhub.business.dto.EquipamientoRequest;
import com.coworkhub.business.dto.EquipamientoResponse;
import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.BusinessRules;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.EquipamientoService;
import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.persistence.repository.EquipmentRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EquipamientoServiceImpl implements EquipamientoService {

    private final EquipmentRepository equipmentRepository;
    private final RoomRepository roomRepository;

    public EquipamientoServiceImpl(EquipmentRepository equipmentRepository, RoomRepository roomRepository) {
        this.equipmentRepository = equipmentRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    public List<EquipamientoResponse> listar() {
        return equipmentRepository.findAllByOrderByIdAsc().stream().map(EquipamientoResponse::from).toList();
    }

    @Override
    public EquipamientoResponse obtener(Long id) {
        return EquipamientoResponse.from(find(id));
    }

    @Override
    @Transactional
    public EquipamientoResponse crear(EquipamientoRequest request) {
        String name = request.nombre().trim();
        if (equipmentRepository.existsByNameIgnoreCase(name)) {
            throw duplicated(name);
        }
        return EquipamientoResponse.from(equipmentRepository.save(new Equipment(name)));
    }

    @Override
    @Transactional
    public EquipamientoResponse actualizar(Long id, EquipamientoRequest request) {
        Equipment equipment = find(id);
        String name = request.nombre().trim();
        if (equipmentRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw duplicated(name);
        }
        equipment.setName(name);
        return EquipamientoResponse.from(equipment);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Equipment equipment = find(id);
        if (roomRepository.existsByEquipment_Id(id)) {
            throw new BusinessRuleException(BusinessRules.RN_12,
                    "No se puede eliminar un equipamiento que está asignado a una sala");
        }
        equipmentRepository.delete(equipment);
    }

    private Equipment find(Long id) {
        return equipmentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("El equipamiento", id));
    }

    private static BusinessRuleException duplicated(String name) {
        return new BusinessRuleException(BusinessRules.RN_11, "Ya existe un equipamiento llamado '" + name + "'");
    }
}
