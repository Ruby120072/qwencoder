package com.classesfactions.data;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

public class PlayerDataManager {
    private static PlayerDataManager instance;
    
    private Faction currentFaction = Faction.NONE;
    private long abilityCooldownEnd = 0;
    
    public static PlayerDataManager getInstance() {
        if (instance == null) {
            instance = new PlayerDataManager();
        }
        return instance;
    }
    
    public Faction getCurrentFaction() {
        return currentFaction;
    }
    
    public void setCurrentFaction(Faction faction) {
        this.currentFaction = faction;
    }
    
    public long getAbilityCooldownEnd() {
        return abilityCooldownEnd;
    }
    
    public void setAbilityCooldownEnd(long cooldownEnd) {
        this.abilityCooldownEnd = cooldownEnd;
    }
    
    public boolean isAbilityReady() {
        return System.currentTimeMillis() >= abilityCooldownEnd;
    }
}
