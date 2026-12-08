package com.jnotifier;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jnotifier.exception.GenericException;
import com.jnotifier.helpers.CaptchaHelper;
import com.jnotifier.services.core.CaptchaGatewayClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

public class CaptchaGatewayClientTest {

    private MockRestServiceServer mockServer;
    private CaptchaGatewayClient captchaGatewayClient;
    private CaptchaHelper captchaHelper;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(restTemplate);
        captchaGatewayClient = new CaptchaGatewayClient(restTemplate, new ObjectMapper(), "http://localhost:8080/");
        captchaHelper = new CaptchaHelper(true, captchaGatewayClient);
    }

    @Test
    void testCreateCaptchaViaGateway_fetchesIdAndPngImage() {
        String generateJson = """
                {
                  "status": "success",
                  "message": "Api operation was successful",
                  "details": {
                    "message": "Captcha generated successfully",
                    "details": {
                      "captchaUri": "/captcha/1234567890",
                      "captchaId": "1234567890"
                    }
                  },
                  "clientInfo": "127.0.0.1"
                }
                """;
        byte[] fakePng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A};

        // Note: OpenAPI doc specifies image/png content type header even for JSON metadata on /generate
        mockServer.expect(requestTo("http://localhost:8080/api/v1/captcha/generate"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(generateJson, MediaType.IMAGE_PNG));

        mockServer.expect(requestTo("http://localhost:8080/api/v1/captcha/image/1234567890"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(fakePng, MediaType.IMAGE_PNG));

        Map<String, String> result = captchaHelper.createCaptcha();

        assertThat(result).containsEntry("captchaId", "1234567890");
        assertThat(result).containsEntry("captchaImage",
                "data:image/png;base64," + Base64.getEncoder().encodeToString(fakePng));
        mockServer.verify();
    }

    @Test
    void testValidateCaptchaViaGateway_returnsTrueOnSuccess() {
        String validateJson = """
                {
                  "status": "success",
                  "message": "Api operation was successful",
                  "details": {
                    "message": "Captcha validated successfully"
                  },
                  "clientInfo": "127.0.0.1"
                }
                """;

        mockServer.expect(requestTo("http://localhost:8080/api/v1/captcha/validate"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.captchaId").value("1234567890"))
                .andExpect(jsonPath("$.captcha").value("AB12CD"))
                .andRespond(withSuccess(validateJson, MediaType.APPLICATION_JSON));

        boolean valid = captchaHelper.validateCaptcha("1234567890", "AB12CD");

        assertThat(valid).isTrue();
        mockServer.verify();
    }

    @Test
    void testValidateCaptchaViaGateway_returnsFalseOnBadRequestOrInvalidInput() {
        String badRequestJson = """
                {
                  "status": "validation",
                  "message": "Api operation has failed",
                  "details": {
                    "message": "Bad request"
                  }
                }
                """;

        mockServer.expect(requestTo("http://localhost:8080/api/v1/captcha/validate"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withBadRequest().body(badRequestJson).contentType(MediaType.APPLICATION_JSON));

        assertThat(captchaHelper.validateCaptcha("1234567890", "WRONG")).isFalse();
        // Blank or > 8 chars should fail without calling gateway
        assertThat(captchaHelper.validateCaptcha("", "AB12")).isFalse();
        assertThat(captchaHelper.validateCaptcha("1234567890", "TOOLONG123")).isFalse();

        mockServer.verify();
    }

    @Test
    void testValidateCaptchaViaGateway_throwsGenericExceptionOnServerError() {
        mockServer.expect(requestTo("http://localhost:8080/api/v1/captcha/validate"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());

        assertThatThrownBy(() -> captchaHelper.validateCaptcha("1234567890", "AB12CD"))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("Unable to validate captcha right now");

        mockServer.verify();
    }

    @Test
    void testGetCaptchaAudioAndStatusViaGateway() {
        byte[] fakeMp3 = "ID3-audio".getBytes(StandardCharsets.UTF_8);
        String statusJson = """
                {
                  "status": "success",
                  "message": "Api operation was successful",
                  "details": {
                    "message": "Captcha verified successfully",
                    "details": {
                      "verified": true
                    }
                  }
                }
                """;

        mockServer.expect(requestTo("http://localhost:8080/api/v1/captcha/audio/1234567890"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(fakeMp3, MediaType.parseMediaType("audio/mpeg")));

        mockServer.expect(requestTo("http://localhost:8080/api/v1/captcha/status/1234567890"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(statusJson, MediaType.APPLICATION_JSON));

        byte[] audio = captchaHelper.getCaptchaAudio("1234567890");
        boolean verified = captchaHelper.getCaptchaStatus("1234567890");

        assertThat(audio).isEqualTo(fakeMp3);
        assertThat(verified).isTrue();
        mockServer.verify();
    }
}
