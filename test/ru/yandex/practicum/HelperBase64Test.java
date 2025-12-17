package ru.yandex.practicum;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HelperBase64Test {

    @Test
    void encodeAndDecode_returnsOriginalData() {
        byte[] data = "hello".getBytes();
        String enc = HelperBase64.encode(data);
        byte[] dec = HelperBase64.decode(enc);
        assertArrayEquals(data, dec);
    }

    @Test
    void invalid_throws() {
        assertThrows(IllegalArgumentException.class, () -> HelperBase64.decode("@@@"));
    }
}
