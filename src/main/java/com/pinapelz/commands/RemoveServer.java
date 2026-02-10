package com.pinapelz.commands;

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
import java.util.concurrent.CompletableFuture;

public class RemoveServer extends AbstractCommand {

    Config<ExarotonConfig> exarotonConfig;
    private final RequiredArg<String> serverName;

    public RemoveServer(String name, String description, Config<ExarotonConfig> exarotonConfig) {
        super(name, description);
        this.exarotonConfig = exarotonConfig;
        this.serverName = withRequiredArg("serverName", "The nickname of the server to remove", ArgTypes.STRING);
    }

    @Nullable
    @Override
    protected CompletableFuture<Void> execute(@Nonnull CommandContext context) {
        if (!(context.sender() instanceof Player)) {
            context.sendMessage(Message.raw("Only players can use this command."));
            return CompletableFuture.completedFuture(null);
        }

        String name = serverName.get(context);
        PlayerRef playerRef = Universe.get().getPlayer(context.sender().getUuid());
        World world = Universe.get().getWorld(playerRef.getWorldUuid());
        if (world == null) {
            context.sendMessage(Message.raw("Internal error: world not available."));
            return CompletableFuture.completedFuture(null);
        }
        world.execute(() -> {
            if (!exarotonConfig.get().servers.containsKey(name)) {
                context.sendMessage(Message.raw("No server with that name exists!"));
                return;
            }
            exarotonConfig.get().servers.remove(name);
            exarotonConfig.save();
            context.sendMessage(Message.raw("Server " + name + " removed!"));
        });

        return CompletableFuture.completedFuture(null);
    }
}
