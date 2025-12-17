package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class HanderVerifyHMAC extends MyAbstractHttpHandler {

    private final ServiceHMAC service;
    private final ConfigStorage.ConfigHMAC config;
    private final PrintWriter log;

    public HanderVerifyHMAC(ServiceHMAC service, ConfigStorage.ConfigHMAC config, PrintWriter log) {
        super("POST");
        this.service = service;
        this.config = config;
        this.log = log;
    }

    @Override
    public void handlePost(HttpExchange exchange) throws IOException {
        try {
            InputStream requestBody = exchange.getRequestBody();
            OutputStream responseBody = exchange.getResponseBody();

            Gson gson = new GsonBuilder()
                    .setPrettyPrinting()
                    .create();

            VerifyRequest request = gson.fromJson(
                    new InputStreamReader(requestBody, StandardCharsets.UTF_8),
                    VerifyRequest.class
            );

            if (request == null || request.msg == null || request.msg.isBlank()) {
                sendJsonError(exchange, 400, "invalid_msg");
                return;
            }
            if (request.signature == null || request.signature.isBlank()) {
                sendJsonError(exchange, 400, "invalid_signature_format");
                return;
            }

            byte[] msgBytes = request.msg.getBytes(StandardCharsets.UTF_8);
            if (msgBytes.length > config.getMaxMsgSizeBytes()) {
                sendJsonError(exchange, 413, "payload_too_large");
                return;
            }

            byte[] sigBytes;
            try {
                sigBytes = HelperBase64.decode(request.signature);
            } catch (IllegalArgumentException e) {
                sendJsonError(exchange, 400, "invalid_signature_format");
                return;
            }

            boolean ok = service.verify(msgBytes, sigBytes);

            VerifyResponse response = new VerifyResponse();
            response.ok = ok;

            log.println(String.format("verified %s signed %s, result %b", request.msg, request.signature, ok));

            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, 0);

            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(responseBody, StandardCharsets.UTF_8))) {
                gson.toJson(response, writer);
            }
        } catch (JsonSyntaxException e) {
            sendJsonError(exchange, 400, "invalid_json");
            e.printStackTrace(log);
        } catch (Exception e) {
            sendJsonError(exchange, 500, "internal");
            e.printStackTrace(log);
        } finally {
            exchange.getResponseBody().close();
        }
    }

    public static class VerifyRequest {
        public String msg;
        public String signature;
    }

    public static class VerifyResponse {
        public boolean ok;
    }
}

