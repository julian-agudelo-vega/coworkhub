package com.coworkhub.business.service;

import com.coworkhub.business.dto.ConsumoResponse;
import com.coworkhub.business.dto.MiembroCreateRequest;
import com.coworkhub.business.dto.MiembroResponse;
import com.coworkhub.business.dto.MiembroUpdateRequest;
import com.coworkhub.persistence.entity.MemberStatus;

import java.time.YearMonth;
import java.util.List;

public interface MiembroService {

    List<MiembroResponse> listar(String nombre, MemberStatus estado);

    MiembroResponse obtener(Long id);

    MiembroResponse registrar(MiembroCreateRequest request);

    MiembroResponse actualizar(Long id, MiembroUpdateRequest request);

    MiembroResponse suspender(Long id);

    MiembroResponse activar(Long id);

    void eliminar(Long id);

    /** RF-10. Si mes es null se usa el mes actual. */
    ConsumoResponse consumo(Long id, YearMonth mes);
}
