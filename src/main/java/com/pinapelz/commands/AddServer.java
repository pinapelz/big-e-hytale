package com.pinapelz.commands;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.util.Config;
import com.pinapelz.config.ExarotonConfig;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class AddServer extends AbstractCommand {

    Config<ExarotonConfig> exarotonConfig;
    private final RequiredArg<String> serverName;
    private final RequiredArg<String> exaServerId;

    public AddServer(String name, String description, Config<ExarotonConfig> exarotonConfig) {
        super(name, description);
        this.exarotonConfig = exarotonConfig;
        this.serverName = withRequiredArg("serverName", "The nickname of the server to add", ArgTypes.STRING);
        this.exaServerId = withRequiredArg("exaServerId", "The Exaroton server ID of this server", ArgTypes.STRING);
    }

    @Nullable
    @Override
    protected CompletableFuture<Void> execute(@Nonnull CommandContext context) {
        PlayerRef playerRef = Universe.get().getPlayer(context.sender().getUuid());
        if (playerRef == null) {
            return CompletableFuture.completedFuture(null);
        }

        UUID worldUuid = playerRef.getWorldUuid();
        if (worldUuid == null) {
            return CompletableFuture.completedFuture(null);
        }

        World world = Universe.get().getWorld(worldUuid);
        if (world == null) {
            return CompletableFuture.completedFuture(null);
        }

        world.execute(() -> {
            context.sendMessage(Message.raw("Adding server..."));
            String name = serverName.get(context);
            String id = exaServerId.get(context);

            if (exarotonConfig.get().servers.containsKey(name)) {
                context.sendMessage(Message.raw("A server with that name already exists!"));
                return;
            }

            // Some config decoders may supply an unmodifiable Map implementation; ensure it's mutable.
            if (!(exarotonConfig.get().servers instanceof HashMap)) {
                exarotonConfig.get().servers = new HashMap<>(exarotonConfig.get().servers);
            }

            exarotonConfig.get().servers.put(name, id);
            exarotonConfig.save();
            context.sendMessage(Message.raw("Server " + name + " added!"));
        });
        return CompletableFuture.completedFuture(null);
    }

}
