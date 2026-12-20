package fr.pandaroux.stellarity_companion;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Optional companion mod for the Stellarity Fabric port.
 * It never patches Stellarity or EMI: it only reads Stellarity's public registry content
 * (items and recipe objects) and registers it into EMI through EMI's public API.
 */
public class StellarityCompanion implements ModInitializer {
	public static final String MOD_ID = "stellarity_companion";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static boolean hasStellarity() {
		return FabricLoader.getInstance().isModLoaded("stellarity");
	}

	public static boolean hasEmi() {
		return FabricLoader.getInstance().isModLoaded("emi");
	}

	@Override
	public void onInitialize() {
		if (!hasStellarity()) {
			LOGGER.info("Stellarity is not installed; companion stays idle.");
			return;
		}
		LOGGER.info("Stellarity detected; companion active (EMI {}).",
			hasEmi() ? "present, EMI plugins will be loaded" : "absent, EMI integration idle");
	}
}
