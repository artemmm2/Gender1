package com.wildfire.gui.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.wildfire.gui.WildfireButton;
import com.wildfire.gui.WildfireSlider;
import com.wildfire.main.GenderPlayer;
import net.minecraft.client.render.RenderLayer;
import com.wildfire.main.WildfireGender;
import com.wildfire.main.config.Configuration;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.UUID;

public class WildfireCharacterSettingsScreen extends BaseWildfireScreen {

    private static final Text ENABLED = Text.translatable("wildfire_gender.label.enabled").formatted(Formatting.GREEN);
    private static final Text DISABLED = Text.translatable("wildfire_gender.label.disabled").formatted(Formatting.RED);

    private WildfireSlider bounceSlider, floppySlider;
    private Identifier BACKGROUND;
    private int yPos = 0;
    private boolean bounceWarning;

    protected WildfireCharacterSettingsScreen(Screen parent, UUID uuid) {
        super(Text.translatable("wildfire_gender.char_settings.title"), parent, uuid);
    }

    @Override
    public void init() {
        GenderPlayer aPlr = getPlayer();
        int x = this.width / 2;
        int y = this.height / 2;

        yPos = y - 47;
        int xPos = x - 156 / 2 - 1;

        this.addDrawableChild(new WildfireButton(this.width / 2 + 73, yPos - 11, 9, 9, Text.translatable("wildfire_gender.label.exit"),
                button -> MinecraftClient.getInstance().setScreen(parent)));

        this.addDrawableChild(new WildfireButton(xPos, yPos, 157, 20,
                Text.translatable("wildfire_gender.char_settings.physics", aPlr.hasBreastPhysics() ? ENABLED : DISABLED), button -> {
            boolean enablePhysics = !aPlr.hasBreastPhysics();
            if (aPlr.updateBreastPhysics(enablePhysics)) {
                button.setMessage(Text.translatable("wildfire_gender.char_settings.physics", enablePhysics ? ENABLED : DISABLED));
                GenderPlayer.saveGenderInfo(aPlr);
            }
        }, (button, mouseX, mouseY) -> this.renderTooltip(this.context, Text.translatable("wildfire_gender.tooltip.breast_physics"), mouseX, mouseY)));

        this.addDrawableChild(new WildfireButton(xPos, yPos + 20, 157, 20,
                Text.translatable("wildfire_gender.char_settings.armor_physics", aPlr.hasArmorBreastPhysics() ? ENABLED : DISABLED), button -> {
            boolean enablePhysicsArmor = !aPlr.hasArmorBreastPhysics();
            if (aPlr.updateArmorBreastPhysics(enablePhysicsArmor)) {
                button.setMessage(Text.translatable("wildfire_gender.char_settings.armor_physics", enablePhysicsArmor ? ENABLED : DISABLED));
                GenderPlayer.saveGenderInfo(aPlr);
            }
        }, (button, mouseX, mouseY) -> this.renderTooltip(this.context, Text.translatable("wildfire_gender.tooltip.armor_physics"), mouseX, mouseY)));

        this.addDrawableChild(new WildfireButton(xPos, yPos + 40, 157, 20,
                Text.translatable("wildfire_gender.char_settings.hide_in_armor", aPlr.showBreastsInArmor() ? DISABLED : ENABLED), button -> {
            boolean enableShowInArmor = !aPlr.showBreastsInArmor();
            if (aPlr.updateShowBreastsInArmor(enableShowInArmor)) {
                button.setMessage(Text.translatable("wildfire_gender.char_settings.hide_in_armor", enableShowInArmor ? DISABLED : ENABLED));
                GenderPlayer.saveGenderInfo(aPlr);
            }
        }, (button, mouseX, mouseY) -> this.renderTooltip(this.context, Text.translatable("wildfire_gender.tooltip.hide_in_armor"), mouseX, mouseY)));

        this.addDrawableChild(this.bounceSlider = new WildfireSlider(xPos, yPos + 60, 158, 22, Configuration.BOUNCE_MULTIPLIER, aPlr.getBounceMultiplierRaw(), value -> {},
                value -> {
                    float bounceText = 3 * value;
                    float v = Math.round(bounceText * 10) / 10f;
                    bounceWarning = v > 1;
                    return v == 3 ? Text.translatable("wildfire_gender.slider.max_bounce") :
                            (Math.round(bounceText * 100) / 100f == 0 ? Text.translatable("wildfire_gender.slider.min_bounce") : Text.translatable("wildfire_gender.slider.bounce", v));
                }, aPlr::updateBounceMultiplier));

        this.addDrawableChild(this.floppySlider = new WildfireSlider(xPos, yPos + 80, 158, 22, Configuration.FLOPPY_MULTIPLIER, aPlr.getFloppiness(), value -> {},
                value -> Text.translatable("wildfire_gender.slider.floppy", Math.round(value * 100)), aPlr::updateFloppiness));

        this.addDrawableChild(new WildfireButton(xPos, yPos + 100, 157, 20,
                Text.translatable("wildfire_gender.char_settings.hurt_sounds", aPlr.hasHurtSounds() ? ENABLED : DISABLED), button -> {
            boolean enableHurtSounds = !aPlr.hasHurtSounds();
            if (aPlr.updateHurtSounds(enableHurtSounds)) {
                button.setMessage(Text.translatable("wildfire_gender.char_settings.hurt_sounds", enableHurtSounds ? ENABLED : DISABLED));
                GenderPlayer.saveGenderInfo(aPlr);
            }
        }, (button, mouseX, mouseY) -> this.renderTooltip(this.context, Text.translatable("wildfire_gender.tooltip.hurt_sounds"), mouseX, mouseY)));

        this.BACKGROUND = Identifier.of(WildfireGender.MODID, "textures/gui/settings_bg.png");
        super.init();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        PlayerEntity plrEntity = MinecraftClient.getInstance().world.getPlayerByUuid(this.playerUUID);

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        int i = (this.width - 172) / 2;
        int j = (this.height - 124) / 2;
        context.drawTexture(RenderLayer.(), this.BACKGROUND, i, j, 0, 0, 172, 144, 172, 144);

        int x = this.width / 2;
        int y = this.height / 2;

        context.drawText(this.textRenderer, getTitle(), x - 79, yPos - 10, 4473924, false);
        super.render(context, mouseX, mouseY, delta);

        if(plrEntity != null) {
            context.drawCenteredTextWithShadow(this.textRenderer, plrEntity.getDisplayName(), x, yPos - 30, 0xFFFFFF);
        }

        if(bounceWarning) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("wildfire_gender.tooltip.bounce_warning").formatted(Formatting.ITALIC), x, y + 90, 0xFF6666);
        }
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int state) {
        bounceSlider.save();
        floppySlider.save();
        return super.mouseReleased(mouseX, mouseY, state);
    }
}