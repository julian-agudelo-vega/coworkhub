package com.coworkhub.security;

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

/**
 * Reglas de "dueño del recurso" para las expresiones @PreAuthorize (RN-13).
 * Ejemplo: {@code @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST') or @ownership.isSelf(#id)")}
 */
@Component("ownership")
public class OwnershipEvaluator {

    private static final Set<String> STAFF = Set.of("ROLE_ADMIN", "ROLE_RECEPTIONIST");

    private final MemberRepository memberRepository;
    private final BookingRepository bookingRepository;

    public OwnershipEvaluator(MemberRepository memberRepository, BookingRepository bookingRepository) {
        this.memberRepository = memberRepository;
        this.bookingRepository = bookingRepository;
    }

    /** Id del miembro del usuario que inició sesión (vacío para ADMIN y RECEPTIONIST). */
    public Optional<Long> currentMemberId() {
        Optional<Authentication> auth = currentAuthentication();
        if (auth.isPresent() && auth.get().getPrincipal() instanceof Jwt jwt) {
            // Con JWT el id del miembro viaja en el token: no hace falta ir a la base.
            Object memberId = jwt.getClaims().get(JwtConfig.MEMBER_CLAIM);
            return memberId instanceof Number number ? Optional.of(number.longValue()) : Optional.empty();
        }
        return auth.flatMap(a -> memberRepository.findByUserAccount_Username(a.getName())).map(Member::getId);
    }

    public boolean isStaff() {
        return currentAuthentication()
                .map(auth -> auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).anyMatch(STAFF::contains))
                .orElse(false);
    }

    /** ¿El miembro pedido es el del usuario que inició sesión? */
    public boolean isSelf(Long memberId) {
        return memberId != null && currentMemberId().map(memberId::equals).orElse(false);
    }

    /** ¿La reserva es del usuario que inició sesión? Si no existe, deja pasar para responder 404. */
    public boolean ownsBooking(Long bookingId) {
        return bookingRepository.findMemberIdById(bookingId)
                .map(this::isSelf)
                .orElse(true);
    }

    /** Un MEMBER solo reserva a su nombre (o sin indicar miembro); el personal, a nombre de cualquiera. */
    public boolean canBookFor(Long memberId) {
        if (isStaff()) {
            return true;
        }
        return currentMemberId().isPresent() && (memberId == null || isSelf(memberId));
    }

    private static Optional<Authentication> currentAuthentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return Optional.of(auth);
    }
}
