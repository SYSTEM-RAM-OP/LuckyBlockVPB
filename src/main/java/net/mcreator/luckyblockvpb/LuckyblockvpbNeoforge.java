package net.mcreator.luckyblockvpb;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

/**
 * Scaffold-generated placeholder retained for compatibility.
 *
 * The real mod entry point is {@link LuckyblockvpbMod}. This class is kept
 * only so the scaffold template's main class does not declare a conflicting
 * {@code @Mod} annotation.
 */
public final class LuckyblockvpbNeoforge {
	private static final Logger LOGGER = LogUtils.getLogger();

	@SubscribeEvent
	public void onServerStarting(ServerStartingEvent event) {
		LOGGER.info("{} server starting", LuckyblockvpbNeoforge.class.getSimpleName());
	}

	private LuckyblockvpbNeoforge() {
	}
}
