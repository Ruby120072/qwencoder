package com.classesfactions.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.classesfactions.data.Faction;
import com.classesfactions.data.PlayerData;
import net.minecraft.server.MinecraftServer;

@Mixin(PlayerEntity.class)
public abstract class PlayerWaterMixin {
    
    @Inject(method = "updateWetness", at = @At("HEAD"))
    private void onUpdateWetness(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        
        if (player.getWorld().isClient()) {
            return;
        }
        
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        
        PlayerData data = PlayerData.get(server);
        Faction faction = data.getFaction(player.getUuidAsString());
        
        // Enderman faction: takes damage when touching water or rain
        if (faction == Faction.ENDERMAN) {
            if (player.isTouchingWater() || player.isInRain()) {
                player.damage(player.getDamageSources().magic(), 1.0f);
            }
        }
    }
}
