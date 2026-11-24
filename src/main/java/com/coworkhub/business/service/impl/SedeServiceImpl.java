package com.coworkhub.business.service.impl;

import com.coworkhub.business.dto.SedeRequest;
import com.coworkhub.business.dto.SedeResponse;
import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.BusinessRules;
import com.coworkhub.business.exception.InvalidRequestException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.SedeService;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SedeServiceImpl implements SedeService {

    private final LocationRepository locationRepository;
    private final RoomRepository roomRepository;

    public SedeServiceImpl(LocationRepository locationRepository, RoomRepository roomRepository) {
        this.locationRepository = locationRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    public List<SedeResponse> listar() {
        return locationRepository.findAllByOrderByIdAsc().stream().map(SedeResponse::from).toList();
    }

    @Override
    public SedeResponse obtener(Long id) {
        return SedeResponse.from(find(id));
    }

    @Override
    @Transactional
    public SedeResponse crear(SedeRequest request) {
        validateHours(request);
        Location location = new Location(request.nombre().trim(), request.ciudad().trim(), request.direccion().trim(),
                request.horaApertura(), request.horaCierre());
        return SedeResponse.from(locationRepository.save(location));
    }

    @Override
    @Transactional
    public SedeResponse actualizar(Long id, SedeRequest request) {
        validateHours(request);
        Location location = find(id);
        location.setName(request.nombre().trim());
        location.setCity(request.ciudad().trim());
        location.setAddress(request.direccion().trim());
        location.setOpeningTime(request.horaApertura());
        location.setClosingTime(request.horaCierre());
        return SedeResponse.from(location);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Location location = find(id);
        if (roomRepository.existsByLocation_Id(id)) {
            throw new BusinessRuleException(BusinessRules.RN_12, "No se puede eliminar una sede que tiene salas");
        }
        locationRepository.delete(location);
    }

    private Location find(Long id) {
        return locationRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("La sede", id));
    }

    private static void validateHours(SedeRequest request) {
        if (!request.horaCierre().isAfter(request.horaApertura())) {
            throw new InvalidRequestException("La hora de cierre debe ser posterior a la de apertura");
        }
    }
}
