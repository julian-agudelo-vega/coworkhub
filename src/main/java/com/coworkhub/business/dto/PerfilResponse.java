package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.Role;

/** RF-14: datos del usuario que inició sesión. miembroId es null para ADMIN y RECEPTIONIST. */
public record PerfilResponse(String usuario, Role rol, Long miembroId) {
}
