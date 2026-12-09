package com.subflow.global.page;

import com.subflow.global.auth.CurrentUserProvider;
import com.subflow.global.init.DemoDataSeeder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 데모 계정의 내역 가져오기 예시 CSV가 실제로 노출되고 가져오기 흐름에서 동작하는지 확인한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DemoImportSampleTest {

    private static final String SAMPLE_PATH = "static/samples/subflow-import-sample.csv";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DemoDataSeeder demoDataSeeder;

    @BeforeEach
    void seedDemoData() {
        demoDataSeeder.ensureDemoData();
    }

    @Test
    @DisplayName("데모 계정은 내역 가져오기에서 예시 CSV를 내려받을 수 있다")
    void demoAccountSeesSampleDownload() throws Exception {
        mockMvc.perform(get("/").with(demoUser()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("예시 CSV 다운로드")))
                .andExpect(content().string(containsString("/samples/subflow-import-sample.csv")));
    }

    @Test
    @DisplayName("일반 계정에는 예시 CSV 링크가 보이지 않는다")
    void normalAccountDoesNotSeeSampleDownload() throws Exception {
        mockMvc.perform(get("/").with(user("normal@example.com")
                        .authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("예시 CSV 다운로드"))));
    }

    @Test
    @DisplayName("예시 CSV를 내려받을 수 있다")
    void sampleCsvIsDownloadable() throws Exception {
        byte[] expected = new ClassPathResource(SAMPLE_PATH).getContentAsByteArray();

        byte[] actual = mockMvc.perform(get("/samples/subflow-import-sample.csv").with(demoUser()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(actual).isEqualTo(expected);
    }

    @Test
    @DisplayName("예시 CSV는 미리보기에서 기존 구독 매칭과 신규 후보를 만든다")
    void sampleCsvWorksWithPreview() throws Exception {
        byte[] sample = new ClassPathResource(SAMPLE_PATH).getContentAsByteArray();

        mockMvc.perform(multipart("/api/imports/preview")
                        .file(new MockMultipartFile("file", "subflow-import-sample.csv", "text/csv", sample))
                        .with(demoUser())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.needsMapping").value(false))
                .andExpect(jsonPath("$.rowCount").value(5))
                .andExpect(jsonPath("$.rows[0].matchType").value("AUTO"))
                .andExpect(jsonPath("$.rows[0].matchedServiceName").value("넷플릭스 프리미엄"))
                .andExpect(jsonPath("$.candidates[0].suggestedName").value("Disney+"))
                .andExpect(jsonPath("$.oneOffCount").value(0));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor demoUser() {
        return user(CurrentUserProvider.LOCAL_OWNER)
                .authorities(new SimpleGrantedAuthority("ROLE_DEMO"));
    }
}
