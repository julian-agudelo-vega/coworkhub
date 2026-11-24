package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.Role;

/** RF-11: JWT que vence en 60 min. */
public record TokenResponse(String token, String tipo, long expiraEnSegundos, String usuario, Role rol,
                            Long miembroId) {
}
