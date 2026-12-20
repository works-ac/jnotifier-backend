package com.jnotifier.helpers;

import com.jnotifier.exception.GenericException;
import com.jnotifier.payload.response.ApiResponse;
import com.jnotifier.services.core.CaptchaGatewayClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CaptchaHelper {
    private static final Map<String, String> captchaStore = new ConcurrentHashMap<>();

    @Value("${jnotifier.captcha.gateway.enabled:false}")
    private boolean gatewayEnabled;

    @Autowired(required = false)
    private CaptchaGatewayClient captchaGatewayClient;

    public CaptchaHelper() {
    }

    public CaptchaHelper(boolean gatewayEnabled, CaptchaGatewayClient captchaGatewayClient) {
        this.gatewayEnabled = gatewayEnabled;
        this.captchaGatewayClient = captchaGatewayClient;
    }

    private String generateRandomText() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        Random rnd = new Random();

        while (sb.length() < 6) {
            int index = (int) (rnd.nextFloat() * chars.length());
            sb.append(chars.charAt(index));
        }

        return sb.toString();
    }

    public Map<String, String> createCaptcha() {
        if (isGatewayActive()) {
            return captchaGatewayClient.generateCaptcha();
        }

        String captchaId = UUID.randomUUID().toString();
        String captchaCode = generateRandomText();
        String captchaImageBase64 = generateLocalCaptchaImage(captchaCode);

        generateCaptcha(captchaId, captchaCode);

        Map<String, String> response = new HashMap<>();
        response.put("captchaId", captchaId);
        response.put("captchaImage", captchaImageBase64);
        return response;
    }

    public byte[] getCaptchaAudio(String captchaId) {
        if (!isGatewayActive()) {
            throw new GenericException(ApiResponse.error("UNSUPPORTED_OPERATION", "Audio captcha requires external captcha gateway."));
        }
        return captchaGatewayClient.getCaptchaAudio(captchaId);
    }

    public boolean getCaptchaStatus(String captchaId) {
        if (isGatewayActive()) {
            return captchaGatewayClient.getCaptchaStatus(captchaId);
        }
        return captchaId != null && captchaStore.containsKey(captchaId);
    }

    public void generateCaptcha(String id) {
        captchaStore.put(id, generateRandomText());
    }

    public void generateCaptcha(String id, String captchaCode) {
        captchaStore.put(id, captchaCode);
    }

    public boolean validateCaptcha(String id, String captcha) {
        if (isGatewayActive()) {
            return captchaGatewayClient.validateCaptcha(id, captcha);
        }

        if (id == null || captcha == null) {
            return false;
        }

        String storedCaptcha = captchaStore.get(id);
        if (storedCaptcha == null) {
            return false;
        }

        return storedCaptcha.equals(captcha);
    }

    public void clearCaptcha(String id) {
        if (id != null) {
            captchaStore.remove(id);
        }
    }

    private boolean isGatewayActive() {
        return gatewayEnabled && captchaGatewayClient != null;
    }

    private String generateLocalCaptchaImage(String captchaCode) {
        try {
            int width = 147;
            int height = 60;
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();

            g2d.setColor(Color.darkGray);
            g2d.fillRect(0, 0, width, height);

            Random rnd = new Random();
            g2d.setColor(Color.LIGHT_GRAY);
            for (int i = 0; i < 25; i++) {
                g2d.drawLine(rnd.nextInt(width), rnd.nextInt(height), rnd.nextInt(width), rnd.nextInt(height));
            }

            g2d.setColor(new Color(203, 213, 225));
            g2d.setFont(new Font("Arial", Font.BOLD, 32));
            g2d.drawString(captchaCode, 12, 35);

            g2d.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            byte[] bytes = baos.toByteArray();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            throw new RuntimeException("Error generating captcha image", e);
        }
    }
}
