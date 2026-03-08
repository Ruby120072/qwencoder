package com.classesfactions;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClassesFactionsMod implements ModInitializer {
    public static final String MOD_ID = "classesfactions";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Classes and Factions mod initialized!");
        
        // Initialize server event handler (commands, data persistence)
        ServerEventHandler.init();
        
        // Initialize data persistence
        PlayerData.init();
    }
}
