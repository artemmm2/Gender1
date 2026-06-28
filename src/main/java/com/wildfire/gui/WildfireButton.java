package com.wildfire.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class WildfireButton extends ButtonWidget {

   public boolean transparent = false;

   public WildfireButton(int x, int y, int w, int h, Text text, PressAction onPress) {
      this(x, y, w, h, text, onPress, null);
   }

   public WildfireButton(int x, int y, int w, int h, Text text, PressAction onPress, Tooltip tooltip) {
      super(
              x,
              y,
              w,
              h,
              text,
              onPress,
              DEFAULT_NARRATION_SUPPLIER
      );

      if (tooltip != null) {
         setTooltip(tooltip);
      }
   }

   @Override
   protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {

      TextRenderer font = MinecraftClient.getInstance().textRenderer;

      int color = 0x54444444;

      if (isHovered()) {
         color = 0x54666666;
      }

      if (!active) {
         color = 0x54222222;
      }

      if (!transparent) {
         context.fill(getX(), getY(), getX() + width, getY() + height, color);
      }

      context.drawCenteredTextWithShadow(
              font,
              getMessage(),
              getX() + width / 2,
              getY() + (height - 8) / 2,
              active ? 0xFFFFFF : 0x666666
      );
   }

   public WildfireButton setTransparent(boolean transparent) {
      this.transparent = transparent;
      return this;
   }
}