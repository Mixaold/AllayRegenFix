package net.allayregenfix;

//? if fabric {
import net.fabricmc.api.ModInitializer;
//? } else if neoforge {
/*import net.neoforged.fml.common.Mod;*/
//? } else if forge {
/*import net.minecraftforge.fml.common.Mod;*/
//? }
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//? if fabric {
public final class AllayRegenFix implements ModInitializer {
//? } else {
/*@Mod(AllayRegenFix.MOD_ID)
public final class AllayRegenFix {*/
//? }
	public static final String MOD_ID = "allayregenfix";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	//? if fabric {
	@Override
	public void onInitialize() {
		LOGGER.info("[allayregenfix] MC-278599 fix active (persisting Allay regen phase and damage cooldown across chunk unloads)");
	}
	//? } else {
	/*public AllayRegenFix() {
		LOGGER.info("[allayregenfix] MC-278599 fix active (persisting Allay regen phase and damage cooldown across chunk unloads)");
	}*/
	//? }
}
