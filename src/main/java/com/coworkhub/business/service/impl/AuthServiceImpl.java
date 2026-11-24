package com.coworkhub.business.service.impl;

import com.coworkhub.business.dto.LoginRequest;
import com.coworkhub.business.dto.PerfilResponse;
import com.coworkhub.business.exception.InvalidCredentialsException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.AuthService;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UserAccountRepository userAccountRepository;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserAccountRepository userAccountRepository, MemberRepository memberRepository,
                           PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public PerfilResponse autenticar(LoginRequest request) {
        UserAccount account = userAccountRepository.findByUsername(request.usuario().trim())
                .filter(found -> passwordEncoder.matches(request.contrasena(), found.getPassword()))
                .orElseThrow(InvalidCredentialsException::new);
        return perfil(account.getUsername());
    }

    @Override
    public PerfilResponse perfil(String username) {
        UserAccount account = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("El usuario " + username + " no existe"));
        Long memberId = memberRepository.findByUserAccount_Username(username).map(Member::getId).orElse(null);
        return new PerfilResponse(account.getUsername(), account.getRole(), memberId);
    }
}
