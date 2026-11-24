package com.coworkhub.business.service;

import com.coworkhub.business.dto.ServicioAdicionalRequest;
import com.coworkhub.business.dto.ServicioAdicionalResponse;

import java.util.List;

public interface ServicioAdicionalService {

    List<ServicioAdicionalResponse> listar();

    ServicioAdicionalResponse obtener(Long id);

    ServicioAdicionalResponse crear(ServicioAdicionalRequest request);

    ServicioAdicionalResponse actualizar(Long id, ServicioAdicionalRequest request);

    void eliminar(Long id);
}
