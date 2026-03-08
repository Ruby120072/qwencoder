package com.classesfactions.mixin.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.classesfactions.data.Faction;
import com.classesfactions.data.PlayerDataManager;

@Mixin(InGameHud.class)
public class HudRenderMixin {
    
    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(DrawContext context, float tickDelta, CallbackInfo ci) {
        PlayerDataManager manager = PlayerDataManager.getInstance();
        if (manager != null && manager.getCurrentFaction() != Faction.NONE) {
            long currentTime = System.currentTimeMillis();
            long cooldownEnd = manager.getAbilityCooldownEnd();
            
            if (cooldownEnd > currentTime) {
                long remaining = cooldownEnd - currentTime;
                int width = context.getScaledWindowWidth();
                int height = context.getScaledWindowHeight();
                
                // Draw cooldown bar at bottom center of screen
                int barWidth = 200;
                int barHeight = 10;
                int x = (width - barWidth) / 2;
                int y = height - 30;
                
                // Background
                context.fill(x, y, x + barWidth, y + barHeight, 0xFF404040);
                
                // Progress (green as cooldown is active)
                float progress = (float)remaining / 60000.0f; // 60 seconds cooldown
                int filledWidth = (int)(barWidth * progress);
                
                context.fill(x, y, x + filledWidth, y + barHeight, 0xFF00FF00);
                
                // Text
                String text = "Ability: " + Math.ceil(remaining / 1000.0) + "s";
                context.drawTextWithShadow(context.getTextRenderer(), text, 
                    x + barWidth / 2 - context.getTextRenderer().getWidth(text) / 2, 
                    y - 12, 0xFFFFFFFF);
            } else {
                // Show ready message
                String text = "Ability Ready!";
                int width = context.getScaledWindowWidth();
                int height = context.getScaledWindowHeight();
                int x = width / 2 - context.getTextRenderer().getWidth(text) / 2;
                int y = height - 30;
                context.drawTextWithShadow(context.getTextRenderer(), text, x, y, 0xFF00FF00);
            }
        }
    }
}
