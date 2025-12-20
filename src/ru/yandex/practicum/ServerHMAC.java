package ru.yandex.practicum;

import com.sun.net.httpserver.HttpServer;
import ru.yandex.practicum.controller.HanderSignHMAC;
import ru.yandex.practicum.controller.HanderVerifyHMAC;
import ru.yandex.practicum.service.ServiceHMAC;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.Writer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public class ServerHMAC {

    private final ConfigStorage.ConfigHMAC config;
    private final PrintWriter log;

    public ServerHMAC(ConfigStorage.ConfigHMAC config, PrintWriter log) {
        this.config = config;
        this.log = log;
    }

    public static void main(String[] args) {
        try (FileOutputStream fos = new FileOutputStream("log.txt");
             Writer writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
             PrintWriter log = new PrintWriter(writer, true)) {

            ConfigStorage.ConfigHMAC config = new ConfigStorage(log).load();
            new ServerHMAC(config, log).run();

        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
        }
    }

    public void run() throws IOException, NoSuchAlgorithmException, InvalidKeyException {
        HttpServer httpServer = HttpServer.create();
        ServiceHMAC service = new ServiceHMAC(config);

        httpServer.bind(new InetSocketAddress(config.getListenPort()), 0);
        httpServer.createContext("/sign", new HanderSignHMAC(service, config, log));
        httpServer.createContext("/verify", new HanderVerifyHMAC(service, config, log));
        httpServer.start();

        log.println("HMAC Server Started");
    }
}
