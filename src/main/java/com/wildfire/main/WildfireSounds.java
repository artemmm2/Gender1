package com.wildfire.main;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class WildfireSounds {

	private static final Identifier FEMALE_HURT1_ID =
			Identifier.of(WildfireGender.MODID, "female_hurt1");

	private static final Identifier FEMALE_HURT2_ID =
			Identifier.of(WildfireGender.MODID, "female_hurt2");

	public static final SoundEvent FEMALE_HURT1 =
			SoundEvent.of(FEMALE_HURT1_ID);

	public static final SoundEvent FEMALE_HURT2 =
			SoundEvent.of(FEMALE_HURT2_ID);

	public static void register() {
		Registry.register(Registries.SOUND_EVENT, FEMALE_HURT1_ID, FEMALE_HURT1);
		Registry.register(Registries.SOUND_EVENT, FEMALE_HURT2_ID, FEMALE_HURT2);
	}

	private WildfireSounds() {
	}
}