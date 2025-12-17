package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

public class RotateSecret {

    private static final String CONFIG_FILE = "config.json";

    public static void main(String[] args) {
        try {
            rotate();
            System.out.println("{\"ok\":true}");
        } catch (Exception e) {
            System.err.println("{\"error\":\"config_error\"}");
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private static void rotate() throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        JsonObject oldConfig;
        try (Reader r = new InputStreamReader(
                new FileInputStream(CONFIG_FILE),
                StandardCharsets.UTF_8
        )) {
            oldConfig = gson.fromJson(r, JsonObject.class);
        }

        if (oldConfig == null) {
            throw new IllegalStateException("config is empty");
        }

        byte[] secretBytes = new byte[32];
        new SecureRandom().nextBytes(secretBytes);
        String newSecret = Base64.getEncoder().encodeToString(secretBytes);

        JsonObject newConfig = new JsonObject();
        newConfig.addProperty("hmacAlg", oldConfig.get("hmacAlg").getAsString());
        newConfig.addProperty("secret", newSecret);
        newConfig.addProperty("listenPort", oldConfig.get("listenPort").getAsInt());
        newConfig.addProperty("maxMsgSizeBytes", oldConfig.get("maxMsgSizeBytes").getAsInt());

        try (Writer w = new OutputStreamWriter(
                new FileOutputStream(CONFIG_FILE),
                StandardCharsets.UTF_8
        )) {
            gson.toJson(newConfig, w);
        }
    }
}
