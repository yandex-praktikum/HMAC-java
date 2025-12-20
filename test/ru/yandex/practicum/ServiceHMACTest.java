package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.service.ServiceHMAC;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import static org.junit.jupiter.api.Assertions.*;

class ServiceHMACTest {

    static ConfigStorage.ConfigHMAC config;
    static ServiceHMAC service;

    @BeforeAll
    static void setup() throws NoSuchAlgorithmException, InvalidKeyException {
        config = new ConfigStorage.ConfigHMAC();
        config.setHmacAlg("HmacSHA256");
        config.setSecret("IkRvd24gdGhlIHJhYmJpdCBob2xlLiI=");
        service = new ServiceHMAC(config);
    }

    @Test
    void sign_matchesReferenceImplementation() throws Exception {
        byte[] msg = "Hello, Practicum!".getBytes(StandardCharsets.UTF_8);

        byte[] actual = service.sign(msg);
        String actualB64Url = HelperBase64.encode(actual);

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(config.getSecretBytes(), "HmacSHA256"));
        byte[] expected = mac.doFinal(msg);
        String expectedB64Url = HelperBase64.encode(expected);

        assertEquals(expectedB64Url, actualB64Url);
        assertFalse(actualB64Url.contains("="));
        assertFalse(actualB64Url.contains("+"));
        assertFalse(actualB64Url.contains("/"));
    }

    @Test
    void verify_trueForValidSignature() {
        byte[] msg = "Hello, Practicum!".getBytes(StandardCharsets.UTF_8);
        byte[] sig = service.sign(msg);

        assertTrue(service.verify(msg, sig));
    }

    @Test
    void verify_falseForModifiedMessage() {
        byte[] msg = "Hello, Practicum!".getBytes(StandardCharsets.UTF_8);
        byte[] other = "Hello, Practicum!!".getBytes(StandardCharsets.UTF_8);
        byte[] sig = service.sign(msg);

        assertFalse(service.verify(other, sig));
    }

    @Test
    void verify_falseForModifiedSignature() {
        byte[] msg = "Hello, Practicum!".getBytes(StandardCharsets.UTF_8);
        byte[] sig = service.sign(msg);
        sig[0] ^= 0x01;

        assertFalse(service.verify(msg, sig));
    }

    @Test
    void sign_throwsOnEmptyMsg() {
        byte[] msg = new byte[0];
        assertThrows(IllegalArgumentException.class, () -> service.sign(msg));
    }

    @Test
    void sign_throwsOnNullMsg() {
        assertThrows(IllegalArgumentException.class, () -> service.sign(null));
    }

    @Test
    void sign_throwsOnTooLargeMsg() {
        int max = config.getMaxMsgSizeBytes();
        byte[] msg = new byte[max + 1];
        assertThrows(IllegalArgumentException.class, () -> service.sign(msg));
    }
}
