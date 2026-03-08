package com.classesfactions.data;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public enum Faction {
    NONE("None"),
    HUMAN("Human"),
    ZOMBIE("Zombie"),
    ENDERMAN("Enderman");

    private final String displayName;

    Faction(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public StatusEffectInstance getPassiveEffect() {
        return switch (this) {
            case HUMAN -> new StatusEffectInstance(StatusEffects.HASTE, -1, 0, false, false, true);
            case ZOMBIE -> null; // Special handling for poison immunity
            case ENDERMAN -> null; // Special handling for water vulnerability
            default -> null;
        };
    }

    public int getMaxHealth() {
        return switch (this) {
            case HUMAN, ENDERMAN -> 40; // 20 hearts
            case ZOMBIE -> 20; // 10 hearts (standard)
            default -> 20;
        };
    }
}
