package com.wildfire.main;

import com.wildfire.gui.screen.WildfirePlayerListScreen;
import com.wildfire.main.networking.PacketSendGenderInfo;
import com.wildfire.main.networking.PacketSync;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.EntityTrackingSoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

public class WildfireEventHandler {

	public static final KeyBinding toggleEditGUI = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.wildfire_gender.gender_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.wildfire_gender.generic"));
	private static int timer = 0;

	public static void registerClientEvents() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			if (!handler.getPlayer().getWorld().isClient()) {
				PacketSync.sendTo(handler.getPlayer());
			}
		});

		ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> {
			if (entity instanceof AbstractClientPlayerEntity plr) {
				UUID uuid = plr.getUuid();
				if (WildfireGender.getPlayerById(uuid) == null) {
					GenderPlayer aPlr = new GenderPlayer(uuid);
					WildfireGender.CLOTHING_PLAYERS.put(uuid, aPlr);
					WildfireGender.loadGenderInfoAsync(uuid, uuid.equals(MinecraftClient.getInstance().player.getUuid()));
				}
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.world == null) WildfireGender.CLOTHING_PLAYERS.clear();

			// Проверка возможности отправки (в 1.21+ используется PayloadType)
			boolean isVanillaServer = !ClientPlayNetworking.canSend(Identifier.of(WildfireGender.MODID, "send_gender_info"));

			if (!isVanillaServer) {
				timer++;
				if (timer >= 5) {
					GenderPlayer aPlr = WildfireGender.getPlayerById(client.player.getUuid());
					if (aPlr != null) {
						PacketSendGenderInfo.send(aPlr);
					}
					timer = 0;
				}
			}

			// Обработка GUI
			while (toggleEditGUI.wasPressed()) {
				client.setScreen(new WildfirePlayerListScreen(client));
			}
		});

		// Регистрация сетевых приемников (через Payload, см. ниже)
		registerReceivers();
	}

	private static void registerReceivers() {
		// Здесь необходимо использовать Payload API
		// ClientPlayNetworking.registerGlobalReceiver(MY_PACKET_TYPE, (payload, context) -> { ... });
	}
}