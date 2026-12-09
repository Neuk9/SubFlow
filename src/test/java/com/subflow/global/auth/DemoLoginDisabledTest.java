package com.subflow.global.auth;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * demo-login 플래그가 꺼져 있으면 버튼이 숨겨지고 엔드포인트도 404로 닫힌다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DemoLoginDisabledTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("플래그가 꺼져 있으면 로그인 페이지에 데모 로그인 버튼이 없다")
    void loginPageHidesDemoLogin() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("데모로 로그인"))));
    }

    @Test
    @DisplayName("플래그가 꺼져 있으면 데모 로그인 요청은 404다")
    void demoLoginReturnsNotFoundWhenDisabled() throws Exception {
        mockMvc.perform(post("/demo-login").with(csrf()))
                .andExpect(status().isNotFound());
    }
}
