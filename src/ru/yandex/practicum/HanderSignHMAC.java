package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class HanderSignHMAC extends MyAbstractHttpHandler {

    private final ServiceHMAC service;
    private final ConfigStorage.ConfigHMAC config;
    private final PrintWriter log;

    public HanderSignHMAC(ServiceHMAC service, ConfigStorage.ConfigHMAC config, PrintWriter log) {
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

            SignRequest request = gson.fromJson(
                    new InputStreamReader(requestBody, StandardCharsets.UTF_8),
                    SignRequest.class
            );

            if (request == null || request.msg == null || request.msg.isBlank()) {
                sendJsonError(exchange, 400, "invalid_msg");
                return;
            }

            byte[] msgBytes = request.msg.getBytes(StandardCharsets.UTF_8);
            if (msgBytes.length > config.getMaxMsgSizeBytes()) {
                sendJsonError(exchange, 413, "payload_too_large");
                return;
            }

            byte[] sign = service.sign(msgBytes);

            SignResponse response = new SignResponse();
            response.signature = HelperBase64.encode(sign);

            log.println(String.format("signed %s, result %s", request.msg, response.signature));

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

    public static class SignRequest {
        public String msg;
    }

    public static class SignResponse {
        public String signature;
    }
}

