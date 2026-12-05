package com.codepaw.tui;

import com.codepaw.config.ProviderConfig;
import com.codepaw.session.SessionManager;
import com.williamcallahan.tui4j.ansi.Truncate;
import com.williamcallahan.tui4j.compat.bubbletea.KeyPressMessage;
import com.williamcallahan.tui4j.compat.bubbletea.input.key.Key;
import com.williamcallahan.tui4j.compat.bubbletea.input.key.KeyType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class UserCommandTest {
    @Test
    void userMessageReceivesStreamedReplyFromLocalModel(@TempDir Path workDir) throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            exchange.getRequestBody().readAllBytes();
            byte[] body = ("data: {\"choices\":[{\"index\":0,\"delta\":{\"content\":\"Hello from local model\"},\"finish_reason\":null}]}\n\n"
                    + "data: {\"choices\":[{\"index\":0,\"delta\":{},\"finish_reason\":\"stop\"}]}\n\n"
                    + "data: [DONE]\n\n").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/event-stream");
            exchange.sendResponseHeaders(200, body.length);
            try (var output = exchange.getResponseBody()) { output.write(body); }
        });
        server.start();
        String previous = System.getProperty("user.dir");
        System.setProperty("user.dir", workDir.toString());
        try {
            var provider = new ProviderConfig();
            provider.setName("local-test");
            provider.setProtocol("openai-compat");
            provider.setBaseUrl("http://127.0.0.1:" + server.getAddress().getPort() + "/v1");
            provider.setApiKey("test");
            provider.setModel("test-model");
            var model = new CodePawModel(List.of(provider), List.of(), List.of());
            type(model, "Hello");
            model.update(new KeyPressMessage(new Key(KeyType.keyCR)));
            long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(15);
            while (System.nanoTime() < deadline && !Truncate.strip(model.view()).contains("Hello from local model")) {
                Thread.sleep(50);
                model.update(new CodePawModel.AgentEventMessage());
            }
            assertTrue(Truncate.strip(model.view()).contains("Hello from local model"), Truncate.strip(model.view()));
        } finally {
            server.stop(0);
            System.setProperty("user.dir", previous);
        }
    }

    @Test
    void userCanSwitchPermissionModeByCommand(@TempDir Path workDir) {
        String previous = System.getProperty("user.dir");
        System.setProperty("user.dir", workDir.toString());
        try {
            var provider = new ProviderConfig();
            provider.setName("test");
            provider.setProtocol("openai");
            provider.setBaseUrl("http://127.0.0.1:9/v1");
            provider.setApiKey("test");
            provider.setModel("test-model");
            var model = new CodePawModel(List.of(provider), List.of(), List.of());
            type(model, "/permission mode plan");
            model.update(new KeyPressMessage(new Key(KeyType.keyCR)));
            assertTrue(Truncate.strip(model.view()).contains("Plan mode"));
            type(model, "/permission mode default");
            model.update(new KeyPressMessage(new Key(KeyType.keyCR)));
            assertTrue(Truncate.strip(model.view()).contains("Ask to edit or run"));
            SessionManager.saveMessage(workDir.toString(), "example-session", "user", "hello from session");
            type(model, "/session list");
            model.update(new KeyPressMessage(new Key(KeyType.keyCR)));
            assertTrue(Truncate.strip(model.view()).contains("example-session"));
        } finally {
            System.setProperty("user.dir", previous);
        }
    }

    private static void type(CodePawModel model, String text) {
        for (char c : text.toCharArray()) {
            model.update(new KeyPressMessage(new Key(KeyType.KeyRunes, new char[]{c})));
        }
    }
}
