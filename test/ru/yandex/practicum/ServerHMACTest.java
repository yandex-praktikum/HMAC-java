package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.controller.HanderSignHMAC;
import ru.yandex.practicum.controller.HanderVerifyHMAC;
import ru.yandex.practicum.service.ServiceHMAC;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ServerHMACTest {

    private static final Gson gson = new Gson();

    private static HttpServer server;
    private static String baseUrl;

    @BeforeAll
    static void startServer() throws Exception {
        ConfigStorage.ConfigHMAC config = new ConfigStorage.ConfigHMAC();
        config.setHmacAlg("HmacSHA256");
        config.setSecret("c2VjcmV0");
        config.setListenPort(0);
        config.setMaxMsgSizeBytes(1048576);

        StringWriter sw = new StringWriter();
        PrintWriter log = new PrintWriter(sw, true);

        server = HttpServer.create(new InetSocketAddress(0), 0);
        int port = server.getAddress().getPort();
        baseUrl = "http://localhost:" + port;

        ServiceHMAC service = new ServiceHMAC(config);

        server.createContext("/sign", new HanderSignHMAC(service, config, log));
        server.createContext("/verify", new HanderVerifyHMAC(service, config, log));

        server.start();
    }

    @AfterAll
    static void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void signAndVerify_success() throws Exception {
        JsonObject signResp = post("/sign", "{\"msg\":\"hello\"}");

        assertTrue(signResp.has("signature"));
        String signature = signResp.get("signature").getAsString();
        assertFalse(signature.isBlank());

        JsonObject verifyResp = post("/verify",
                "{\"msg\":\"hello\",\"signature\":\"" + signature + "\"}");

        assertTrue(verifyResp.get("ok").getAsBoolean());
    }

    @Test
    void verify_wrongSignature_returnsFalse() throws Exception {
        JsonObject resp = post("/verify",
                "{\"msg\":\"hello\",\"signature\":\"AAAA\"}");

        assertFalse(resp.get("ok").getAsBoolean());
    }

    private static JsonObject post(String path, String body) throws Exception {
        URI uri = URI.create(baseUrl + path);
        URL url = uri.toURL();

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }

        try (Scanner sc = new Scanner(conn.getInputStream(), StandardCharsets.UTF_8)) {
            String resp = sc.useDelimiter("\\A").next();
            return gson.fromJson(resp, JsonObject.class);
        }
    }
}

