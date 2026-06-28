package com.wildfire.main;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

public class WildfireGender implements ClientModInitializer {
	public static final String VERSION = "2.9";
	public static final String MODID = "wildfire_gender";

	public static boolean modEnabled = true;
	public static final boolean SYNCING_ENABLED = false;

	public static Map<UUID, GenderPlayer> CLOTHING_PLAYERS = new HashMap<>();

	@Override
	public void onInitializeClient() {
		// Использование FabricLoader вместо System.getProperty("user.dir")
		// — это стандарт для Minecraft 1.21+
		File configDir = FabricLoader.getInstance().getConfigDir().toFile();
		File oldDir = new File(configDir, "KittGender/");
		File newDir = new File(configDir, "WildfireGender/");

		if(oldDir.exists()) {
			oldDir.renameTo(newDir);
		}

		WildfireEventHandler.registerClientEvents();
		WildfireSounds.register();
	}

	@Nullable
	public static GenderPlayer getPlayerById(UUID id) {
		return CLOTHING_PLAYERS.get(id);
	}

	public static GenderPlayer getOrAddPlayerById(UUID id) {
		return CLOTHING_PLAYERS.computeIfAbsent(id, GenderPlayer::new);
	}

	public static void loadGenderInfoAsync(UUID uuid, boolean markForSync) {
		Thread thread = new Thread(() -> WildfireGender.loadGenderInfo(uuid, markForSync));
		thread.setName("WFGM_GetPlayer-" + uuid);
		thread.start();
	}

	public static GenderPlayer loadGenderInfo(UUID uuid, boolean markForSync) {
		return GenderPlayer.loadCachedPlayer(uuid, markForSync);
	}

	public interface WildfireCB {
		void onExecute(boolean success, Object data);
	}
}