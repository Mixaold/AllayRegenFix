package net.allayregenfix;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AllayRegenFix implements ModInitializer {
	public static final String MOD_ID = "allayregenfix";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("[allayregenfix] MC-278599 fix active (persisting Allay regen phase and damage cooldown across chunk unloads)");
	}
}
