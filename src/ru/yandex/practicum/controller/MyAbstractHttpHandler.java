package ru.yandex.practicum.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public abstract class MyAbstractHttpHandler implements HttpHandler {

    private final String method;

    public MyAbstractHttpHandler(String method) {
        this.method = method;
    }


    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals(method)) {
            sendJsonError(exchange, 405, "method_not_allowed");
            return;
        }

        String ct = exchange.getRequestHeaders().getFirst("Content-Type");
        if (ct == null || !ct.toLowerCase().startsWith("application/json")) {
            sendJsonError(exchange, 415, "unsupported_media_type");
            return;
        }

        handlePost(exchange);
    }


    protected abstract void handlePost(HttpExchange exchange) throws IOException;

    protected void sendJsonError(HttpExchange exchange, int code, String error) throws IOException {
        byte[] body = ("{\"error\":\"" + error + "\"}").getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(code, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }
}

