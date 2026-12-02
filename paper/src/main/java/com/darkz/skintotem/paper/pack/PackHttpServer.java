package com.darkz.skintotem.paper.pack;

import com.darkz.skintotem.paper.VdsSkinTotemPlugin;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;

/**
 * Мини-HTTP-сервер на JDK, который раздаёт собранный zip-ресурспак.
 * Позволяет не держать отдельный файлохостинг: плагин отдаёт файл сам.
 */
public final class PackHttpServer {

    public static final String PATH = "/skintotem-pack.zip";

    private final VdsSkinTotemPlugin plugin;
    private HttpServer server;
    private ExecutorService executor;

    public PackHttpServer(VdsSkinTotemPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean start() {
        stop();
        String bind = this.plugin.settings().packBind;
        int port = this.plugin.settings().packPort;
        try {
            this.server = HttpServer.create(new InetSocketAddress(bind, port), 0);
            this.executor = Executors.newFixedThreadPool(2, runnable -> {
                Thread thread = new Thread(runnable, "VDS-SkinTotem-Pack");
                thread.setDaemon(true);
                return thread;
            });
            this.server.setExecutor(this.executor);
            this.server.createContext("/", this::handle);
            this.server.start();
            this.plugin.getLogger().info("[VDS]Skin Totem: ресурспак раздаётся на " + bind + ":" + port + PATH);
            return true;
        } catch (IOException exception) {
            this.plugin.getLogger().log(Level.SEVERE,
                "[VDS]Skin Totem: не удалось запустить HTTP-сервер на " + bind + ":" + port
                    + " (порт занят или запрещён). Укажите ресурспак вручную в config.yml -> resource-pack.url", exception);
            stop();
            return false;
        } catch (Throwable throwable) {
            this.plugin.getLogger().log(Level.SEVERE,
                "[VDS]Skin Totem: HTTP-сервер недоступен в этой среде. Укажите ресурспак вручную в config.yml -> resource-pack.url",
                throwable);
            stop();
            return false;
        }
    }

    public void stop() {
        if (this.server != null) {
            try {
                this.server.stop(0);
            } catch (RuntimeException ignored) {
                // сервер уже остановлен
            }
            this.server = null;
        }
        if (this.executor != null) {
            this.executor.shutdownNow();
            this.executor = null;
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            if (!PATH.equals(path) && !PATH.equals(path + "/")) {
                byte[] info = ("[VDS]Skin Totem: resource pack is served at " + PATH).getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
                exchange.sendResponseHeaders(200, info.length);
                try (OutputStream body = exchange.getResponseBody()) {
                    body.write(info);
                }
                return;
            }

            Path zip = this.plugin.packBuilder().zipPath();
            if (zip == null || !Files.isRegularFile(zip)) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            byte[] data = Files.readAllBytes(zip);
            exchange.getResponseHeaders().set("Content-Type", "application/zip");
            exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"skintotem-pack.zip\"");
            exchange.getResponseHeaders().set("Cache-Control", "no-cache");
            exchange.sendResponseHeaders(200, data.length);
            try (OutputStream body = exchange.getResponseBody()) {
                body.write(data);
            }
        } finally {
            exchange.close();
        }
    }
}
