package ru.attestation.securitydemo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import ru.attestation.securitydemo.api.DemoController;
import ru.attestation.securitydemo.api.HomeController;
import ru.attestation.securitydemo.service.UserSearchService;

@SpringBootTest
class SecurityDemoApplicationTests {

    @Autowired
    private DemoController demoController;

    @Autowired
    private HomeController homeController;

    @Autowired
    private UserSearchService userSearchService;

    @Test
    void indexLinksEveryPublicRouteForDastCrawling() {
        assertThat(homeController.index())
                .contains("/api/hello")
                .contains("/api/users?name=Alice")
                .contains("/api/files?name=public.txt")
                .contains("/api/hash?value=test");
    }

    @Test
    void helloEndpointReturnsExpectedMessage() {
        assertThat(demoController.hello())
                .containsEntry("message", "Secure Pipeline Demo");
    }

    @Test
    void sqlInjectionPayloadIsHandledAsPlainText() throws Exception {
        assertThat(userSearchService.findByName("' OR '1'='1")).isEmpty();
    }

    @Test
    void allowedFileCanBeRead() throws Exception {
        assertThat(demoController.file("public.txt"))
                .contains("разрешённый демонстрационный файл");
    }

    @Test
    void pathTraversalIsRejected() {
        assertThatThrownBy(() -> demoController.file("../pom.xml"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("400 BAD_REQUEST");
    }

    @Test
    void hashEndpointUsesSha256() throws Exception {
        Map<String, String> result = demoController.hash("test");
        assertThat(result.get("hash"))
                .isEqualTo("9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08");
    }
}
