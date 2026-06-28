package com.wildfire.gui;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Ordering;
import com.mojang.blaze3d.systems.RenderSystem;
import com.wildfire.gui.screen.WildfirePlayerListScreen;
import com.wildfire.gui.screen.WardrobeBrowserScreen;
import com.wildfire.main.WildfireGender;
import com.wildfire.main.GenderPlayer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.entity.PlayerModelPart;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameMode;
import java.util.Comparator;
import java.util.List;

public class WildfirePlayerList extends EntryListWidget<WildfirePlayerList.Entry> {
    private static final Ordering<PlayerListEntry> ENTRY_ORDERING = Ordering.from(new WildfirePlayerList.EntryOrderComparator());

    private static final Identifier TXTR_SYNC = Identifier.of(WildfireGender.MODID, "textures/sync.png");
    private static final Identifier TXTR_UNKNOWN = Identifier.of(WildfireGender.MODID, "textures/unknown.png");

    private final int listWidth;
    private static WildfirePlayerListScreen parent;

    public WildfirePlayerList(WildfirePlayerListScreen parent, int listWidth, int top, int bottom) {
        super(MinecraftClient.getInstance(), parent.width, parent.height, top, bottom, 20);
        WildfirePlayerList.parent = parent;
        this.listWidth = listWidth;
        this.refreshList();
    }

    @Override
    protected int getScrollbarX() {
        return parent.width / 2 + 53;
    }

    @Override
    public int getRowWidth() {
        return this.listWidth;
    }

    public void refreshList() {
        this.clearEntries();
        List<PlayerListEntry> list = ENTRY_ORDERING.sortedCopy(this.client.getNetworkHandler().getPlayerList());
        for (PlayerListEntry playerListEntry : list) {
            if (this.client.world.getPlayerByUuid(playerListEntry.getProfile().id()) != null) {
                addEntry(new WildfirePlayerList.Entry(playerListEntry));
            }
        }
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {}

    @Environment(EnvType.CLIENT)
    public class Entry extends EntryListWidget.Entry<WildfirePlayerList.Entry> {
        private final String name;
        public final PlayerListEntry nInfo;
        private final WildfireButton btnOpenGUI;

        private Entry(final PlayerListEntry nInfo) {
            this.nInfo = nInfo;
            this.name = nInfo.getProfile().getName();
            btnOpenGUI = new WildfireButton(0, 0, 112, 20, Text.literal(""), button -> {
                GenderPlayer aPlr = WildfireGender.getPlayerById(nInfo.getProfile().id()());
                if(aPlr != null) MinecraftClient.getInstance().setScreen(new WardrobeBrowserScreen(parent, nInfo.getProfile().id()()));
            });
        }

        @Override
        public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
            GenderPlayer aPlr = WildfireGender.getPlayerById(nInfo.getProfile().id());

            context.drawTexture(nInfo.getSkinTexture(), x + 2, y + 2, 16, 16, 8, 8, 8, 8, 64, 64);

            context.drawText(client.textRenderer, name, x + 23, y + 2, 0xFFFFFF, true);

            if(aPlr != null) {
                btnOpenGUI.active = !aPlr.lockSettings;
                context.drawText(client.textRenderer, aPlr.getGender().getDisplayName(), x + 23, y + 11, 0xFFFFFF, true);

                if (aPlr.getSyncStatus() == GenderPlayer.SyncStatus.SYNCED) {
                    context.drawTexture(TXTR_SYNC, x + 98, y + 11, 12, 8, 0, 0, 12, 8, 12, 8);
                    if (mouseX > x + 96 && mouseX < x + 112 && mouseY > y + 9 && mouseY < y + 20) {
                        parent.setTooltip(Text.translatable("wildfire_gender.player_list.state.synced"));
                    }
                }
            } else {
                btnOpenGUI.active = false;
                context.drawText(client.textRenderer, Text.translatable("wildfire_gender.label.too_far").formatted(Formatting.RED), x + 23, y + 11, 0xFFFFFF, true);
            }

            this.btnOpenGUI.setX(x);
            this.btnOpenGUI.setY(y);
            this.btnOpenGUI.render(context, mouseX, mouseY, tickDelta);

            if(this.btnOpenGUI.isHovered()) {
                WildfirePlayerListScreen.HOVER_PLAYER = aPlr;
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return this.btnOpenGUI.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            return this.btnOpenGUI.mouseReleased(mouseX, mouseY, button);
        }
    }

    static class EntryOrderComparator implements Comparator<PlayerListEntry> {
        public int compare(PlayerListEntry e1, PlayerListEntry e2) {
            return ComparisonChain.start()
                    .compareTrueFirst(e1.getGameMode() != GameMode.SPECTATOR, e2.getGameMode() != GameMode.SPECTATOR)
                    .compare(e1.getScoreboardTeam() != null ? e1.getScoreboardTeam().getName() : "", e2.getScoreboardTeam() != null ? e2.getScoreboardTeam().getName() : "")
                    .compare(e1.getProfile().getName(), e2.getProfile().getName(), String::compareToIgnoreCase)
                    .result();
        }
    }
}