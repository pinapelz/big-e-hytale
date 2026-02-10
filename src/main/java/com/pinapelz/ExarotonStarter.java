package com.pinapelz;

import com.pinapelz.exaroton.ExarotonGetServerResponse;
import com.pinapelz.exaroton.ExarotonRestClient;
import com.pinapelz.exaroton.ExarotonStatusAnnouncer;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.util.Config;
import com.pinapelz.commands.*;
import com.pinapelz.config.ExarotonConfig;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public class ExarotonStarter extends JavaPlugin {

    public static Config<ExarotonConfig> exarotonConfig;
    public static final Map<String, Boolean> serverStatus = new HashMap<>();
    public static final Map<String, Integer> serverStatusCode = new HashMap<>();

    private ExarotonRestClient client;
    private ExarotonStatusAnnouncer announcer;

    public ExarotonStarter(@Nonnull JavaPluginInit init) {
        super(init);
        exarotonConfig = withConfig("TRWDiscordConfig", ExarotonConfig.CODEC);
    }

    public void refreshServerStatus() {
        for (Map.Entry<String, String> entry : exarotonConfig.get().servers.entrySet()) {
            String serverName = entry.getKey();
            String serverId = entry.getValue();

            try {
                ExarotonGetServerResponse response = client.getServer(serverId);
                boolean isOnline = response != null && response.data != null && response.data.isOnline();
                serverStatus.put(serverName, isOnline);
            } catch (Exception e) {
                getLogger().at(Level.SEVERE)
                        .log("Failed to refresh status for server " + serverName, e);
            }
        }
    }

    @Override
    public void setup() {
        exarotonConfig.save();
        client = new ExarotonRestClient(exarotonConfig.get().apiKey);
        refreshServerStatus();

        announcer = new ExarotonStatusAnnouncer(
                client,
                exarotonConfig.get().servers,
                serverStatusCode,
                task -> getTaskRegistry().registerTask((ScheduledFuture<Void>) task),
                msg -> {
                    try {
                        Universe.get().sendMessage(Message.raw(msg));
                    } catch (Exception e) {
                        getLogger().at(Level.WARNING).log("Failed to broadcast portal message", e);
                    }
                }
        );
        getCommandRegistry().registerCommand(
                new AddServer("exa-addserver", "Add a server to be tracked by Big E", exarotonConfig));
        getCommandRegistry().registerCommand(
                new RemoveServer("exa-removeserver", "Remove a server from being tracked by Big E", exarotonConfig));
        getCommandRegistry().registerCommand(
                new JoinServer("exa-joinserver", "Join a server", exarotonConfig));
    }

    @Override
    protected void start() {
        int interval = exarotonConfig.get().checkIntervalMinutes;
        if (announcer != null) {
            announcer.start(interval);
        }
        ScheduledFuture<Void> task =
                (ScheduledFuture<Void>) HytaleServer.SCHEDULED_EXECUTOR.scheduleWithFixedDelay(
                        () -> {
                            try {
                                refreshServerStatus();
                                getLogger().at(Level.INFO).log("Exaroton status refreshed");
                            } catch (Exception e) {
                                getLogger().at(Level.SEVERE).log("Scheduled refresh failed", e);
                            }
                        },
                        interval,
                        interval,
                        TimeUnit.MINUTES
                );
        getTaskRegistry().registerTask(task);
    }
}
