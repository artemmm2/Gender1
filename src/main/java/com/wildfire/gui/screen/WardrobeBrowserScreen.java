package com.wildfire.gui.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.wildfire.gui.WildfireButton;
import com.wildfire.main.GenderPlayer;
import com.wildfire.main.GenderPlayer.Gender;
import com.wildfire.main.WildfireGender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.UUID;

public class WardrobeBrowserScreen extends BaseWildfireScreen {

	private Identifier BACKGROUND;

	public WardrobeBrowserScreen(Screen parent, UUID uuid) {
		super(Text.translatable("wildfire_gender.wardrobe.title"), parent, uuid);
	}

	@Override
	public void init() {
		int j = this.height / 2;
		GenderPlayer plr = getPlayer();

		this.addDrawableChild(new WildfireButton(this.width / 2 - 42, j - 52, 158, 20, getGenderLabel(plr.getGender()), button -> {
			Gender gender = switch (plr.getGender()) {
				case MALE -> Gender.FEMALE;
				case FEMALE -> Gender.OTHER;
				case OTHER -> Gender.MALE;
			};
			if (plr.updateGender(gender)) {
				button.setMessage(getGenderLabel(gender));
				GenderPlayer.saveGenderInfo(plr);
			}
		}));

		this.addDrawableChild(new WildfireButton(this.width / 2 - 42, j - 32, 158, 20, Text.translatable("wildfire_gender.appearance_settings.title").append("..."),
				button -> MinecraftClient.getInstance().setScreen(new WildfireBreastCustomizationScreen(this, this.playerUUID))));

		this.addDrawableChild(new WildfireButton(this.width / 2 - 42, j - 12, 158, 20, Text.translatable("wildfire_gender.char_settings.title").append("..."),
				button -> MinecraftClient.getInstance().setScreen(new WildfireCharacterSettingsScreen(this, this.playerUUID))));

		this.addDrawableChild(new WildfireButton(this.width / 2 + 111, j - 63, 9, 9, Text.translatable("wildfire_gender.label.exit"),
				button -> MinecraftClient.getInstance().setScreen(parent)));

		this.BACKGROUND = Identifier.of(WildfireGender.MODID, "textures/gui/wardrobe_bg.png");
		super.init();
	}

	private Text getGenderLabel(Gender gender) {
		return Text.translatable("wildfire_gender.label.gender").append(" - ").append(gender.getDisplayName());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.renderBackground(context, mouseX, mouseY, delta);

		int i = (this.width - 248) / 2;
		int j = (this.height - 134) / 2;
		context.drawTexture(this.BACKGROUND, i, j, 0, 0, 248, 156);

		GenderPlayer plr = getPlayer();
		if (plr == null) return;

		context.drawText(this.textRenderer, title, (this.width / 2) - 42, (this.height / 2) - 62, 4473924, false);

		try {
			int xP = this.width / 2 - 82;
			int yP = this.height / 2 + 32;
			PlayerEntity ent = MinecraftClient.getInstance().world.getPlayerByUuid(this.playerUUID);
			if (ent != null) {
				drawEntityOnScreen(context, xP, yP, 45, (float) xP - mouseX, (float) yP - 76 - mouseY, ent);
			}
		} catch (Exception ignored) {}

		super.render(context, mouseX, mouseY, delta);
	}

	public static void drawEntityOnScreen(DrawContext context, int x, int y, int size, float mouseX, float mouseY, LivingEntity entity) {
		float f = (float) Math.atan((mouseX / 40.0F));
		float g = (float) Math.atan((mouseY / 40.0F));

		Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).rotateX(g * 20.0F * ((float) Math.PI / 180F));

		float h = entity.bodyYaw;
		float i = entity.getYaw();
		float j = entity.getPitch();
		float k = entity.prevHeadYaw;
		float l = entity.headYaw;

		entity.bodyYaw = 180.0F + f * 20.0F;
		entity.setYaw(180.0F + f * 40.0F);
		entity.setPitch(-g * 20.0F);
		entity.headYaw = entity.getYaw();
		entity.prevHeadYaw = entity.getYaw();

		EntityRenderDispatcher dispatcher = MinecraftClient.getInstance().getEntityRenderDispatcher();
		rotation.conjugate();
		dispatcher.setRotation(rotation);

		// В 1.21+ отрисовка сущностей в GUI лучше всего проходит через встроенные методы DrawContext
		context.drawEntity(entity, x, y, size, new Vector3f(0, 0, 0), rotation, null);

		entity.bodyYaw = h;
		entity.setYaw(i);
		entity.setPitch(j);
		entity.prevHeadYaw = k;
		entity.headYaw = l;
	}
}