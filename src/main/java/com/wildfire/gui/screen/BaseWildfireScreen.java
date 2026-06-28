package com.wildfire.gui.screen;

import com.wildfire.main.GenderPlayer;
import com.wildfire.main.WildfireGender;
import java.util.UUID;

// В 1.21.11 импорты остаются такими же
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public abstract class BaseWildfireScreen extends Screen {

    protected final UUID playerUUID;
    protected final Screen parent;

    protected BaseWildfireScreen(Text title, Screen parent, UUID uuid) {
        super(title); // Это остается без изменений
        this.parent = parent;
        this.playerUUID = uuid;
    }

    protected GenderPlayer getPlayer() {
        return WildfireGender.getPlayerById(this.playerUUID);
    }

    // Метод должен быть именно таким, чтобы Minecraft понял,
    // что экран не должен ставить игру на паузу
    @Override
    public boolean shouldPause() {
        return false;
    }
}