package ru.yandex.practicum;

import java.util.Base64;

public class HelperBase64 {

    public static String encode(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    public static byte[] decode(String data) {
        return Base64.getUrlDecoder().decode(data);
    }
}
