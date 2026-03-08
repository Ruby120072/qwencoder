package com.classesfactions;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import com.classesfactions.data.PlayerData;
import com.classesfactions.command.Commands;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class ServerEventHandler {
    
    public static void init() {
        // Register command registration callback
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            Commands.register(dispatcher);
        });
        
        // Handle server start to initialize persistent state
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            PlayerData data = PlayerData.get(server);
            ClassesFactionsMod.LOGGER.info("Player data loaded for Classes and Factions mod");
        });
    }
}
