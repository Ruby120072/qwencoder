package com.classesfactions.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.classesfactions.data.Faction;
import com.classesfactions.data.PlayerDataManager;

@Environment(EnvType.CLIENT)
public class ClassesFactionsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClassesFactionsMod.LOGGER.info("Classes and Factions client initialized!");
        
        // Register HUD render callback for cooldown display
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            PlayerDataManager manager = PlayerDataManager.getInstance();
            if (manager != null && manager.getCurrentFaction() != Faction.NONE) {
                long currentTime = System.currentTimeMillis();
                long cooldownEnd = manager.getAbilityCooldownEnd();
                
                if (cooldownEnd > currentTime) {
                    long remaining = cooldownEnd - currentTime;
                    int width = drawContext.getScaledWindowWidth();
                    int height = drawContext.getScaledWindowHeight();
                    
                    // Draw cooldown bar at bottom center of screen
                    int barWidth = 200;
                    int barHeight = 10;
                    int x = (width - barWidth) / 2;
                    int y = height - 30;
                    
                    // Background
                    drawContext.fill(x, y, x + barWidth, y + barHeight, 0xFF404040);
                    
                    // Progress (green to red as cooldown finishes)
                    float progress = (float)remaining / 60000.0f; // 60 seconds cooldown
                    int color = 0xFF00FF00; // Green
                    int filledWidth = (int)(barWidth * progress);
                    
                    drawContext.fill(x, y, x + filledWidth, y + barHeight, color);
                    
                    // Text
                    String text = "Ability: " + Math.ceil(remaining / 1000.0) + "s";
                    drawContext.drawTextWithShadow(drawContext.getTextRenderer(), text, 
                        x + barWidth / 2 - drawContext.getTextRenderer().getWidth(text) / 2, 
                        y - 12, 0xFFFFFFFF);
                }
            }
        });
        
        // Register key input handler for 'R' key
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (KeyInputHandler.ACTIVE_ABILITY_KEY.wasPressed()) {
                PlayerDataManager manager = PlayerDataManager.getInstance();
                if (manager != null && manager.getCurrentFaction() != Faction.NONE) {
                    long currentTime = System.currentTimeMillis();
                    if (currentTime >= manager.getAbilityCooldownEnd()) {
                        AbilityHandler.useAbility(manager.getCurrentFaction(), client.player);
                        manager.setAbilityCooldownEnd(currentTime + 60000); // 60 seconds
                    }
                }
            }
        });
    }
}
