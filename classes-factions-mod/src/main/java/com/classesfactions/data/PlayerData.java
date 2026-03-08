package com.classesfactions.data;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

public class PlayerData extends PersistentState {
    private static final Type<PlayerData> TYPE = new Type<>(PlayerData::new, PlayerData::new, null);
    
    public static final String KEY = "classesfactions_player_data";
    
    private NbtCompound playerData = new NbtCompound();
    
    public static PlayerData create() {
        return new PlayerData();
    }
    
    public static void init() {
        // Registration handled by server world
    }
    
    public static PlayerData get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, KEY);
    }
    
    public void setFaction(String playerId, Faction faction) {
        playerData.putString(playerId, faction.name());
        markDirty();
    }
    
    public Faction getFaction(String playerId) {
        String factionName = playerData.getString(playerId);
        try {
            return Faction.valueOf(factionName);
        } catch (IllegalArgumentException e) {
            return Faction.NONE;
        }
    }
    
    public void setCooldownEnd(String playerId, long cooldownEnd) {
        playerData.putLong(playerId + "_cooldown", cooldownEnd);
        markDirty();
    }
    
    public long getCooldownEnd(String playerId) {
        return playerData.getLong(playerId + "_cooldown");
    }
    
    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.put("playerData", playerData);
        return nbt;
    }
    
    @Override
    public void readNbt(NbtCompound nbt) {
        if (nbt.contains("playerData")) {
            this.playerData = nbt.getCompound("playerData");
        }
    }
}
