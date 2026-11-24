package com.coworkhub.security;

import com.coworkhub.business.dto.PerfilResponse;
import com.coworkhub.business.dto.TokenResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Emite los JWT (RF-11). Usa el reloj real del sistema (@Qualifier("systemClock")) y no el reloj
 * de negocio: aunque la aplicación esté en modo demo, el token vence 60 min después de emitido.
 */
@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final Clock clock;
    private final long expirationMinutes;
    private final String issuer;

    public TokenService(JwtEncoder jwtEncoder,
                        @Qualifier("systemClock") Clock clock,
                        @Value("${app.jwt.expiration-minutes}") long expirationMinutes,
                        @Value("${app.jwt.issuer}") String issuer) {
        this.jwtEncoder = jwtEncoder;
        this.clock = clock;
        this.expirationMinutes = expirationMinutes;
        this.issuer = issuer;
    }

    public TokenResponse generate(PerfilResponse perfil) {
        Instant now = clock.instant();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(now)
                .expiresAt(now.plus(expirationMinutes, ChronoUnit.MINUTES))
                .subject(perfil.usuario())
                .claim(JwtConfig.ROLE_CLAIM, perfil.rol().name());
        if (perfil.miembroId() != null) {
            claims.claim(JwtConfig.MEMBER_CLAIM, perfil.miembroId());
        }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
        return new TokenResponse(token, "Bearer", expirationMinutes * 60, perfil.usuario(), perfil.rol(),
                perfil.miembroId());
    }
}
