package com.wildfire.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class WildfireButton extends ButtonWidget {

   public boolean transparent = false;

   public WildfireButton(int x, int y, int w, int h, Text text, PressAction onPress) {
      super(x, y, w, h, text, onPress, DEFAULT_NARRATION);
   }

   @Override
   public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
      MinecraftClient minecraft = MinecraftClient.getInstance();
      TextRenderer font = minecraft.textRenderer;

      int clr = 0x444444 + (84 << 24);
      if (!this.active) clr = 0x222222 + (84 << 24);
      else if (this.isSelected()) clr = 0x666666 + (84 << 24);

      if (!transparent) {
         context.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), clr);
      }

      context.drawText(font, getMessage(), getX() + (getWidth() / 2) - (font.getWidth(getMessage()) / 2) + 1,
              getY() + (int) Math.ceil((float) getHeight() / 2f) - font.fontHeight / 2,
              active ? 0xFFFFFF : 0x666666, false);
   }

   public WildfireButton setTransparent(boolean b) {
      this.transparent = b;
      return this;
   }
}