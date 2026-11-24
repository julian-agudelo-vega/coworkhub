package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;

public record MiembroResponse(Long id, String documento, String nombreCompleto, String email, MemberStatus estado,
                              Long planId, String planNombre, String usuario) {

    public static MiembroResponse from(Member member) {
        String username = member.getUserAccount() != null ? member.getUserAccount().getUsername() : null;
        return new MiembroResponse(member.getId(), member.getDocumentNumber(), member.getFullName(),
                member.getEmail(), member.getStatus(), member.getPlan().getId(), member.getPlan().getName(), username);
    }
}
