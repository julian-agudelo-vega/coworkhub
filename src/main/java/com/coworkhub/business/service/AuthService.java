package com.coworkhub.business.service;

import com.coworkhub.business.dto.PerfilResponse;

public interface AuthService {

    /** RF-14 */
    PerfilResponse perfil(String username);
}
