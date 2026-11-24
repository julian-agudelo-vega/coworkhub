package com.coworkhub.business.service;

import com.coworkhub.business.dto.LoginRequest;
import com.coworkhub.business.dto.PerfilResponse;

public interface AuthService {

    /** RF-11: valida usuario y contraseña; si son correctos devuelve el perfil para emitir el token. */
    PerfilResponse autenticar(LoginRequest request);

    /** RF-14 */
    PerfilResponse perfil(String username);
}
