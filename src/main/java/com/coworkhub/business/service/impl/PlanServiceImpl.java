package com.coworkhub.business.service.impl;

import com.coworkhub.business.dto.PlanRequest;
import com.coworkhub.business.dto.PlanResponse;
import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.BusinessRules;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.PlanService;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PlanServiceImpl implements PlanService {

    private final MembershipPlanRepository planRepository;
    private final MemberRepository memberRepository;

    public PlanServiceImpl(MembershipPlanRepository planRepository, MemberRepository memberRepository) {
        this.planRepository = planRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    public List<PlanResponse> listar() {
        return planRepository.findAllByOrderByIdAsc().stream().map(PlanResponse::from).toList();
    }

    @Override
    public PlanResponse obtener(Long id) {
        return PlanResponse.from(find(id));
    }

    @Override
    @Transactional
    public PlanResponse crear(PlanRequest request) {
        String name = request.nombre().trim();
        if (planRepository.existsByNameIgnoreCase(name)) {
            throw duplicated(name);
        }
        MembershipPlan plan = new MembershipPlan(name, request.horasIncluidasMes(), request.descuentoExcedente(),
                request.maxReservasActivas());
        return PlanResponse.from(planRepository.save(plan));
    }

    @Override
    @Transactional
    public PlanResponse actualizar(Long id, PlanRequest request) {
        MembershipPlan plan = find(id);
        String name = request.nombre().trim();
        if (planRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw duplicated(name);
        }
        plan.setName(name);
        plan.setIncludedHoursPerMonth(request.horasIncluidasMes());
        plan.setOverageDiscount(request.descuentoExcedente());
        plan.setMaxActiveBookings(request.maxReservasActivas());
        return PlanResponse.from(plan);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        MembershipPlan plan = find(id);
        if (memberRepository.existsByPlan_Id(id)) {
            throw new BusinessRuleException(BusinessRules.RN_12, "No se puede eliminar un plan que tiene miembros");
        }
        planRepository.delete(plan);
    }

    private MembershipPlan find(Long id) {
        return planRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("El plan", id));
    }

    private static BusinessRuleException duplicated(String name) {
        return new BusinessRuleException(BusinessRules.RN_11, "Ya existe un plan llamado '" + name + "'");
    }
}
