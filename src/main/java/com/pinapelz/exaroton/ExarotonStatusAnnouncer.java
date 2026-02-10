package com.pinapelz.exaroton;

import com.hypixel.hytale.server.core.HytaleServer;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Polls exaroton server status and announces state changes in global chat.
 */
public class ExarotonStatusAnnouncer {

    private final ExarotonRestClient client;
    private final Map<String, String> serversByName;
    private final Consumer<ScheduledFuture<?>> taskRegistrar;
    private final Consumer<String> announcer;

    /** serverName -> lastStatusCode */
    private final Map<String, Integer> lastStatus;

    public ExarotonStatusAnnouncer(
            ExarotonRestClient client,
            Map<String, String> serversByName,
            Map<String, Integer> lastStatus,
            Consumer<ScheduledFuture<?>> taskRegistrar,
            Consumer<String> announcer
    ) {
        this.client = client;
        this.serversByName = serversByName;
        this.lastStatus = lastStatus;
        this.taskRegistrar = taskRegistrar;
        this.announcer = announcer;
    }

    public void start(int intervalMinutes) {
        ScheduledFuture<?> task = HytaleServer.SCHEDULED_EXECUTOR.scheduleWithFixedDelay(
                () -> {
                    try {
                        pollOnce();
                    } catch (Exception ignored) {
                        // Don't kill the scheduler on failure.
                    }
                },
                Math.max(1, intervalMinutes),
                Math.max(1, intervalMinutes),
                TimeUnit.MINUTES
        );
        taskRegistrar.accept((ScheduledFuture<?>) task);
    }

    private void pollOnce() {
        for (Map.Entry<String, String> entry : serversByName.entrySet()) {
            String name = entry.getKey();
            String id = entry.getValue();
            if (id == null || id.isBlank()) continue;

            CompletableFuture.runAsync(() -> {
                try {
                    ExarotonGetServerResponse resp = client.getServer(id.strip());
                    Integer code = resp != null && resp.data != null ? resp.data.status : null;
                    int newCode = code != null ? code : -1;
                    Integer old = lastStatus.get(name);

                    if (old == null) {
                        lastStatus.put(name, newCode);
                        return;
                    }

                    if (old != newCode) {
                        lastStatus.put(name, newCode);
                        ExarotonServerStatus status = ExarotonServerStatus.fromCode(newCode);
                        String msg = "[BigE] " + name + ": " + PortalMessages.forStatus(status);
                        broadcast(msg);
                    }
                } catch (Exception ignored) {
                }
            });
        }
    }

    private void broadcast(String text) {
        if (announcer != null) {
            announcer.accept(text);
        }
    }
}
