package ru.yandex.practicum.service;

import ru.yandex.practicum.ConfigStorage;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class ServiceHMAC {

    private final Mac mac;
    private final ConfigStorage.ConfigHMAC config;

    public ServiceHMAC(ConfigStorage.ConfigHMAC config) throws NoSuchAlgorithmException, InvalidKeyException {
        this.config = config;
        this.mac = Mac.getInstance(config.getHmacAlg());
        this.mac.init(new SecretKeySpec(config.getSecretBytes(), config.getHmacAlg()));
    }

    public byte[] sign(byte[] msg) {
        if (msg == null || msg.length == 0) {
            throw new IllegalArgumentException("msg cannot be null or empty");
        }
        if (msg.length > config.getMaxMsgSizeBytes()) {
            throw new IllegalArgumentException("too large");
        }
        return mac.doFinal(msg);
    }

    public boolean verify(byte[] msg, byte[] signature) {
        if (msg == null || signature == null) {
            return false;
        }
        if (msg.length > config.getMaxMsgSizeBytes()) {
            return false;
        }
        byte[] sig = mac.doFinal(msg);
        return MessageDigest.isEqual(sig, signature);
    }
}

