package com.wildfire.gui.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.wildfire.gui.WildfireButton;
import com.wildfire.gui.WildfirePlayerList;
import com.wildfire.main.GenderPlayer;
import com.wildfire.main.GenderPlayer.Gender;
import com.wildfire.main.WildfireGender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.UUID;

public class WildfirePlayerListScreen extends Screen {

	private static final UUID CREATOR_UUID = UUID.fromString("33c937ae-6bfc-423e-a38e-3a613e7c1256");
	private Identifier TXTR_BACKGROUND;
	private static final Identifier TXTR_RIBBON = Identifier.of(WildfireGender.MODID, "textures/bc_ribbon.png");

	@Nullable
	private Text tooltip = null;

	public static GenderPlayer HOVER_PLAYER;

	WildfirePlayerList PLAYER_LIST;
	private final MinecraftClient client;

	public WildfirePlayerListScreen(MinecraftClient mc) {
		super(Text.translatable("wildfire_gender.player_list.title"));
		this.client = mc;
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void init() {
		int y = this.height / 2 - 20;

		this.addDrawableChild(new WildfireButton(this.width / 2 + 53, y - 74, 9, 9, Text.translatable("wildfire_gender.label.exit"), button -> MinecraftClient.getInstance().setScreen(null)));

		PLAYER_LIST = new WildfirePlayerList(this, 118, (y - 61), (y + 71));
		PLAYER_LIST.setRenderBackground(false);
		PLAYER_LIST.setRenderHorizontalShadows(false);
		this.addSelectableChild(this.PLAYER_LIST);

		this.TXTR_BACKGROUND = Identifier.of(WildfireGender.MODID, "textures/gui/player_list.png");

		super.init();
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		HOVER_PLAYER = null;
		this.setTooltip(null);
		PLAYER_LIST.refreshList();

		super.renderBackground(context, mouseX, mouseY, delta);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

		int i = (this.width - 132) / 2;
		int j = (this.height - 156) / 2 - 20;
		context.drawTexture(this.TXTR_BACKGROUND, i, j, 0, 0, 192, 174);

		int x = (this.width / 2);
		int y = (this.height / 2) - 20;

		// Рисуем список
		int left = x - 59;
		int bottom = y - 32;
		context.enableScissor(left, bottom, 118, 134);
		PLAYER_LIST.render(context, mouseX, mouseY, delta);
		context.disableScissor();

		if(HOVER_PLAYER != null) {
			int dialogX = x + 75;
			int dialogY = y - 73;
			PlayerEntity pEntity = client.world.getPlayerByUuid(HOVER_PLAYER.uuid);
			if(pEntity != null) {
				context.drawTextWithShadow(this.textRenderer, pEntity.getDisplayName().copy().formatted(Formatting.UNDERLINE), dialogX, dialogY - 2, 0xFFFFFF);
			}

			Gender gender = HOVER_PLAYER.getGender();
			context.drawTextWithShadow(this.textRenderer, Text.translatable("wildfire_gender.label.gender").append(" ").append(gender.getDisplayName()), dialogX, dialogY + 10, 0xBBBBBB);
			if (gender.canHaveBreasts()) {
				context.drawTextWithShadow(this.textRenderer, Text.translatable("wildfire_gender.wardrobe.slider.breast_size", Math.round(HOVER_PLAYER.getBustSize() * 100)), dialogX, dialogY + 20, 0xBBBBBB);
				context.drawTextWithShadow(this.textRenderer, Text.translatable("wildfire_gender.char_settings.physics", Text.translatable(HOVER_PLAYER.hasBreastPhysics() ? "wildfire_gender.label.enabled" : "wildfire_gender.label.disabled")), dialogX, dialogY + 40, 0xBBBBBB);
				context.drawTextWithShadow(this.textRenderer, Text.translatable("wildfire_gender.player_list.bounce_multiplier", HOVER_PLAYER.getBounceMultiplier()), dialogX + 6, dialogY + 50, 0xBBBBBB);
				context.drawTextWithShadow(this.textRenderer, Text.translatable("wildfire_gender.player_list.breast_momentum", Math.round(HOVER_PLAYER.getFloppiness() * 100)), dialogX + 6, dialogY + 60, 0xBBBBBB);
				context.drawTextWithShadow(this.textRenderer, Text.translatable("wildfire_gender.player_list.female_sounds", Text.translatable(HOVER_PLAYER.hasHurtSounds() ? "wildfire_gender.label.enabled" : "wildfire_gender.label.disabled")), dialogX, dialogY + 80, 0xBBBBBB);
			}
			if(pEntity != null) {
				WardrobeBrowserScreen.drawEntityOnScreen(context, x - 110, y + 45, 45, (float)(x - 300 - mouseX), (float)(y - 26 - mouseY), pEntity);
			}
		}

		context.drawText(this.textRenderer, Text.translatable("wildfire_gender.player_list.title"), x - 60, y - 73, 4473924, false);

		boolean withCreator = false;
		ClientPlayNetworkHandler netHandler = this.client.player.networkHandler;
		Collection<PlayerListEntry> list = netHandler.getPlayerList();
		for(PlayerListEntry plr : list) {
			if(plr.getProfile().id().equals(CREATOR_UUID)) withCreator = true;
		}

		if(withCreator) {
			context.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("wildfire_gender.label.with_creator"), this.width / 2, y + 100, 0xFF00FF);
		}

		if (tooltip != null) {
			context.drawTooltip(this.textRenderer, tooltip, mouseX, mouseY);
		}

		super.render(context, mouseX, mouseY, delta);
	}

	public void setTooltip(@Nullable Text tooltip) {
		this.tooltip = tooltip;
	}
}