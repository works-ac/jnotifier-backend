package com.jnotifier.services.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jnotifier.exception.GenericException;
import com.jnotifier.payload.response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Client for communicating with the external captcha microservice via jnotifier-gateway.
 */
@Service
public class CaptchaGatewayClient {

    private static final Logger logger = LoggerFactory.getLogger(CaptchaGatewayClient.class);

    private static final String GENERATE_PATH = "/api/v1/captcha/generate";
    private static final String IMAGE_PATH = "/api/v1/captcha/image/{captchaId}";
    private static final String AUDIO_PATH = "/api/v1/captcha/audio/{captchaId}";
    private static final String VALIDATE_PATH = "/api/v1/captcha/validate";
    private static final String STATUS_PATH = "/api/v1/captcha/status/{captchaId}";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String gatewayBaseUrl;

    @Autowired
    public CaptchaGatewayClient(
            ObjectMapper objectMapper,
            @Value("${jnotifier.captcha.gateway.base-url:http://localhost:8080}") String gatewayBaseUrl,
            @Value("${jnotifier.captcha.gateway.connect-timeout-ms:5000}") int connectTimeoutMs,
            @Value("${jnotifier.captcha.gateway.read-timeout-ms:10000}") int readTimeoutMs) {
        this(createRestTemplate(connectTimeoutMs, readTimeoutMs), objectMapper, gatewayBaseUrl);
    }

    public CaptchaGatewayClient(RestTemplate restTemplate, ObjectMapper objectMapper, String gatewayBaseUrl) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.gatewayBaseUrl = normalizeBaseUrl(gatewayBaseUrl);
    }

    private static RestTemplate createRestTemplate(int connectTimeoutMs, int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeoutMs);
        factory.setReadTimeout(readTimeoutMs);
        return new RestTemplate(factory);
    }

    private static String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            return "http://localhost:8080";
        }
        return baseUrl.trim().replaceAll("/+$", "");
    }

    public Map<String, String> generateCaptcha() {
        String generateUrl = gatewayBaseUrl + GENERATE_PATH;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(List.of(MediaType.APPLICATION_JSON, MediaType.ALL));
            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            ResponseEntity<String> generateResponse = restTemplate.exchange(
                    generateUrl,
                    HttpMethod.GET,
                    requestEntity,
                    String.class
            );

            String responseBody = generateResponse.getBody();
            if (responseBody == null || responseBody.isBlank()) {
                throw new GenericException(ApiResponse.error("CAPTCHA_SERVICE_ERROR", "Empty response from captcha service."));
            }

            JsonNode root = objectMapper.readTree(responseBody);
            String status = root.path("status").asText("");
            if (!"success".equalsIgnoreCase(status)) {
                throw new GenericException(ApiResponse.error("CAPTCHA_SERVICE_ERROR", "Failed to generate captcha."));
            }

            String captchaId = extractCaptchaId(root);
            if (captchaId.isBlank()) {
                throw new GenericException(ApiResponse.error("CAPTCHA_SERVICE_ERROR", "Captcha ID missing in captcha service response."));
            }

            byte[] imageBytes = fetchCaptchaImage(captchaId);
            String base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);

            Map<String, String> result = new HashMap<>();
            result.put("captchaId", captchaId);
            result.put("captchaImage", base64Image);
            return result;
        } catch (GenericException ex) {
            throw ex;
        } catch (JsonProcessingException ex) {
            logger.error("Failed to parse captcha generate response from gateway {}", generateUrl, ex);
            throw new GenericException(ApiResponse.error("CAPTCHA_SERVICE_ERROR", "Invalid response from captcha service."));
        } catch (RestClientException ex) {
            logger.error("Error calling captcha generate endpoint via gateway {}", generateUrl, ex);
            throw new GenericException(ApiResponse.error("CAPTCHA_SERVICE_UNAVAILABLE", "Unable to generate captcha right now. Please try again later."));
        }
    }

    private byte[] fetchCaptchaImage(String captchaId) {
        String imageUrl = UriComponentsBuilder.fromHttpUrl(gatewayBaseUrl + IMAGE_PATH)
                .buildAndExpand(captchaId)
                .toUriString();

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.IMAGE_PNG, MediaType.APPLICATION_OCTET_STREAM, MediaType.ALL));
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<byte[]> imageResponse = restTemplate.exchange(
                imageUrl,
                HttpMethod.GET,
                requestEntity,
                byte[].class
        );

        byte[] imageBytes = imageResponse.getBody();
        if (imageBytes == null || imageBytes.length == 0) {
            throw new GenericException(ApiResponse.error("CAPTCHA_SERVICE_ERROR", "Captcha image could not be retrieved."));
        }
        return imageBytes;
    }

    public byte[] getCaptchaAudio(String captchaId) {
        if (captchaId == null || captchaId.trim().isEmpty()) {
            throw new GenericException(ApiResponse.error("INVALID_CAPTCHA", "Captcha ID is required."));
        }

        String audioUrl = UriComponentsBuilder.fromHttpUrl(gatewayBaseUrl + AUDIO_PATH)
                .buildAndExpand(captchaId.trim())
                .toUriString();

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(List.of(MediaType.parseMediaType("audio/mpeg"), MediaType.APPLICATION_OCTET_STREAM, MediaType.ALL));
            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            ResponseEntity<byte[]> audioResponse = restTemplate.exchange(
                    audioUrl,
                    HttpMethod.GET,
                    requestEntity,
                    byte[].class
            );

            byte[] audioBytes = audioResponse.getBody();
            if (audioBytes == null || audioBytes.length == 0) {
                throw new GenericException(ApiResponse.error("CAPTCHA_SERVICE_ERROR", "Captcha audio could not be retrieved."));
            }
            return audioBytes;
        } catch (HttpClientErrorException ex) {
            logger.warn("Captcha audio request rejected for captchaId {} with status {}", captchaId, ex.getStatusCode());
            throw new GenericException(ApiResponse.error("INVALID_CAPTCHA", "Captcha is invalid or expired."));
        } catch (RestClientException ex) {
            logger.error("Error calling captcha audio endpoint via gateway {}", audioUrl, ex);
            throw new GenericException(ApiResponse.error("CAPTCHA_SERVICE_UNAVAILABLE", "Unable to retrieve captcha audio right now. Please try again later."));
        }
    }

    public boolean validateCaptcha(String captchaId, String captcha) {
        if (captchaId == null || captchaId.trim().isEmpty() || captcha == null || captcha.trim().isEmpty()) {
            return false;
        }

        String trimmedCaptcha = captcha.trim();
        if (trimmedCaptcha.length() > 8) {
            return false;
        }

        String validateUrl = gatewayBaseUrl + VALIDATE_PATH;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));

            Map<String, String> payload = new HashMap<>();
            payload.put("captchaId", captchaId.trim());
            payload.put("captcha", trimmedCaptcha);

            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    validateUrl,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                return false;
            }

            JsonNode root = objectMapper.readTree(response.getBody());
            return "success".equalsIgnoreCase(root.path("status").asText(""));
        } catch (HttpClientErrorException ex) {
            logger.debug("Captcha validation rejected by gateway captcha service for captchaId {}: {}", captchaId, ex.getResponseBodyAsString());
            return false;
        } catch (JsonProcessingException ex) {
            logger.error("Failed to parse captcha validate response from gateway {}", validateUrl, ex);
            throw new GenericException(ApiResponse.error("CAPTCHA_SERVICE_ERROR", "Invalid response from captcha service."));
        } catch (RestClientException ex) {
            logger.error("Error calling captcha validate endpoint via gateway {}", validateUrl, ex);
            throw new GenericException(ApiResponse.error("CAPTCHA_SERVICE_UNAVAILABLE", "Unable to validate captcha right now. Please try again later."));
        }
    }

    public boolean getCaptchaStatus(String captchaId) {
        if (captchaId == null || captchaId.trim().isEmpty()) {
            return false;
        }

        String statusUrl = UriComponentsBuilder.fromHttpUrl(gatewayBaseUrl + STATUS_PATH)
                .buildAndExpand(captchaId.trim())
                .toUriString();

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(statusUrl, String.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                return false;
            }
            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("details").path("details").path("verified").asBoolean(false);
        } catch (HttpClientErrorException ex) {
            return false;
        } catch (JsonProcessingException ex) {
            logger.error("Failed to parse captcha status response from gateway {}", statusUrl, ex);
            throw new GenericException(ApiResponse.error("CAPTCHA_SERVICE_ERROR", "Invalid response from captcha service."));
        } catch (RestClientException ex) {
            logger.error("Error calling captcha status endpoint via gateway {}", statusUrl, ex);
            throw new GenericException(ApiResponse.error("CAPTCHA_SERVICE_UNAVAILABLE", "Unable to check captcha status right now. Please try again later."));
        }
    }

    private String extractCaptchaId(JsonNode root) {
        JsonNode nestedId = root.path("details").path("details").path("captchaId");
        if (!nestedId.isMissingNode() && !nestedId.isNull()) {
            return nestedId.asText("").trim();
        }
        JsonNode detailsId = root.path("details").path("captchaId");
        if (!detailsId.isMissingNode() && !detailsId.isNull()) {
            return detailsId.asText("").trim();
        }
        return root.path("captchaId").asText("").trim();
    }
}
