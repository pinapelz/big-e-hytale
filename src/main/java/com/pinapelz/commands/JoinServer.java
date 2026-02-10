package com.pinapelz.commands;

import com.pinapelz.exaroton.ExarotonGetServerResponse;
import com.pinapelz.exaroton.ExarotonListServersResponse;
import com.pinapelz.exaroton.ExarotonRestClient;
import com.pinapelz.exaroton.ExarotonServerStatus;
import com.pinapelz.exaroton.PortalMessages;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.util.Config;
import com.pinapelz.config.ExarotonConfig;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class JoinServer extends AbstractCommand {
    Config<ExarotonConfig> exarotonConfig;
    private final RequiredArg<String> serverName;

    public JoinServer(String name, String description, Config<ExarotonConfig> exarotonConfig) {
        super(name, description);
        this.exarotonConfig = exarotonConfig;
        this.serverName = withRequiredArg("serverName", "The nickname of the server to add", ArgTypes.STRING);
    }

    @Nullable
    @Override
    protected CompletableFuture<Void> execute(@Nonnull CommandContext context) {
        if (!(context.sender() instanceof Player)) {
            context.sendMessage(Message.raw("Only players can use this command."));
            return CompletableFuture.completedFuture(null);
        }

        String name = serverName.get(context);
        if (!exarotonConfig.get().servers.containsKey(name)) {
            context.sendMessage(Message.raw("No server with that name exists!"));
            return CompletableFuture.completedFuture(null);
        }

        ExarotonRestClient client = new ExarotonRestClient(exarotonConfig.get().apiKey);
        String serverId = exarotonConfig.get().servers.get(name);
        if (serverId == null) {
            context.sendMessage(Message.raw("Server ID missing for '" + name + "'."));
            return CompletableFuture.completedFuture(null);
        }
        final String serverIdStripped = serverId.strip();

        System.out.println("Attempting to join server with ID " + serverIdStripped);

        try {
            ExarotonListServersResponse listResponse = client.listServers();
            List<com.pinapelz.exaroton.ExarotonServerDto> servers = listResponse != null ? listResponse.data : null;
            boolean exists = servers != null && servers.stream().anyMatch(s -> serverIdStripped.equals(s.id));
            if (!exists) {
                context.sendMessage(Message.raw("Server ID '" + serverIdStripped + "' not found in your Exaroton account."));
                return CompletableFuture.completedFuture(null);
            }
        } catch (Exception e) {
            context.sendMessage(Message.raw("Failed to fetch server list from Exaroton."));
            return CompletableFuture.completedFuture(null);
        }

        ExarotonGetServerResponse serverResponse;
        try {
            serverResponse = client.getServer(serverIdStripped);
        } catch (Exception e) {
            context.sendMessage(Message.raw("Failed to fetch server details from Exaroton."));
            return CompletableFuture.completedFuture(null);
        }

        ExarotonServerStatus status = ExarotonServerStatus.fromCode(
                serverResponse != null && serverResponse.data != null ? serverResponse.data.status : null
        );

        if (status == ExarotonServerStatus.OFFLINE) {
            // Try to start it up, then tell the player what's happening.
            try {
                client.startServer(serverIdStripped, true);
                context.sendMessage(Message.raw(PortalMessages.forStatus(ExarotonServerStatus.OFFLINE)));
            } catch (Exception e) {
                context.sendMessage(Message.raw("Couldn't start the server. Unknown error. Contact an admin."));
            }
            return CompletableFuture.completedFuture(null);
        }

        if (status == ExarotonServerStatus.STARTING
                || status == ExarotonServerStatus.LOADING
                || status == ExarotonServerStatus.RESTARTING
                || status == ExarotonServerStatus.PREPARING
                || status == ExarotonServerStatus.PENDING) {
            context.sendMessage(Message.raw(PortalMessages.forStatus(status)));
            return CompletableFuture.completedFuture(null);
        }

        if (status == ExarotonServerStatus.STOPPING || status == ExarotonServerStatus.SAVING) {
            context.sendMessage(Message.raw(PortalMessages.forStatus(status)));
            return CompletableFuture.completedFuture(null);
        }

        if (status == ExarotonServerStatus.ONLINE) {
             String serverAddress = serverResponse.data.address;
             Integer serverPort = serverResponse.data.port;
             if (serverAddress == null || serverAddress.isBlank()) {
                 context.sendMessage(Message.raw("Exaroton returned no address for server '" + name + "'."));
                 return CompletableFuture.completedFuture(null);
             }
             if (serverPort == null || serverPort <= 0) {
                 context.sendMessage(Message.raw("Exaroton returned no port for server '" + name + "'. Try again in a moment."));
                 return CompletableFuture.completedFuture(null);
             }
             System.out.println("Fetched server address: " + serverAddress + ", port: " + serverPort);
             int port = serverPort;

             PlayerRef playerRef = Universe.get().getPlayer(context.sender().getUuid());
             if (playerRef == null) {
                 context.sendMessage(Message.raw("Internal error: player not available."));
                 return CompletableFuture.completedFuture(null);
             }

             UUID worldUuid = playerRef.getWorldUuid();
             if (worldUuid == null) {
                 context.sendMessage(Message.raw("Internal error: world not available."));
                 return CompletableFuture.completedFuture(null);
             }

             World world = Universe.get().getWorld(worldUuid);
             if (world == null) {
                 context.sendMessage(Message.raw("Internal error: world not available."));
                 return CompletableFuture.completedFuture(null);
             }

             world.execute(() -> {
                 context.sendMessage(Message.raw("Joining server " + name + "..."));
                 System.out.println("Attempting to connect to server at " + serverAddress + ":" + port);
                 System.out.println(serverResponse.data);
                 playerRef.referToServer(serverAddress, port);
                 context.sendMessage(Message.raw("Server " + name + " joined!"));
             });
         } else {
            context.sendMessage(Message.raw(PortalMessages.forStatus(status)));
         }

         return CompletableFuture.completedFuture(null);
     }

 }
