package com.wildfire.gui;

import com.wildfire.main.config.FloatConfigKey;
import it.unimi.dsi.fastutil.floats.Float2ObjectFunction;
import it.unimi.dsi.fastutil.floats.FloatConsumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class WildfireSlider extends SliderWidget {

	private final double minValue;
	private final double maxValue;
	private final FloatConsumer valueUpdate;
	private final Float2ObjectFunction<Text> messageUpdate;
	private final FloatConsumer onSave;

	private boolean changed;

	public WildfireSlider(int x, int y, int width, int height, FloatConfigKey config, double currentVal, FloatConsumer valueUpdate,
						  Float2ObjectFunction<Text> messageUpdate, FloatConsumer onSave) {
		super(x, y, width, height, Text.empty(), (currentVal - config.getMinInclusive()) / (config.getMaxInclusive() - config.getMinInclusive()));
		this.minValue = config.getMinInclusive();
		this.maxValue = config.getMaxInclusive();
		this.valueUpdate = valueUpdate;
		this.messageUpdate = messageUpdate;
		this.onSave = onSave;
		this.updateMessage();
	}

	@Override
	protected void updateMessage() {
		this.setMessage(messageUpdate.get((float)this.getActualValue()));
	}

	@Override
	protected void applyValue() {
		float val = (float) this.getActualValue();
		valueUpdate.accept(val);
		changed = true;
	}

	private double getActualValue() {
		return this.value * (maxValue - minValue) + minValue;
	}

	public void save() {
		if (changed) {
			onSave.accept((float) this.getActualValue());
			changed = false;
		}
	}

	@Override
	public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
		// Отрисовка фона слайдера
		int bgClr = 0x222222 + (128 << 24);
		int barClr = 0x222266 + (180 << 24);

		context.fill(getX() + 2, getY() + 1, getX() + getWidth() - 1, getY() + getHeight() - 1, bgClr);

		int sliderWidth = (int) (this.value * (double)(getWidth() - 6));
		context.fill(getX() + 3, getY() + 2, getX() + 3 + sliderWidth, getY() + getHeight() - 2, barClr);

		// Отрисовка ползунка
		int sliderPos = getX() + 2 + (int) (this.value * (double)(getWidth() - 4));
		context.fill(sliderPos - 1, getY() + 1, sliderPos + 1, getY() + getHeight() - 1, 0xFFFFFFFF);

		// Текст
		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		int textColor = this.isHovered() || changed ? 0xFFFF55 : 0xFFFFFF;
		context.drawCenteredTextWithShadow(font, getMessage(), getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2, textColor);
	}

	@Override
	public void onClick(double mouseX, double mouseY) {
		super.onClick(mouseX, mouseY);
	}

	@Override
	public void onRelease(double mouseX, double mouseY) {
		super.onRelease(mouseX, mouseY);
		save();
	}
}