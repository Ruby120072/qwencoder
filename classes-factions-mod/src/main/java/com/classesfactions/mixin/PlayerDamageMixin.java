package com.classesfactions.mixin;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.classesfactions.data.Faction;
import com.classesfactions.data.PlayerData;
import net.minecraft.server.MinecraftServer;

@Mixin(PlayerEntity.class)
public abstract class PlayerDamageMixin {
    
    @Inject(method = "isImmuneTo", at = @At("HEAD"), cancellable = true)
    private void onIsImmuneTo(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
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
        
        // Zombie faction: immunity to poison and negative effects from rotten flesh
        if (faction == Faction.ZOMBIE) {
            if (source.isOf(net.minecraft.entity.damage.DamageTypeKeys.POISON) || 
                source.isOf(net.minecraft.entity.damage.DamageTypeKeys.MAGIC)) {
                cir.setReturnValue(true);
            }
        }
    }
}
