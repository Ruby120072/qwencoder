package com.classesfactions.ability;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import com.classesfactions.data.Faction;

public class AbilityHandler {
    
    public static void useAbility(Faction faction, PlayerEntity player) {
        if (player.getWorld().isClient()) {
            return; // Only execute on server
        }
        
        ServerWorld world = (ServerWorld) player.getWorld();
        
        switch (faction) {
            case HUMAN:
                activateHumanAbility(player);
                break;
            case ZOMBIE:
                activateZombieAbility(player, world);
                break;
            case ENDERMAN:
                activateEndermanAbility(player, world);
                break;
            default:
                break;
        }
    }
    
    private static void activateHumanAbility(PlayerEntity player) {
        // Dash ability: Speed I for 10 seconds
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 200, 0, false, false, true));
        player.sendMessage(net.minecraft.text.Text.literal("Dash activated!"), true);
    }
    
    private static void activateZombieAbility(PlayerEntity player, ServerWorld world) {
        // Summon horde: Spawn 2 loyal zombie minions with stone swords and Speed II
        Vec3d pos = player.getPos();
        
        for (int i = 0; i < 2; i++) {
            ZombieEntity zombie = EntityType.ZOMBIE.create(world);
            if (zombie != null) {
                // Position zombies near the player
                double offsetX = (world.random.nextDouble() - 0.5) * 4.0;
                double offsetZ = (world.random.nextDouble() - 0.5) * 4.0;
                zombie.refreshPositionAndAngles(
                    pos.x + offsetX,
                    pos.y,
                    pos.z + offsetZ,
                    player.getYaw(),
                    0.0f
                );
                
                // Give zombie a stone sword
                zombie.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(Items.STONE_SWORD));
                
                // Apply Speed II effect
                zombie.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, -1, 1, false, false, true));
                
                // Set as persistent to prevent despawning
                zombie.setPersistent();
                
                world.spawnEntity(zombie);
                player.sendMessage(net.minecraft.text.Text.literal("Horde summoned!"), true);
            }
        }
    }
    
    private static void activateEndermanAbility(PlayerEntity player, ServerWorld world) {
        // Instant teleport: Teleport up to 8 blocks in look direction
        Vec3d lookVec = player.getRotationVec(1.0f);
        Vec3d targetPos = player.getPos().add(lookVec.multiply(8.0));
        
        // Check if target position is safe (not in walls)
        int targetX = (int) Math.floor(targetPos.x);
        int targetY = (int) Math.floor(targetPos.y);
        int targetZ = (int) Math.floor(targetPos.z);
        
        // Simple safety check: ensure we're not teleporting into solid blocks
        if (!world.getBlockState(new net.minecraft.util.math.BlockPos(targetX, targetY, targetZ)).isSolidBlock(world, new net.minecraft.util.math.BlockPos(targetX, targetY, targetZ))) {
            player.teleport(targetPos.x, targetPos.y, targetPos.z);
            
            // Spawn purple particles
            world.spawnParticles(net.minecraft.particle.ParticleTypes.PORTAL, 
                targetPos.x, targetPos.y, targetPos.z, 
                20, 0.5, 0.5, 0.5, 0.1);
            
            player.sendMessage(net.minecraft.text.Text.literal("Teleported!"), true);
        } else {
            player.sendMessage(net.minecraft.text.Text.literal("Cannot teleport there!"), true);
        }
    }
}
