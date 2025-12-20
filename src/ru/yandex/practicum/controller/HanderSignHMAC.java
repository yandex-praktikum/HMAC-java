package ru.yandex.practicum.controller;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.ConfigStorage;
import ru.yandex.practicum.HelperBase64;
import ru.yandex.practicum.dto.SignRequest;
import ru.yandex.practicum.dto.SignResponse;
import ru.yandex.practicum.service.ServiceHMAC;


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

            if (request == null || request.getMsg() == null || request.getMsg().isBlank()) {
                sendJsonError(exchange, 400, "invalid_msg");
                return;
            }

            byte[] msgBytes = request.getMsg().getBytes(StandardCharsets.UTF_8);
            if (msgBytes.length > config.getMaxMsgSizeBytes()) {
                sendJsonError(exchange, 413, "payload_too_large");
                return;
            }

            byte[] sign = service.sign(msgBytes);

            SignResponse response = new SignResponse();
            response.setSignature(HelperBase64.encode(sign));

            log.printf(
                    "sign: msgLen=%d, sigLen=%d%n",
                    request.getMsg() != null ? request.getMsg().length() : 0,
                    response.getSignature() != null ? response.getSignature().length() : 0
            );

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
}
