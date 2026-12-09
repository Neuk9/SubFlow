package com.subflow.global.auth;

import com.subflow.subscription.repository.SubscriptionRepository;
import com.subflow.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * demo-login 플래그가 켜진 oauth 모드에서 Google 없이 데모 계정으로 로그인되는지 확인한다.
 */
@SpringBootTest(properties = {
        "subflow.auth.mode=oauth",
        "subflow.auth.demo-login-enabled=true",
        "subflow.security.allowed-origins[0]=https://subflow.stda.app",
        "subflow.security.audit-hash-pepper=test-pepper",
        "spring.security.oauth2.client.registration.google.client-id=test-client-id",
        "spring.security.oauth2.client.registration.google.client-secret=test-client-secret",
        "spring.security.oauth2.client.registration.google.scope=email,profile"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DemoLoginIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Test
    @DisplayName("플래그가 켜지면 로그인 페이지에 데모 로그인 버튼이 보인다")
    void loginPageShowsDemoLogin() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("데모로 로그인")));
    }

    @Test
    @DisplayName("데모 로그인은 세션 인증과 샘플 구독을 만들고 대시보드로 이동한다")
    void demoLoginCreatesSessionAndSampleData() throws Exception {
        MvcResult result = mockMvc.perform(post("/demo-login").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertThat(session).isNotNull();
        SecurityContext context = (SecurityContext) session.getAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        assertThat(context).isNotNull();
        assertThat(context.getAuthentication().getName()).isEqualTo(CurrentUserProvider.LOCAL_OWNER);

        assertThat(userRepository.findByEmail(CurrentUserProvider.LOCAL_OWNER)).isPresent();
        assertThat(subscriptionRepository.findAllByOwnerEmailOrderByNextBillingDateAsc(
                CurrentUserProvider.LOCAL_OWNER))
                .hasSizeGreaterThanOrEqualTo(3);
    }

    @Test
    @DisplayName("데모 로그인을 반복해도 샘플 데이터가 중복 생성되지 않는다")
    void demoLoginIsIdempotent() throws Exception {
        mockMvc.perform(post("/demo-login").with(csrf())).andExpect(status().is3xxRedirection());
        int firstCount = subscriptionRepository
                .findAllByOwnerEmailOrderByNextBillingDateAsc(CurrentUserProvider.LOCAL_OWNER).size();

        mockMvc.perform(post("/demo-login").with(csrf())).andExpect(status().is3xxRedirection());

        assertThat(subscriptionRepository
                .findAllByOwnerEmailOrderByNextBillingDateAsc(CurrentUserProvider.LOCAL_OWNER))
                .hasSize(firstCount);
    }
}
