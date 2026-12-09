package com.subflow.global.auth;

import com.subflow.global.init.DemoDataSeeder;
import com.subflow.global.security.AuthProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 데모 계정으로 세션 인증을 만든다.
 * {@code subflow.auth.demo-login-enabled}가 꺼져 있으면 404로 응답한다.
 */
@Service
@RequiredArgsConstructor
public class DemoLoginService {

    private final AuthProperties authProperties;
    private final DemoDataSeeder demoDataSeeder;
    private final SecurityContextRepository securityContextRepository;

    public boolean login(HttpServletRequest request, HttpServletResponse response) {
        if (!authProperties.demoLoginEnabled()) {
            return false;
        }

        if (request.getSession(false) == null) {
            request.getSession(true);
        } else {
            request.changeSessionId();
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(
                CurrentUserProvider.LOCAL_OWNER,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_DEMO"))));
        SecurityContextHolder.setContext(context);
        try {
            demoDataSeeder.ensureDemoData();
            securityContextRepository.saveContext(context, request, response);
            return true;
        } catch (RuntimeException e) {
            SecurityContextHolder.clearContext();
            throw e;
        }
    }
}
