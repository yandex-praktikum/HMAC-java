package ru.yandex.practicum;

import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ConfigErrorTest {

    @Test
    void invalidSecret_preventsServiceStartup() throws Exception {
        Path configPath = Path.of("config.json");
        Path backupPath = Path.of("config.backup.json");

        Files.copy(configPath, backupPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        try {
            String badConfig = """
                    {
                      "hmacAlg": "HmacSHA256",
                      "secret": "@@@",
                      "listenPort": 8080,
                      "maxMsgSizeBytes": 1048576
                    }
                    """;
            Files.writeString(configPath, badConfig, StandardCharsets.UTF_8);

            StringWriter sw = new StringWriter();
            PrintWriter log = new PrintWriter(sw, true);

            ConfigStorage.ConfigHMAC config = new ConfigStorage(log).load();

            assertThrows(Exception.class, () -> new ru.yandex.practicum.service.ServiceHMAC(config));
        } finally {
            Files.deleteIfExists(configPath);
            Files.move(backupPath, configPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
