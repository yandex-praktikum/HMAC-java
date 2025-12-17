package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class ConfigStorage {

    private static final String CONFIG_FILE = "config.json";

    private final PrintWriter log;

    public ConfigStorage(PrintWriter log) {
        this.log = log;
    }

    ConfigHMAC load() throws IOException {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();

        try (FileInputStream fis = new FileInputStream(CONFIG_FILE); BufferedReader in = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8))) {
            ConfigHMAC configHMAC = gson.fromJson(in, new ConfigHMACTypeToken().getType());
            log.println("Loaded config from file: " + CONFIG_FILE);
            return configHMAC;
        }
    }

    public static class ConfigHMAC {
        private String hmacAlg;
        private String secret;
        private Integer maxMsgSizeBytes = 1048576;
        private Integer listenPort = 8080;

        public String getHmacAlg() {
            return hmacAlg;
        }

        public void setHmacAlg(String hmacAlg) {
            this.hmacAlg = hmacAlg;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public byte[] getSecretBytes() {
            return Base64.getDecoder().decode(secret);
        }

        public Integer getMaxMsgSizeBytes() {
            return maxMsgSizeBytes;
        }

        public void setMaxMsgSizeBytes(Integer maxMsgSizeBytes) {
            this.maxMsgSizeBytes = maxMsgSizeBytes;
        }

        public Integer getListenPort() {
            return listenPort;
        }

        public void setListenPort(Integer listenPort) {
            this.listenPort = listenPort;
        }
    }

    public static class ConfigHMACTypeToken extends TypeToken<ConfigHMAC> {
    }
}


