package com.crawkatt.conditionalbarriers;

import com.crawkatt.conditionalbarriers.command.ConditionalBarriersCommand;
import com.crawkatt.conditionalbarriers.config.BarrierConfigManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ConditionalBarriers implements ModInitializer {
    public static final String MOD_ID = "conditionalbarriers";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        BarrierConfigManager.load();
        CommandRegistrationCallback.EVENT.register(ConditionalBarriersCommand::register);
        LOGGER.info("Conditional Barriers initialized");
    }
}
