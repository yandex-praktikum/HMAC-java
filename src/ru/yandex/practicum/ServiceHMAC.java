package ru.yandex.practicum;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class ServiceHMAC {

    private final Mac mac;

    public ServiceHMAC(ConfigStorage.ConfigHMAC config)
            throws NoSuchAlgorithmException, InvalidKeyException {

        mac = Mac.getInstance(config.getHmacAlg());
        mac.init(new SecretKeySpec(config.getSecretBytes(), config.getHmacAlg()));
    }

    byte[] sign(byte[] msg) {
        if (msg == null || msg.length == 0) {
            throw new IllegalArgumentException("msg cannot be null or empty");
        }
        return mac.doFinal(msg);
    }

    boolean verify(byte[] msg, byte[] signature) {
        return MessageDigest.isEqual(mac.doFinal(msg), signature);
    }
}

