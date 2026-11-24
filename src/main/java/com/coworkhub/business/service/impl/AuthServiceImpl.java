package com.coworkhub.business.service.impl;

import com.coworkhub.business.dto.PerfilResponse;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.AuthService;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UserAccountRepository userAccountRepository;
    private final MemberRepository memberRepository;

    public AuthServiceImpl(UserAccountRepository userAccountRepository, MemberRepository memberRepository) {
        this.userAccountRepository = userAccountRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    public PerfilResponse perfil(String username) {
        UserAccount account = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("El usuario " + username + " no existe"));
        Long memberId = memberRepository.findByUserAccount_Username(username).map(Member::getId).orElse(null);
        return new PerfilResponse(account.getUsername(), account.getRole(), memberId);
    }
}
