package com.classesfactions.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import com.classesfactions.data.Faction;
import com.classesfactions.data.PlayerData;
import net.minecraft.server.MinecraftServer;

public class Commands {
    
    public static void init() {
        // Registration happens in server lifecycle
    }
    
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        // /people command - Choose Human faction
        dispatcher.register(CommandManager.literal("people")
            .executes(context -> setFaction(context.getSource(), Faction.HUMAN)));
        
        // /zombie command - Choose Zombie faction
        dispatcher.register(CommandManager.literal("zombie")
            .executes(context -> setFaction(context.getSource(), Faction.ZOMBIE)));
        
        // /enderman command - Choose Enderman faction
        dispatcher.register(CommandManager.literal("enderman")
            .executes(context -> setFaction(context.getSource(), Faction.ENDERMAN)));
        
        // /reset command - Reset faction choice
        dispatcher.register(CommandManager.literal("reset")
            .executes(context -> resetFaction(context.getSource())));
    }
    
    private static int setFaction(ServerCommandSource source, Faction faction) {
        var player = source.getPlayer();
        if (player == null) {
            source.sendFeedback(() -> Text.literal("This command must be executed by a player!"), false);
            return 0;
        }
        
        MinecraftServer server = source.getServer();
        PlayerData data = PlayerData.get(server);
        
        data.setFaction(player.getUuidAsString(), faction);
        
        // Apply faction effects
        applyFactionEffects(player, faction);
        
        source.sendFeedback(() -> Text.literal("You have chosen the " + faction.getDisplayName() + " faction!"), true);
        return 1;
    }
    
    private static int resetFaction(ServerCommandSource source) {
        var player = source.getPlayer();
        if (player == null) {
            source.sendFeedback(() -> Text.literal("This command must be executed by a player!"), false);
            return 0;
        }
        
        MinecraftServer server = source.getServer();
        PlayerData data = PlayerData.get(server);
        
        data.setFaction(player.getUuidAsString(), Faction.NONE);
        
        // Remove all faction-related effects
        player.clearStatusEffects();
        
        // Reset health to default
        player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(20.0);
        player.setHealth(20.0f);
        
        source.sendFeedback(() -> Text.literal("Your faction has been reset!"), true);
        return 1;
    }
    
    private static void applyFactionEffects(net.minecraft.entity.player.PlayerEntity player, Faction faction) {
        // Clear previous effects
        player.clearStatusEffects();
        
        // Set max health based on faction
        double maxHealth = faction.getMaxHealth();
        player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(maxHealth);
        player.setHealth((float)maxHealth);
        
        // Apply passive effects
        if (faction.getPassiveEffect() != null) {
            player.addStatusEffect(faction.getPassiveEffect());
        }
        
        // Special handling for Zombie faction (poison immunity)
        // This is handled via mixin
        
        // Special handling for Enderman faction (water vulnerability)
        // This is handled via mixin
    }
}
