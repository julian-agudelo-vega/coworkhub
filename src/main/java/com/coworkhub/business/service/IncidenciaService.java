package com.coworkhub.business.service;

import com.coworkhub.business.dto.IncidenciaRequest;
import com.coworkhub.business.dto.IncidenciaResponse;
import com.coworkhub.business.dto.IncidenciaResumenResponse;

import java.util.List;

public interface IncidenciaService {

    IncidenciaResponse reportar(Long reservaId, IncidenciaRequest request);

    List<IncidenciaResponse> listarPorSala(Long salaId);

    IncidenciaResumenResponse resumenPorSala(Long salaId);
}
