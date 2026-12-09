package com.subflow.global.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

import java.net.URI;

/**
 * Google OAuth 없이 데모 계정으로 로그인하는 진입점.
 */
@Controller
@RequiredArgsConstructor
public class DemoLoginController {

    private final DemoLoginService demoLoginService;

    @PostMapping("/demo-login")
    public ResponseEntity<Void> demoLogin(HttpServletRequest request, HttpServletResponse response) {
        if (!demoLoginService.login(request, response)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create("/")).build();
    }
}
