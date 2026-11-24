package com.coworkhub.business.service.impl;

import com.coworkhub.business.dto.ConsumoResponse;
import com.coworkhub.business.dto.MiembroCreateRequest;
import com.coworkhub.business.dto.MiembroResponse;
import com.coworkhub.business.dto.MiembroUpdateRequest;
import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.BusinessRules;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.MiembroService;
import com.coworkhub.business.support.MonthlyUsageCalculator;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.entity.Role;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;
import com.coworkhub.persistence.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class MiembroServiceImpl implements MiembroService {

    private final MemberRepository memberRepository;
    private final MembershipPlanRepository planRepository;
    private final UserAccountRepository userAccountRepository;
    private final BookingRepository bookingRepository;
    private final MonthlyUsageCalculator usageCalculator;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public MiembroServiceImpl(MemberRepository memberRepository, MembershipPlanRepository planRepository,
                              UserAccountRepository userAccountRepository, BookingRepository bookingRepository,
                              MonthlyUsageCalculator usageCalculator, PasswordEncoder passwordEncoder, Clock clock) {
        this.memberRepository = memberRepository;
        this.planRepository = planRepository;
        this.userAccountRepository = userAccountRepository;
        this.bookingRepository = bookingRepository;
        this.usageCalculator = usageCalculator;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    public List<MiembroResponse> listar(String nombre, MemberStatus estado) {
        String name = Optional.ofNullable(nombre).map(String::trim).filter(n -> !n.isEmpty()).orElse(null);
        return memberRepository.search(name, estado).stream().map(MiembroResponse::from).toList();
    }

    @Override
    public MiembroResponse obtener(Long id) {
        return MiembroResponse.from(find(id));
    }

    /** Crea el miembro y su cuenta (rol MEMBER) en la misma transacción. */
    @Override
    @Transactional
    public MiembroResponse registrar(MiembroCreateRequest request) {
        String document = request.documento().trim();
        String email = request.email().trim().toLowerCase();
        String username = request.usuario().trim();
        if (memberRepository.existsByDocumentNumber(document)) {
            throw new BusinessRuleException(BusinessRules.RN_11, "Ya existe un miembro con el documento " + document);
        }
        if (memberRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException(BusinessRules.RN_11, "Ya existe un miembro con el email " + email);
        }
        if (userAccountRepository.existsByUsernameIgnoreCase(username)) {
            throw new BusinessRuleException(BusinessRules.RN_11, "El usuario '" + username + "' ya existe");
        }
        MembershipPlan plan = findPlan(request.planId());
        UserAccount account = new UserAccount(username, passwordEncoder.encode(request.contrasena()), Role.MEMBER);
        Member member = new Member(document, request.nombreCompleto().trim(), email, plan, account);
        return MiembroResponse.from(memberRepository.save(member));
    }

    @Override
    @Transactional
    public MiembroResponse actualizar(Long id, MiembroUpdateRequest request) {
        Member member = find(id);
        String email = request.email().trim().toLowerCase();
        if (memberRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new BusinessRuleException(BusinessRules.RN_11, "Ya existe un miembro con el email " + email);
        }
        member.setFullName(request.nombreCompleto().trim());
        member.setEmail(email);
        member.setPlan(findPlan(request.planId()));
        return MiembroResponse.from(member);
    }

    @Override
    @Transactional
    public MiembroResponse suspender(Long id) {
        Member member = find(id);
        member.setStatus(MemberStatus.SUSPENDED);
        return MiembroResponse.from(member);
    }

    @Override
    @Transactional
    public MiembroResponse activar(Long id) {
        Member member = find(id);
        member.setStatus(MemberStatus.ACTIVE);
        return MiembroResponse.from(member);
    }

    /** RN-12: no se elimina un miembro con reservas. Su cuenta se borra por cascada. */
    @Override
    @Transactional
    public void eliminar(Long id) {
        Member member = find(id);
        if (bookingRepository.existsByMember_Id(id)) {
            throw new BusinessRuleException(BusinessRules.RN_12, "No se puede eliminar un miembro que tiene reservas");
        }
        memberRepository.delete(member);
    }

    @Override
    public ConsumoResponse consumo(Long id, YearMonth mes) {
        Member member = find(id);
        YearMonth month = mes != null ? mes : YearMonth.now(clock);
        long includedMinutes = member.getPlan().getIncludedHoursPerMonth() * 60L;
        long usedMinutes = usageCalculator.usedMinutes(id, month);
        long remainingMinutes = Math.max(0, includedMinutes - usedMinutes);
        long overageMinutes = Math.max(0, usedMinutes - includedMinutes);
        return new ConsumoResponse(id, month.toString(),
                BigDecimal.valueOf(member.getPlan().getIncludedHoursPerMonth()).setScale(2),
                MonthlyUsageCalculator.toHours(usedMinutes),
                MonthlyUsageCalculator.toHours(remainingMinutes),
                MonthlyUsageCalculator.toHours(overageMinutes));
    }

    private Member find(Long id) {
        return memberRepository.findWithDetailsById(id).orElseThrow(() -> new ResourceNotFoundException("El miembro", id));
    }

    private MembershipPlan findPlan(Long id) {
        return planRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("El plan", id));
    }
}
