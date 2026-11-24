package com.coworkhub.business.service.impl;

import com.coworkhub.business.dto.ServicioAdicionalRequest;
import com.coworkhub.business.dto.ServicioAdicionalResponse;
import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.BusinessRules;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.ServicioAdicionalService;
import com.coworkhub.persistence.entity.AdditionalService;
import com.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.coworkhub.persistence.repository.BookingItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ServicioAdicionalServiceImpl implements ServicioAdicionalService {

    private final AdditionalServiceRepository serviceRepository;
    private final BookingItemRepository bookingItemRepository;

    public ServicioAdicionalServiceImpl(AdditionalServiceRepository serviceRepository,
                                        BookingItemRepository bookingItemRepository) {
        this.serviceRepository = serviceRepository;
        this.bookingItemRepository = bookingItemRepository;
    }

    @Override
    public List<ServicioAdicionalResponse> listar() {
        return serviceRepository.findAllByOrderByIdAsc().stream().map(ServicioAdicionalResponse::from).toList();
    }

    @Override
    public ServicioAdicionalResponse obtener(Long id) {
        return ServicioAdicionalResponse.from(find(id));
    }

    @Override
    @Transactional
    public ServicioAdicionalResponse crear(ServicioAdicionalRequest request) {
        String name = request.nombre().trim();
        if (serviceRepository.existsByNameIgnoreCase(name)) {
            throw duplicated(name);
        }
        return ServicioAdicionalResponse.from(serviceRepository.save(new AdditionalService(name, request.precioUnitario())));
    }

    /** Cambiar el precio no afecta a las reservas existentes: guardan appliedUnitPrice (RN-07). */
    @Override
    @Transactional
    public ServicioAdicionalResponse actualizar(Long id, ServicioAdicionalRequest request) {
        AdditionalService service = find(id);
        String name = request.nombre().trim();
        if (serviceRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw duplicated(name);
        }
        service.setName(name);
        service.setUnitPrice(request.precioUnitario());
        return ServicioAdicionalResponse.from(service);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        AdditionalService service = find(id);
        if (bookingItemRepository.existsByService_Id(id)) {
            throw new BusinessRuleException(BusinessRules.RN_12,
                    "No se puede eliminar un servicio que se usó en reservas");
        }
        serviceRepository.delete(service);
    }

    private AdditionalService find(Long id) {
        return serviceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("El servicio adicional", id));
    }

    private static BusinessRuleException duplicated(String name) {
        return new BusinessRuleException(BusinessRules.RN_11, "Ya existe un servicio llamado '" + name + "'");
    }
}
