package com.coworkhub.business.service.impl;

import com.coworkhub.business.dto.SalaRequest;
import com.coworkhub.business.dto.SalaResponse;
import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.BusinessRules;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.SalaService;
import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.EquipmentRepository;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SalaServiceImpl implements SalaService {

    private final RoomRepository roomRepository;
    private final LocationRepository locationRepository;
    private final EquipmentRepository equipmentRepository;
    private final BookingRepository bookingRepository;

    public SalaServiceImpl(RoomRepository roomRepository, LocationRepository locationRepository,
                           EquipmentRepository equipmentRepository, BookingRepository bookingRepository) {
        this.roomRepository = roomRepository;
        this.locationRepository = locationRepository;
        this.equipmentRepository = equipmentRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    public List<SalaResponse> listar(Long sedeId) {
        List<Room> rooms = sedeId == null
                ? roomRepository.findAllWithDetails()
                : roomRepository.findByLocation_IdOrderByIdAsc(sedeId);
        return rooms.stream().map(SalaResponse::from).toList();
    }

    @Override
    public SalaResponse obtener(Long id) {
        return SalaResponse.from(find(id));
    }

    @Override
    @Transactional
    public SalaResponse crear(SalaRequest request) {
        Location location = findLocation(request.sedeId());
        String name = request.nombre().trim();
        if (roomRepository.existsByLocation_IdAndNameIgnoreCase(location.getId(), name)) {
            throw duplicated(name);
        }
        Room room = new Room(name, request.tipo(), request.capacidad(), request.tarifaHora(), request.activa(), location);
        room.replaceEquipment(findEquipment(request.equipamientoIdsOrEmpty()));
        return SalaResponse.from(roomRepository.save(room));
    }

    @Override
    @Transactional
    public SalaResponse actualizar(Long id, SalaRequest request) {
        Room room = find(id);
        Location location = findLocation(request.sedeId());
        String name = request.nombre().trim();
        if (roomRepository.existsByLocation_IdAndNameIgnoreCaseAndIdNot(location.getId(), name, id)) {
            throw duplicated(name);
        }
        room.setName(name);
        room.setType(request.tipo());
        room.setCapacity(request.capacidad());
        room.setHourlyRate(request.tarifaHora());
        room.setActive(request.activa());
        room.setLocation(location);
        room.replaceEquipment(findEquipment(request.equipamientoIdsOrEmpty()));
        return SalaResponse.from(room);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Room room = find(id);
        if (bookingRepository.existsByRoom_Id(id)) {
            throw new BusinessRuleException(BusinessRules.RN_12, "No se puede eliminar una sala que tiene reservas");
        }
        roomRepository.delete(room);
    }

    private Room find(Long id) {
        return roomRepository.findWithDetailsById(id).orElseThrow(() -> new ResourceNotFoundException("La sala", id));
    }

    private Location findLocation(Long id) {
        return locationRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("La sede", id));
    }

    private Set<Equipment> findEquipment(Set<Long> ids) {
        if (ids.isEmpty()) {
            return Set.of();
        }
        List<Equipment> found = equipmentRepository.findAllById(ids);
        if (found.size() != ids.size()) {
            Set<Long> missing = new HashSet<>(ids);
            missing.removeAll(found.stream().map(Equipment::getId).collect(Collectors.toSet()));
            throw new ResourceNotFoundException("No existe el equipamiento con id " + missing);
        }
        return new HashSet<>(found);
    }

    private static BusinessRuleException duplicated(String name) {
        return new BusinessRuleException(BusinessRules.RN_11, "Ya existe una sala llamada '" + name + "' en esa sede");
    }
}
